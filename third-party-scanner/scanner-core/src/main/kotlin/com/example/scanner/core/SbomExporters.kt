package com.example.scanner.core

import java.time.Instant
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SbomExporters {
    private val json = Json { prettyPrint = true }

    fun toCycloneDx(result: ScanResult): String {
        val document = buildJsonObject {
            put("bomFormat", "CycloneDX")
            put("specVersion", "1.6")
            put("version", 1)
            put("metadata", buildJsonObject {
                put("timestamp", Instant.now().toString())
                put("component", buildJsonObject {
                    put("type", "application")
                    put("name", result.inputPath.substringAfterLast('/'))
                })
                put("tools", buildJsonObject {
                    put("components", buildJsonArray {
                        add(buildJsonObject {
                            put("type", "application")
                            put("name", "ThirdPartyScanner")
                            put("version", "0.1.0")
                        })
                    })
                })
            })
            put("components", JsonArray(result.components.map { component ->
                buildJsonObject {
                    put("type", component.type)
                    put("name", component.name)
                    component.group?.let { put("group", it) }
                    component.version?.let { put("version", it) }
                    put("purl", component.purl)
                    component.license?.let { license ->
                        put("licenses", buildJsonArray {
                            add(buildJsonObject { put("license", buildJsonObject { put("id", license) }) })
                        })
                    }
                    put("properties", buildJsonArray {
                        add(property("scanner:ecosystem", component.ecosystem))
                        add(property("scanner:confidence", component.confidence.name))
                        add(property("scanner:versionStatus", component.versionStatus.name))
                        add(property("scanner:isTopLevel", component.isTopLevel.toString()))
                        add(property("scanner:isShipped", component.isShipped.toString()))
                        add(property("scanner:evidence", component.evidence.joinToString("|")))
                    })
                }
            }))
            put("dependencies", JsonArray(result.components.map { component ->
                buildJsonObject {
                    put("ref", component.purl)
                    put("dependsOn", JsonArray(emptyList()))
                }
            }))
        }
        return json.encodeToString(JsonObject.serializer(), document)
    }

    fun toSpdx(result: ScanResult): String {
        val document = buildJsonObject {
            put("spdxVersion", "SPDX-2.3")
            put("dataLicense", "CC0-1.0")
            put("SPDXID", "SPDXRef-DOCUMENT")
            put("name", result.inputPath.substringAfterLast('/'))
            put("documentNamespace", "https://example.com/sbom/${Instant.now().toEpochMilli()}")
            put("creationInfo", buildJsonObject {
                put("created", Instant.now().toString())
                put("creators", buildJsonArray { add(JsonPrimitive("Tool: ThirdPartyScanner-0.1.0")) })
            })
            put("packages", JsonArray(result.components.map { component ->
                buildJsonObject {
                    put("name", component.name)
                    put("SPDXID", "SPDXRef-Package-${sanitize(component.ecosystem)}-${sanitize(component.name)}")
                    put("versionInfo", component.version ?: "NOASSERTION")
                    put("downloadLocation", "NOASSERTION")
                    put("licenseConcluded", component.license ?: "NOASSERTION")
                    put("licenseDeclared", component.license ?: "NOASSERTION")
                    put("supplier", component.group?.let { "Organization: $it" } ?: "NOASSERTION")
                    put("externalRefs", buildJsonArray {
                        add(buildJsonObject {
                            put("referenceCategory", "PACKAGE-MANAGER")
                            put("referenceType", "purl")
                            put("referenceLocator", component.purl)
                        })
                    })
                    put("annotations", buildJsonArray {
                        add(buildJsonObject {
                            put("annotationDate", Instant.now().toString())
                            put("annotationType", "OTHER")
                            put("annotator", "Tool: ThirdPartyScanner-0.1.0")
                            put("comment", "confidence=${component.confidence}; versionStatus=${component.versionStatus}; evidence=${component.evidence.joinToString("|")}")
                        })
                    })
                }
            }))
        }
        return json.encodeToString(JsonObject.serializer(), document)
    }

    fun toEvidenceJson(result: ScanResult): String = json.encodeToString(ScanResult.serializer(), result)

    private fun property(name: String, value: String): JsonObject = buildJsonObject {
        put("name", name)
        put("value", value)
    }

    private fun sanitize(value: String): String = value.replace(Regex("[^A-Za-z0-9.-]"), "-")
}
