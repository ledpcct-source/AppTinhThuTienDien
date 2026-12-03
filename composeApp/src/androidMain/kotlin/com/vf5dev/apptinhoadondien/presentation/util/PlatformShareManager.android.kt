package com.vf5dev.apptinhoadondien.presentation.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

@Composable
actual fun rememberBillShareController(): BillShareController {
    val context = LocalContext.current
    return remember(context) {
        object : BillShareController {
            override val isDesktopPlatform: Boolean = false

            override fun shareBillImageAndText(
                imageBitmap: ImageBitmap?,
                billText: String,
                fileName: String
            ): String {
                if (imageBitmap == null) {
                    return shareBillTextOnly(billText)
                }

                return try {
                    val uri = writeBitmapToCacheUri(context, imageBitmap, fileName)
                    copyTextToClipboard(context, billText)

                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, billText)
                        clipData = ClipData.newRawUri(fileName, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    val chooser = Intent.createChooser(sendIntent, "Gửi hóa đơn qua Zalo / ứng dụng khác").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(chooser)
                    "Đã mở chia sẻ ảnh Bill (kèm sao chép nội dung tin nhắn)!"
                } catch (e: Exception) {
                    shareBillTextOnly(billText)
                }
            }

            override fun shareBillTextOnly(billText: String): String {
                return try {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, billText)
                    }
                    val chooser = Intent.createChooser(sendIntent, "Gửi nội dung Bill qua Zalo / ứng dụng khác").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(chooser)
                    "Đã mở menu chọn ứng dụng chia sẻ (Zalo, Messenger, SMS...)!"
                } catch (e: Exception) {
                    copyTextToClipboard(context, billText)
                    "Đã sao chép nội dung Bill vào bộ nhớ tạm!"
                }
            }

            override fun exportOrCopyImage(
                imageBitmap: ImageBitmap,
                fileName: String,
                saveAsFile: Boolean
            ): String {
                return shareBillImageAndText(imageBitmap, "", fileName)
            }
        }
    }
}

private fun writeBitmapToCacheUri(
    context: Context,
    imageBitmap: ImageBitmap,
    fileName: String
) = run {
    val dir = File(context.cacheDir, "shared_bills")
    if (!dir.exists()) dir.mkdirs()
    val safeName = fileName.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
    val outFile = File(dir, "$safeName.png")
    FileOutputStream(outFile).use { stream ->
        imageBitmap.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, stream)
    }
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
}

private fun copyTextToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("BillPhongTro", text))
}
