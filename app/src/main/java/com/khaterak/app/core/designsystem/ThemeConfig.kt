package com.khaterak.app.core.designsystem

enum class AppThemeMode(val title: String) {
    SYSTEM("خودکار سیستم"),
    LIGHT("روز (روشن)"),
    DARK("شب (تیره)")
}

enum class AppColorPalette(val title: String, val description: String) {
    KRAFT_WARM("کاغذ کاهی گرم", "حس اصیل کاغذ کاهی و جوهر قهوه‌ای"),
    MOONLIGHT_BLUE("شب مهتابی", "آرامش آبی نقره‌ای و مهتاب"),
    FOREST_SAGE("سبز جنگلی", "طراوت طبیعت و برگ‌های سبز"),
    ROSE_GOLD("رز طلایی", "لطافت گلبرگ و گرمای طلایی")
}

enum class AppBackgroundStyle(val title: String) {
    AURORA_MIST("مه سپیده‌دم مدرن"),
    KRAFT_BOKEH("بوکه طلایی کاغذی"),
    MIDNIGHT_OCEAN("اعماق اقیانوس آرام"),
    FOREST_MORNING("صبح مه آلود جنگل")
}
