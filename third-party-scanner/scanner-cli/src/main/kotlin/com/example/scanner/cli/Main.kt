package com.example.scanner.cli

import com.example.scanner.core.SbomExporters
import com.example.scanner.core.ExcelExporter
import com.example.scanner.core.ThirdPartyScanner
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText

fun main(args: Array<String>) {
    if (args.isEmpty() || args[0] != "scan") {
        printUsage()
        return
    }

    val input = args.getOrNull(1)?.let { Path.of(it) }
    if (input == null || !Files.exists(input)) {
        error("Input path does not exist.")
    }

    val outputDir = valueAfter(args, "--output-dir")?.let { Path.of(it) } ?: Path.of("reports")
    val format = valueAfter(args, "--format") ?: "all"
    outputDir.createDirectories()

    val result = ThirdPartyScanner().scan(input)
    val exporters = SbomExporters()
    val baseName = input.fileName.toString().substringBeforeLast('.')

    if (format == "all" || format == "cyclonedx-json") {
        outputDir.resolve("$baseName.cdx.json").writeText(exporters.toCycloneDx(result))
    }
    if (format == "all" || format == "spdx-json") {
        outputDir.resolve("$baseName.spdx.json").writeText(exporters.toSpdx(result))
    }
    if (format == "all" || format == "evidence-json") {
        outputDir.resolve("$baseName.evidence.json").writeText(exporters.toEvidenceJson(result))
    }
    if (format == "all" || format == "excel" || format == "xlsx") {
        ExcelExporter().write(result, outputDir.resolve("$baseName.components.xlsx"))
    }

    println("Scanned ${result.inputType}: ${result.inputPath}")
    println("Components: ${result.components.size}")
    println("Reports: ${outputDir.toAbsolutePath()}")
}

private fun valueAfter(args: Array<String>, flag: String): String? {
    val index = args.indexOf(flag)
    return if (index >= 0) args.getOrNull(index + 1) else null
}

private fun printUsage() {
    println(
        """
        Usage:
          third-party-scanner scan <apk|aab|project-dir> [--format all|cyclonedx-json|spdx-json|evidence-json|excel] [--output-dir reports]
        """.trimIndent(),
    )
}
