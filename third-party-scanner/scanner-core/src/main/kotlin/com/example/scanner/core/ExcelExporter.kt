package com.example.scanner.core

import java.nio.file.Files
import java.nio.file.Path
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.usermodel.XSSFWorkbook

class ExcelExporter {
    fun write(result: ScanResult, output: Path) {
        Files.createDirectories(output.parent)

        XSSFWorkbook().use { workbook ->
            val headerStyle = workbook.createCellStyle().apply {
                fillForegroundColor = IndexedColors.GREY_25_PERCENT.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
            }
            val headerFont = workbook.createFont().apply { bold = true }
            headerStyle.setFont(headerFont)

            val summary = workbook.createSheet("Summary")
            writeRow(summary, 0, listOf("Metric", "Value"), headerStyle)
            writeRow(summary, 1, listOf("Input Type", result.inputType.name))
            writeRow(summary, 2, listOf("Input Path", result.inputPath))
            writeRow(summary, 3, listOf("Total Components", result.components.size.toString()))
            writeRow(summary, 4, listOf("High Confidence", result.components.count { it.confidence == Confidence.HIGH }.toString()))
            writeRow(summary, 5, listOf("Medium Confidence", result.components.count { it.confidence == Confidence.MEDIUM }.toString()))
            writeRow(summary, 6, listOf("Low Confidence", result.components.count { it.confidence == Confidence.LOW }.toString()))

            var row = 8
            writeRow(summary, row++, listOf("Ecosystem", "Component Count"), headerStyle)
            result.components.groupingBy { it.ecosystem }.eachCount().toSortedMap().forEach { (ecosystem, count) ->
                writeRow(summary, row++, listOf(ecosystem, count.toString()))
            }
            autoSize(summary, 2)

            val components = workbook.createSheet("Components")
            writeRow(
                components,
                0,
                listOf(
                    "Ecosystem",
                    "Group",
                    "Name",
                    "Version",
                    "License",
                    "Type",
                    "Scope",
                    "Top Level",
                    "Shipped",
                    "Confidence",
                    "Version Status",
                    "PURL",
                    "Evidence",
                ),
                headerStyle,
            )
            result.components.forEachIndexed { index, component ->
                writeRow(
                    components,
                    index + 1,
                    listOf(
                        component.ecosystem,
                        component.group.orEmpty(),
                        component.name,
                        component.version.orEmpty(),
                        component.license.orEmpty(),
                        component.type,
                        component.scope,
                        component.isTopLevel.toString(),
                        component.isShipped.toString(),
                        component.confidence.name,
                        component.versionStatus.name,
                        component.purl,
                        component.evidence.joinToString("\n"),
                    ),
                )
            }
            autoSize(components, 13)

            val evidence = workbook.createSheet("Evidence")
            writeRow(evidence, 0, listOf("Component", "Source", "Confidence"), headerStyle)
            result.evidence.forEachIndexed { index, item ->
                writeRow(evidence, index + 1, listOf(item.componentName, item.source, item.confidence.name))
            }
            autoSize(evidence, 3)

            Files.newOutputStream(output).use { workbook.write(it) }
        }
    }

    private fun writeRow(
        sheet: org.apache.poi.ss.usermodel.Sheet,
        rowIndex: Int,
        values: List<String>,
        style: org.apache.poi.ss.usermodel.CellStyle? = null,
    ) {
        val row = sheet.createRow(rowIndex)
        values.forEachIndexed { index, value ->
            val cell = row.createCell(index)
            cell.setCellValue(value)
            if (style != null) cell.cellStyle = style
        }
    }

    private fun autoSize(sheet: org.apache.poi.ss.usermodel.Sheet, columns: Int) {
        repeat(columns) { index ->
            sheet.autoSizeColumn(index)
            val width = sheet.getColumnWidth(index).coerceAtMost(18000)
            sheet.setColumnWidth(index, width)
        }
    }
}
