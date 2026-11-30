package com.waxew.hesabet.domain.model

data class AccountDraft(
    val code: String,
    val name: String,
    val typeCode: String,
    val normalBalance: String,
    val parentAccountId: String? = null,
    val allowPosting: Boolean = true,
    val isCashAccount: Boolean = false
)

enum class AccountValidationError {
    EMPTY_CODE,
    INVALID_CODE,
    CODE_TOO_LONG,
    EMPTY_NAME,
    NAME_TOO_LONG,
    INVALID_TYPE,
    INVALID_NORMAL_BALANCE,
    ACCOUNT_CODE_EXISTS,
    ACCOUNT_NOT_FOUND,
    SYSTEM_ACCOUNT_IMMUTABLE,
    PARENT_NOT_FOUND,
    PARENT_TYPE_MISMATCH,
    PARENT_CANNOT_POST,
    PARENT_HAS_POSTINGS,
    MAXIMUM_HIERARCHY_DEPTH,
    ACCOUNT_HAS_CHILDREN,
    ACCOUNT_HAS_BALANCE,
    ACCOUNT_HAS_POSTING_HISTORY,
    PARENT_REQUIRED_FOR_GROUP,
    INVALID_CASH_ACCOUNT_TYPE
}
