package mw.ac.must.fixedassets.data

import java.time.LocalDate

enum class Role(val label: String, val description: String) {
    Staff("Staff", "Can audit and register assets"),
    Admin("Admin", "Can also create and manage user accounts"),
}

data class StaffUser(
    val staffId: String,
    val name: String,
    val role: Role = Role.Staff,
) {
    val isAdmin: Boolean get() = role == Role.Admin

    val firstName: String get() = name.substringBefore(' ')
    val initials: String
        get() = name.split(' ')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}

/**
 * A login on the app. The password is kept in memory for the prototype only;
 * the Laravel API will store hashed passwords and the app will never see them.
 */
data class StaffAccount(
    val user: StaffUser,
    val password: String,
    val active: Boolean = true,
    val createdOn: LocalDate? = null,
    val createdBy: String? = null,
) {
    val staffId: String get() = user.staffId
}

data class Asset(
    val tag: String,
    val name: String,
    val category: String,
    val subcategory: String,
    val room: String,
    val building: String,
    val site: String,
    val department: String,
    val custodian: String,
    val serialNumber: String,
    val condition: String,
    /** Not collected by the Register form; filled in for assets that come from the register. */
    val purchaseDate: LocalDate? = null,
    val cost: Long? = null,
    val registeredOn: LocalDate,
    val registeredBy: String,
    val lastAuditedOn: LocalDate? = null,
    val lastAuditedBy: String? = null,
) {
    /** "ICT Equipment · Desktop" */
    val categoryLine: String get() = joinNonBlank(" · ", category, subcategory)

    /** "24, Block A" */
    val roomLine: String get() = joinNonBlank(", ", room, building)

    /** "Administration Block, Ndata Campus – Thyolo" */
    val locationLine: String get() = joinNonBlank(", ", building, site)
}

internal fun joinNonBlank(separator: String, vararg parts: String): String =
    parts.filter { it.isNotBlank() }.joinToString(separator)
