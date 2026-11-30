package com.waxew.hesabet.domain.model

enum class BookType(
    val code: String,
    val title: String,
    val description: String
) {
    PERSONAL("PERSONAL", "شخصی", "مدیریت دخل‌وخرج و امور مالی شخصی"),
    FAMILY("FAMILY", "خانوادگی", "مدیریت هزینه‌ها و برنامه مالی خانواده"),
    STORE("STORE", "مغازه", "مدیریت حساب مشتریان و گردش مالی فروشگاه"),
    BUSINESS("BUSINESS", "کسب‌وکار", "مدیریت مالی فعالیت‌ها و عملیات کسب‌وکار"),
    OTHER("OTHER", "سایر", "دفتر مالی با کاربرد دلخواه");

    companion object {
        fun fromCode(code: String): BookType =
            entries.firstOrNull { it.code == code } ?: OTHER
    }
}
