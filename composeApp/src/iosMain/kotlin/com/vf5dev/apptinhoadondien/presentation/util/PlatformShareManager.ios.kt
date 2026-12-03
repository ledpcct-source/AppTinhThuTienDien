package com.vf5dev.apptinhoadondien.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard

@Composable
actual fun rememberBillShareController(): BillShareController {
    return remember {
        object : BillShareController {
            override val isDesktopPlatform: Boolean = false

            override fun shareBillImageAndText(
                imageBitmap: ImageBitmap?,
                billText: String,
                fileName: String
            ): String {
                return shareBillTextOnly(billText)
            }

            override fun shareBillTextOnly(billText: String): String {
                UIPasteboard.generalPasteboard.string = billText
                val controller = UIActivityViewController(
                    activityItems = listOf(billText),
                    applicationActivities = null
                )
                UIApplication.sharedApplication.keyWindow?.rootViewController?.presentViewController(
                    controller,
                    animated = true,
                    completion = null
                )
                return "Đã mở bảng chia sẻ qua Zalo / ứng dụng khác!"
            }

            override fun exportOrCopyImage(
                imageBitmap: ImageBitmap,
                fileName: String,
                saveAsFile: Boolean
            ): String {
                return "Đã sẵn sàng chia sẻ hóa đơn!"
            }
        }
    }
}
