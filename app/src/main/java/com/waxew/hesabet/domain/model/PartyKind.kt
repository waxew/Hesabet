package com.waxew.hesabet.domain.model

enum class PartyKind(val code: String, val title: String) {
    PERSON("PERSON", "شخص حقیقی"),
    COMPANY("COMPANY", "شرکت / مجموعه"),
    OTHER("OTHER", "سایر");

    companion object {
        fun fromCode(code: String): PartyKind =
            entries.firstOrNull { it.code == code } ?: OTHER
    }
}

enum class PartyRole(val code: String, val title: String) {
    CUSTOMER("CUSTOMER", "مشتری"),
    SUPPLIER("SUPPLIER", "فروشنده / تأمین‌کننده"),
    PARTNER("PARTNER", "شریک"),
    COLLEAGUE("COLLEAGUE", "همکار"),
    OTHER("OTHER", "سایر");

    companion object {
        fun fromCode(code: String): PartyRole? =
            entries.firstOrNull { it.code == code }
    }
}
