package ir.miladmedia.sadegi.data.model

import androidx.compose.ui.graphics.ImageBitmap

enum class AppCategory(val titleFa: String) {
    COMMUNICATION("ارتباطات"),
    TOOLS("ابزارها"),
    FINANCE("مالی و بانکی"),
    MEDIA("رسانه"),
    OTHER("سایر")
}

data class AppItem(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val category: AppCategory
) {
    companion object {
        fun inferCategory(packageName: String, label: String): AppCategory {
            val key = (packageName + " " + label).lowercase()
            return when {
                key.containsAny("dialer", "contacts", "mms", "messaging", "telegram", "whatsapp", "eitaa", "bale", "rubika", "soroush", "تلفن", "پیام") -> AppCategory.COMMUNICATION
                key.containsAny("bank", "sadad", "ap", "pay", "snapp", "digipay", "بلو", "بانک", "همراه", "پرداخت") -> AppCategory.FINANCE
                key.containsAny("camera", "gallery", "video", "music", "audio", "youtube", "aparat", "گالری", "دوربین", "موسیقی") -> AppCategory.MEDIA
                key.containsAny("calc", "clock", "settings", "files", "calendar", "notes", "تنظیمات", "تقویم", "ماشین حساب", "فایل") -> AppCategory.TOOLS
                else -> AppCategory.OTHER
            }
        }

        private fun String.containsAny(vararg needles: String): Boolean =
            needles.any { this.contains(it) }
    }
}
