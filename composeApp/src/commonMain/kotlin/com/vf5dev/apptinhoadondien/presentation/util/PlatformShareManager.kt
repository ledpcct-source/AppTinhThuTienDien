package com.vf5dev.apptinhoadondien.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

interface BillShareController {
    val isDesktopPlatform: Boolean

    /**
     * Chia sẻ Bill (ưu tiên đính kèm cả ảnh PNG hóa đơn và nội dung văn bản) sang Zalo, Messenger, SMS hoặc ứng dụng khác.
     */
    fun shareBillImageAndText(
        imageBitmap: ImageBitmap?,
        billText: String,
        fileName: String
    ): String

    /**
     * Chia sẻ nguyên văn bản hóa đơn qua Zalo / ứng dụng nhắn tin.
     */
    fun shareBillTextOnly(billText: String): String

    /**
     * Sao chép ảnh hóa đơn vào Clipboard (trên PC dán thẳng Ctrl+V vào Zalo) hoặc lưu file PNG.
     */
    fun exportOrCopyImage(
        imageBitmap: ImageBitmap,
        fileName: String,
        saveAsFile: Boolean = false
    ): String
}

@Composable
expect fun rememberBillShareController(): BillShareController
