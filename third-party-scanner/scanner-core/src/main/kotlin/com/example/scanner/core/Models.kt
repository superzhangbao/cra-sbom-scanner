package com.example.scanner.core

import kotlinx.serialization.Serializable

@Serializable
data class ScanResult(
    val inputPath: String,
    val inputType: InputType,
    val components: List<ComponentRecord>,
    val evidence: List<EvidenceRecord>,
)

@Serializable
enum class InputType {
    ANDROID_PROJECT,
    APK,
    AAB,
    UNKNOWN,
}

@Serializable
data class ComponentRecord(
    val ecosystem: String,
    val group: String? = null,
    val name: String,
    val version: String? = null,
    val license: String? = null,
    val type: String = "library",
    val scope: String = "runtime",
    val isTopLevel: Boolean = true,
    val isShipped: Boolean = false,
    val confidence: Confidence = Confidence.MEDIUM,
    val versionStatus: VersionStatus = VersionStatus.UNKNOWN,
    val evidence: List<String> = emptyList(),
) {
    val purl: String
        get() = when (ecosystem) {
            "maven" -> "pkg:maven/${group.orEmpty()}/$name${versionSuffix()}"
            "npm" -> "pkg:npm/$name${versionSuffix()}"
            "pub" -> "pkg:pub/$name${versionSuffix()}"
            else -> "pkg:generic/$name${versionSuffix()}"
        }

    private fun versionSuffix(): String = version?.let { "@$it" } ?: ""
}

@Serializable
data class EvidenceRecord(
    val componentName: String,
    val source: String,
    val confidence: Confidence,
)

@Serializable
enum class Confidence {
    HIGH,
    MEDIUM,
    LOW,
}

@Serializable
enum class VersionStatus {
    EXACT,
    INFERRED,
    UNKNOWN,
}
