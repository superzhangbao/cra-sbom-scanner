package com.example.scanner.desktop

import com.example.scanner.core.ExcelExporter
import com.example.scanner.core.SbomExporters
import com.example.scanner.core.ThirdPartyScanner
import java.awt.BorderLayout
import java.awt.Desktop
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.datatransfer.DataFlavor
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import javax.swing.BorderFactory
import javax.swing.JButton
import javax.swing.JFileChooser
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTable
import javax.swing.JTextArea
import javax.swing.JTextField
import javax.swing.SwingUtilities
import javax.swing.SwingWorker
import javax.swing.TransferHandler
import javax.swing.filechooser.FileNameExtensionFilter
import javax.swing.table.DefaultTableModel
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText

fun main() {
    SwingUtilities.invokeLater {
        ScannerFrame().isVisible = true
    }
}

private class ScannerFrame : JFrame("CRA SBOM Scanner") {
    private val inputField = JTextField()
    private val outputField = JTextField(defaultOutputDir().toString())
    private val scanButton = JButton("Scan")
    private val openOutputButton = JButton("Open Reports")
    private val statusLabel = JLabel("Select or drag an APK, AAB, or Android project directory.")
    private val tableModel = DefaultTableModel(
        arrayOf("Ecosystem", "Group", "Name", "Version", "License", "Confidence", "Shipped", "PURL"),
        0,
    )
    private val logArea = JTextArea()

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        minimumSize = Dimension(1080, 720)
        layout = BorderLayout(12, 12)
        rootPane.border = BorderFactory.createEmptyBorder(14, 14, 14, 14)

        add(buildTopPanel(), BorderLayout.NORTH)
        add(buildTablePanel(), BorderLayout.CENTER)
        add(buildBottomPanel(), BorderLayout.SOUTH)
        installDropHandler()
        setLocationRelativeTo(null)
    }

    private fun buildTopPanel(): JPanel {
        val panel = JPanel(BorderLayout(8, 8))

        val inputPanel = JPanel(BorderLayout(8, 8))
        inputPanel.add(JLabel("Input"), BorderLayout.WEST)
        inputPanel.add(inputField, BorderLayout.CENTER)
        inputPanel.add(JButton("Choose").apply { addActionListener { chooseInput() } }, BorderLayout.EAST)

        val outputPanel = JPanel(BorderLayout(8, 8))
        outputPanel.add(JLabel("Output"), BorderLayout.WEST)
        outputPanel.add(outputField, BorderLayout.CENTER)
        outputPanel.add(JButton("Choose").apply { addActionListener { chooseOutput() } }, BorderLayout.EAST)

        val actions = JPanel(FlowLayout(FlowLayout.LEFT))
        scanButton.addActionListener { runScan() }
        openOutputButton.addActionListener { openOutputDir() }
        actions.add(scanButton)
        actions.add(openOutputButton)
        actions.add(statusLabel)

        panel.add(inputPanel, BorderLayout.NORTH)
        panel.add(outputPanel, BorderLayout.CENTER)
        panel.add(actions, BorderLayout.SOUTH)
        return panel
    }

    private fun buildTablePanel(): JScrollPane {
        val table = JTable(tableModel)
        table.autoCreateRowSorter = true
        return JScrollPane(table)
    }

    private fun buildBottomPanel(): JPanel {
        val panel = JPanel(BorderLayout(8, 8))
        logArea.rows = 6
        logArea.isEditable = false
        panel.add(JLabel("Scan Log"), BorderLayout.NORTH)
        panel.add(JScrollPane(logArea), BorderLayout.CENTER)
        return panel
    }

    private fun chooseInput() {
        val chooser = JFileChooser().apply {
            fileSelectionMode = JFileChooser.FILES_AND_DIRECTORIES
            fileFilter = FileNameExtensionFilter("Android app package or project", "apk", "aab")
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            inputField.text = chooser.selectedFile.absolutePath
        }
    }

    private fun chooseOutput() {
        val chooser = JFileChooser().apply {
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
            selectedFile = File(outputField.text)
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            outputField.text = chooser.selectedFile.absolutePath
        }
    }

    private fun runScan() {
        val input = Path.of(inputField.text.trim())
        val output = Path.of(outputField.text.trim())
        if (!Files.exists(input)) {
            JOptionPane.showMessageDialog(this, "Input path does not exist.", "Invalid input", JOptionPane.ERROR_MESSAGE)
            return
        }

        scanButton.isEnabled = false
        tableModel.rowCount = 0
        logArea.text = ""
        statusLabel.text = "Scanning..."

        object : SwingWorker<ScanUiResult, String>() {
            override fun doInBackground(): ScanUiResult {
                publish("Scanning ${input.toAbsolutePath()}")
                output.createDirectories()
                val result = ThirdPartyScanner().scan(input)
                val exporters = SbomExporters()
                val baseName = input.fileName.toString().substringBeforeLast('.')
                val cdx = output.resolve("$baseName.cdx.json")
                val spdx = output.resolve("$baseName.spdx.json")
                val evidence = output.resolve("$baseName.evidence.json")
                val excel = output.resolve("$baseName.components.xlsx")

                cdx.writeText(exporters.toCycloneDx(result))
                spdx.writeText(exporters.toSpdx(result))
                evidence.writeText(exporters.toEvidenceJson(result))
                ExcelExporter().write(result, excel)

                publish("Components: ${result.components.size}")
                publish("CycloneDX: $cdx")
                publish("SPDX: $spdx")
                publish("Excel: $excel")
                return ScanUiResult(result.components.map {
                    arrayOf(
                        it.ecosystem,
                        it.group.orEmpty(),
                        it.name,
                        it.version.orEmpty(),
                        it.license.orEmpty(),
                        it.confidence.name,
                        it.isShipped.toString(),
                        it.purl,
                    )
                }, result.components.size)
            }

            override fun process(chunks: MutableList<String>) {
                chunks.forEach { logArea.append("$it\n") }
            }

            override fun done() {
                try {
                    val result = get()
                    result.rows.forEach { tableModel.addRow(it) }
                    statusLabel.text = "Done. ${result.count} components found."
                } catch (error: Exception) {
                    statusLabel.text = "Scan failed."
                    JOptionPane.showMessageDialog(this@ScannerFrame, error.message, "Scan failed", JOptionPane.ERROR_MESSAGE)
                } finally {
                    scanButton.isEnabled = true
                }
            }
        }.execute()
    }

    private fun installDropHandler() {
        transferHandler = object : TransferHandler() {
            override fun canImport(support: TransferSupport): Boolean {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor)
            }

            override fun importData(support: TransferSupport): Boolean {
                val files = support.transferable.getTransferData(DataFlavor.javaFileListFlavor) as? List<*> ?: return false
                val file = files.firstOrNull() as? File ?: return false
                inputField.text = file.absolutePath
                return true
            }
        }
    }

    private fun openOutputDir() {
        Desktop.getDesktop().open(File(outputField.text))
    }

    private fun defaultOutputDir(): Path = Path.of(System.getProperty("user.home"), "Documents", "cra-sbom-reports")
}

private data class ScanUiResult(
    val rows: List<Array<String>>,
    val count: Int,
)
