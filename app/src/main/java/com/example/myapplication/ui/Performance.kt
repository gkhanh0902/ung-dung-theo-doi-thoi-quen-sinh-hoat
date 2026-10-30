package com.example.myapplication.ui

/** Thông tin cấp độ người dùng dựa trên tổng điểm. */
data class LevelInfo(
    val emoji: String,
    val title: String,
    val points: Int,
    val nextThreshold: Int?,
    val progress: Float
)

/** Nhận xét + gợi ý cải thiện cho một thói quen, dựa trên % hoàn thành gần đây. */
data class HabitEvaluation(val emoji: String, val label: String, val suggestion: String)

/** Tính điểm thưởng, cấp độ và đưa ra đánh giá/gợi ý cải thiện. */
object PerformanceEvaluator {

    // (điểm tối thiểu, emoji, tên cấp độ)
    private val levels = listOf(
        Triple(0, "🌱", "Người mới bắt đầu"),
        Triple(100, "🔥", "Kiên trì"),
        Triple(300, "💪", "Chăm chỉ"),
        Triple(700, "🏆", "Bền bỉ"),
        Triple(1500, "👑", "Bậc thầy thói quen")
    )

    fun levelInfo(points: Int): LevelInfo {
        val idx = levels.indexOfLast { points >= it.first }
        val (minPoints, emoji, title) = levels[idx]
        val next = levels.getOrNull(idx + 1)
        val progress = if (next == null) 1f
        else ((points - minPoints).toFloat() / (next.first - minPoints)).coerceIn(0f, 1f)
        return LevelInfo(emoji, title, points, next?.first, progress)
    }

    fun evaluationFor(completionRatePercent: Int): HabitEvaluation = when {
        completionRatePercent >= 80 -> HabitEvaluation(
            "🌟", "Xuất sắc",
            "Bạn đang duy trì rất tốt! Thử tăng mục tiêu một chút để thử thách bản thân hơn."
        )
        completionRatePercent >= 50 -> HabitEvaluation(
            "👍", "Khá tốt",
            "Khá ổn nhưng chưa đều. Thử đặt giờ nhắc nhở cố định mỗi ngày để dễ nhớ hơn."
        )
        completionRatePercent >= 20 -> HabitEvaluation(
            "⚠️", "Cần cố gắng",
            "Mục tiêu có thể đang hơi cao. Thử giảm số lần mỗi chu kỳ để dễ duy trì hơn."
        )
        else -> HabitEvaluation(
            "🌧️", "Mới bắt đầu lại",
            "Đừng bỏ cuộc! Bắt đầu lại với mục tiêu nhỏ hơn và bật nhắc nhở hàng ngày."
        )
    }
}

