package com.example.myapplication.ui

import androidx.compose.ui.graphics.Color

/** Bộ biểu tượng và màu sắc có sẵn để người dùng chọn cho mỗi thói quen. */
object HabitPresets {
    val icons = listOf("💧", "🏃", "📚", "🧘", "😴", "🥗", "✍️", "💪", "🚭", "🎨", "🙏", "⭐")

    // (mã màu hex, tên hiển thị)
    val colors = listOf(
        "4CAF84" to "Xanh lá",
        "4FA8E0" to "Xanh dương",
        "FFA94D" to "Cam",
        "9575CD" to "Tím",
        "F06FA0" to "Hồng",
        "E57373" to "Đỏ",
        "FFC94D" to "Vàng",
        "4DB6AC" to "Ngọc"
    )

    const val defaultIcon = "⭐"
    const val defaultColor = "4FA8E0"
}

/** Chuyển mã màu hex (vd "4FA8E0") của thói quen thành Color để vẽ giao diện. */
fun habitColor(hex: String): Color =
    try {
        Color(("FF" + hex).toLong(16))
    } catch (e: Exception) {
        Color(0xFF4FA8E0)
    }


