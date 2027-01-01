package com.melkpro.app.domain.permission

enum class RoleCode(val titleFa: String) {
    OWNER("مالک بنگاه"),
    MANAGER("مدیر داخلی"),
    CONSULTANT("مشاور املاک"),
    ACCOUNTANT("حسابدار"),
    SECRETARY("منشی");

    companion object {
        fun from(code: String): RoleCode =
            entries.firstOrNull { it.name.equals(code, ignoreCase = true) } ?: OWNER
    }
}

object RbacPolicy {
    private val map = mapOf(
        RoleCode.OWNER to setOf("properties:write", "properties:delete", "customers:write", "contracts:write", "finance:write", "employees:write", "backup:export"),
        RoleCode.MANAGER to setOf("properties:write", "properties:delete", "customers:write", "contracts:write", "finance:write", "backup:export"),
        RoleCode.CONSULTANT to setOf("properties:write", "customers:write"),
        RoleCode.ACCOUNTANT to setOf("finance:write"),
        RoleCode.SECRETARY to setOf("customers:write")
    )

    fun can(role: RoleCode, permission: String): Boolean = map[role]?.contains(permission) == true
}
