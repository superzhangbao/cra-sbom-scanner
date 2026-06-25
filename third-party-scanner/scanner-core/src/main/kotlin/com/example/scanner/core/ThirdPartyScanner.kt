package com.example.scanner.core

import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipFile
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ThirdPartyScanner {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    fun scan(input: Path): ScanResult {
        val type = detectType(input)
        val components = linkedMapOf<String, ComponentRecord>()
        val evidence = mutableListOf<EvidenceRecord>()

        when (type) {
            InputType.ANDROID_PROJECT -> scanProject(input, components, evidence)
            InputType.APK, InputType.AAB -> scanArchive(input, components, evidence)
            InputType.UNKNOWN -> Unit
        }

        return ScanResult(
            inputPath = input.toAbsolutePath().toString(),
            inputType = type,
            components = components.values.sortedWith(compareBy<ComponentRecord> { it.ecosystem }.thenBy { it.name }),
            evidence = evidence,
        )
    }

    private fun detectType(input: Path): InputType = when {
        Files.isDirectory(input) -> InputType.ANDROID_PROJECT
        input.fileName.toString().endsWith(".apk", ignoreCase = true) -> InputType.APK
        input.fileName.toString().endsWith(".aab", ignoreCase = true) -> InputType.AAB
        else -> InputType.UNKNOWN
    }

    private fun scanProject(root: Path, components: MutableMap<String, ComponentRecord>, evidence: MutableList<EvidenceRecord>) {
        Files.walk(root).use { stream ->
            stream.filter(Files::isRegularFile).forEach { file ->
                when (file.fileName.toString()) {
                    "dependency-manifest.json" -> scanDependencyManifest(file, false, components, evidence)
                    "build.gradle", "build.gradle.kts" -> scanGradleFile(file, components, evidence)
                    "pubspec.yaml" -> scanPubspec(file, components, evidence)
                    "package.json" -> scanPackageJson(file, components, evidence)
                }
            }
        }
    }

    private fun scanArchive(archive: Path, components: MutableMap<String, ComponentRecord>, evidence: MutableList<EvidenceRecord>) {
        ZipFile(archive.toFile()).use { zip ->
            zip.entries().asSequence().forEach { entry ->
                if (entry.name.endsWith("dependency-manifest.json")) {
                    val temp = Files.createTempFile("dependency-manifest", ".json")
                    zip.getInputStream(entry).use { input -> Files.copy(input, temp, java.nio.file.StandardCopyOption.REPLACE_EXISTING) }
                    scanDependencyManifest(temp, true, components, evidence, entry.name)
                    Files.deleteIfExists(temp)
                }
                if (entry.name.contains("flutter_assets")) {
                    addComponent(
                        ComponentRecord(
                            ecosystem = "pub",
                            name = "flutter-runtime-assets",
                            type = "framework",
                            isTopLevel = false,
                            isShipped = true,
                            confidence = Confidence.MEDIUM,
                            evidence = listOf(entry.name),
                        ),
                        components,
                        evidence,
                    )
                }
                if (entry.name.endsWith(".so")) {
                    addComponent(
                        ComponentRecord(
                            ecosystem = "native",
                            name = entry.name.substringAfterLast('/'),
                            type = "file",
                            isTopLevel = false,
                            isShipped = true,
                            confidence = Confidence.LOW,
                            evidence = listOf(entry.name),
                        ),
                        components,
                        evidence,
                    )
                }
            }
        }
    }

    private fun scanDependencyManifest(
        file: Path,
        shipped: Boolean,
        components: MutableMap<String, ComponentRecord>,
        evidence: MutableList<EvidenceRecord>,
        sourceOverride: String? = null,
    ) {
        val root = json.parseToJsonElement(Files.readString(file)).jsonObject
        val items = root["components"]?.jsonArray ?: JsonArray(emptyList())
        for (item in items) {
            val obj = item.jsonObject
            val component = ComponentRecord(
                ecosystem = obj.string("ecosystem") ?: "unknown",
                group = obj.string("group"),
                name = obj.string("name") ?: continue,
                version = obj.string("version"),
                license = obj.string("license"),
                isTopLevel = obj["isTopLevel"]?.jsonPrimitive?.booleanOrNull ?: true,
                isShipped = shipped,
                confidence = Confidence.HIGH,
                versionStatus = if (obj.string("version") == null) VersionStatus.UNKNOWN else VersionStatus.EXACT,
                evidence = listOf(sourceOverride ?: file.toString()),
            )
            addComponent(component, components, evidence)
        }
    }

    private fun scanGradleFile(file: Path, components: MutableMap<String, ComponentRecord>, evidence: MutableList<EvidenceRecord>) {
        val regex = Regex("""(?:implementation|api|ksp|debugImplementation)\("([^":]+):([^":]+):([^"]+)"\)""")
        regex.findAll(Files.readString(file)).forEach { match ->
            addComponent(
                ComponentRecord(
                    ecosystem = "maven",
                    group = match.groupValues[1],
                    name = match.groupValues[2],
                    version = match.groupValues[3],
                    confidence = Confidence.HIGH,
                    versionStatus = VersionStatus.EXACT,
                    evidence = listOf(file.toString()),
                ),
                components,
                evidence,
            )
        }
    }

    private fun scanPubspec(file: Path, components: MutableMap<String, ComponentRecord>, evidence: MutableList<EvidenceRecord>) {
        var inDependencies = false
        Files.readAllLines(file).forEach { line ->
            if (line.trim() == "dependencies:") inDependencies = true
            if (line.isNotBlank() && !line.startsWith(" ") && line.trim() != "dependencies:") inDependencies = false
            val match = Regex("""^\s{2}([a-zA-Z0-9_]+):\s*\^?([^#\s]+)""").find(line)
            if (inDependencies && match != null && match.groupValues[1] != "flutter") {
                addComponent(
                    ComponentRecord(
                        ecosystem = "pub",
                        name = match.groupValues[1],
                        version = match.groupValues[2],
                        confidence = Confidence.HIGH,
                        versionStatus = VersionStatus.EXACT,
                        evidence = listOf(file.toString()),
                    ),
                    components,
                    evidence,
                )
            }
        }
    }

    private fun scanPackageJson(file: Path, components: MutableMap<String, ComponentRecord>, evidence: MutableList<EvidenceRecord>) {
        val root = json.parseToJsonElement(Files.readString(file)).jsonObject
        val dependencies = root["dependencies"] as? JsonObject ?: return
        dependencies.forEach { (name, versionElement) ->
            addComponent(
                ComponentRecord(
                    ecosystem = "npm",
                    name = name,
                    version = versionElement.jsonPrimitive.content.removePrefix("^"),
                    confidence = Confidence.HIGH,
                    versionStatus = VersionStatus.EXACT,
                    evidence = listOf(file.toString()),
                ),
                components,
                evidence,
            )
        }
    }

    private fun addComponent(
        component: ComponentRecord,
        components: MutableMap<String, ComponentRecord>,
        evidence: MutableList<EvidenceRecord>,
    ) {
        val key = component.purl
        val existing = components[key]
        components[key] = existing?.copy(
            isShipped = existing.isShipped || component.isShipped,
            evidence = (existing.evidence + component.evidence).distinct(),
            confidence = listOf(existing.confidence, component.confidence).minBy { it.ordinal },
        ) ?: component
        component.evidence.forEach { source ->
            evidence += EvidenceRecord(component.name, source, component.confidence)
        }
    }

    private fun JsonObject.string(name: String): String? = this[name]?.jsonPrimitive?.content
}
