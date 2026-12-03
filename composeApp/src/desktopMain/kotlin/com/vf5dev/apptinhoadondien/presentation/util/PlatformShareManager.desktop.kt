package com.vf5dev.apptinhoadondien.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toAwtImage
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Image
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException
import java.io.File
import java.net.URI
import javax.imageio.ImageIO

@Composable
actual fun rememberBillShareController(): BillShareController {
    return remember {
        object : BillShareController {
            override val isDesktopPlatform: Boolean = true

            override fun shareBillImageAndText(
                imageBitmap: ImageBitmap?,
                billText: String,
                fileName: String
            ): String {
                return try {
                    if (imageBitmap != null) {
                        copyAwtImageToClipboard(imageBitmap.toAwtImage())
                    } else {
                        copyTextToSystemClipboard(billText)
                    }
                    openZaloOnDesktop()
                    if (imageBitmap != null) {
                        "Đã copy Ảnh Bill vào bộ nhớ tạm và mở Zalo! Hãy chọn khung chat người thuê rồi bấm Ctrl+V để gửi ngay."
                    } else {
                        "Đã copy nội dung Bill và mở Zalo! Bấm Ctrl+V để dán gửi."
                    }
                } catch (e: Exception) {
                    copyTextToSystemClipboard(billText)
                    "Đã copy nội dung Bill vào Clipboard (bấm Ctrl+V trong Zalo để gửi)."
                }
            }

            override fun shareBillTextOnly(billText: String): String {
                copyTextToSystemClipboard(billText)
                openZaloOnDesktop()
                return "Đã sao chép văn bản Bill và mở Zalo! Bấm Ctrl+V để gửi cho người thuê."
            }

            override fun exportOrCopyImage(
                imageBitmap: ImageBitmap,
                fileName: String,
                saveAsFile: Boolean
            ): String {
                val awtImage = imageBitmap.toAwtImage()
                if (!saveAsFile) {
                    copyAwtImageToClipboard(awtImage)
                    return "Đã copy Ảnh Bill sắc nét! Mở Zalo PC / Messenger và bấm Ctrl+V để dán ngay."
                }

                return try {
                    val safeName = fileName.replace(Regex("[^a-zA-Z0-9_\\-]"), "_") + ".png"
                    val dialog = FileDialog(null as Frame?, "Lưu ảnh Phiếu Báo Tiền Phòng", FileDialog.SAVE)
                    dialog.file = safeName
                    dialog.isVisible = true

                    val dir = dialog.directory
                    val selectedFile = dialog.file
                    if (dir != null && selectedFile != null) {
                        val finalName = if (selectedFile.lowercase().endsWith(".png")) selectedFile else "$selectedFile.png"
                        val outFile = File(dir, finalName)
                        ImageIO.write(awtImage, "png", outFile)
                        "Đã lưu ảnh Bill thành công tại: ${outFile.absolutePath}"
                    } else {
                        "Đã hủy lưu file ảnh."
                    }
                } catch (e: Exception) {
                    val fallbackDir = File(System.getProperty("user.home"), "Downloads")
                    if (!fallbackDir.exists()) fallbackDir.mkdirs()
                    val outFile = File(fallbackDir, "${fileName.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}.png")
                    ImageIO.write(awtImage, "png", outFile)
                    "Đã lưu ảnh Bill tại: ${outFile.absolutePath}"
                }
            }
        }
    }
}

private fun copyTextToSystemClipboard(text: String) {
    val selection = StringSelection(text)
    Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, null)
}

private fun copyAwtImageToClipboard(image: Image) {
    val transferable = object : Transferable {
        override fun getTransferDataFlavors(): Array<DataFlavor> = arrayOf(DataFlavor.imageFlavor)
        override fun isDataFlavorSupported(flavor: DataFlavor): Boolean = DataFlavor.imageFlavor.equals(flavor)
        override fun getTransferData(flavor: DataFlavor): Any {
            if (!isDataFlavorSupported(flavor)) throw UnsupportedFlavorException(flavor)
            return image
        }
    }
    Toolkit.getDefaultToolkit().systemClipboard.setContents(transferable, null)
}

private fun openZaloOnDesktop() {
    if (!Desktop.isDesktopSupported()) return
    val desktop = Desktop.getDesktop()
    if (!desktop.isSupported(Desktop.Action.BROWSE)) return
    try {
        desktop.browse(URI("zalo://"))
    } catch (_: Exception) {
        try {
            desktop.browse(URI("https://chat.zalo.me/"))
        } catch (_: Exception) {
            // Ignore if browser cannot be launched
        }
    }
}
