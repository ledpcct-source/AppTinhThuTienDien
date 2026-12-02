package com.vf5dev.apptinhoadondien.presentation.theme

import androidx.compose.ui.graphics.Color

// Primary Brand Colors
val ElectricIndigo = Color(0xFF4F46E5)
val ElectricBlue = Color(0xFF2563EB)
val ElectricCyan = Color(0xFF06B6D4)
val ElectricYellow = Color(0xFFFACC15)

// 5 Bậc Thang Colors (Theo chuẩn Google Stitch EVN WattWise)
val Tier1Green = Color(0xFF10B981)      // Bậc 1: 0 - 50/100 kWh (Emerald Green - Tiết kiệm, an toàn)
val Tier2Lime = Color(0xFF0EA5E9)       // Bậc 2: 51/101 - 100/200 kWh (Sky Blue - Mức bình thường)
val Tier3Amber = Color(0xFFF59E0B)      // Bậc 3: 101/201 - 200/400 kWh (Electric Amber - Trung bình)
val Tier4Orange = Color(0xFFF97316)     // Bậc 4: 201/401 - 300/700 kWh (Vivid Orange - Bắt đầu cao)
val Tier5Red = Color(0xFFEF4444)        // Bậc 5+: Từ 301/701 kWh trở lên (Crimson - Cao nhất, cảnh báo)

// Dark Surfaces (Material Design 3 - WCAG AAA tương phản cao)
val DarkBg = Color(0xFF0F172A)          // Slate 900 - Nền canvas tối chuẩn M3
val DarkCard = Color(0xFF1E293B)        // Slate 800 - Bề mặt thẻ Level 1
val DarkCardElevated = Color(0xFF334155)// Slate 700 - Bề mặt thẻ Level 2
val DarkBorder = Color(0xFF334155)      // Viền phân tách
val TextPrimaryDark = Color(0xFFF8FAFC) // Slate 50 - Chữ trắng ngọc, tương phản 15:1
val TextMutedDark = Color(0xFFCBD5E1)   // Slate 300 - Chữ xám sáng, tương phản 8.5:1
val MoneyHighlightDark = Color(0xFF38BDF8) // Electric Sky Blue - Nổi bật trên nền tối

// Light Surfaces (Material Design 3 - WCAG AAA tương phản cao)
val LightBg = Color(0xFFF8FAFC)         // Slate 50 - Nền canvas sáng nhẹ dịu mắt
val LightCard = Color(0xFFFFFFFF)       // Trắng tinh khôi Level 1
val LightCardElevated = Color(0xFFF1F5F9)// Slate 100 - Bề mặt Level 2
val LightBorder = Color(0xFFE2E8F0)     // Slate 200 - Viền phân tách mỏng tinh tế
val TextPrimaryLight = Color(0xFF0F172A)// Slate 900 - Chữ đen than, tương phản 16:1
val TextMutedLight = Color(0xFF475569)  // Slate 600 - Chữ xám đậm, tương phản 7:1
val MoneyHighlightLight = Color(0xFF1E3A8A) // EVN Deep Navy - Đậm đà, uy tín M3
