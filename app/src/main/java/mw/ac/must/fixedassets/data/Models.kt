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
 * A login on the app, as an admin sees it. Never holds a password: passwords only travel
 * one way (app → server) in an [AccountRequest], and the server stores them hashed.
 */
data class StaffAccount(
    val user: StaffUser,
    val active: Boolean = true,
    val createdOn: LocalDate? = null,
    val createdBy: String? = null,
) {
    val staffId: String get() = user.staffId
}

/** What the admin's Add / Edit user form sends. [password] is null when editing and left blank. */
data class AccountRequest(
    val staffId: String,
    val name: String,
    val role: Role,
    val active: Boolean,
    val password: String?,
) {
    override fun toString(): String =
        "AccountRequest(staffId=$staffId, name=$name, role=$role, active=$active, password=${if (password == null) "null" else "***"})"
}

/** The dropdown lists on the Register form. Comes from the server when connected. */
data class Lookups(
    /** Category -> sub-categories. */
    val categories: Map<String, List<String>>,
    /** Campus -> buildings. An empty list means "type the building name". */
    val sites: Map<String, List<String>>,
    val departments: List<String>,
    val conditions: List<String>,
)

/** Result of looking up a scanned or typed asset tag. */
sealed interface Lookup {
    data class Found(val asset: Asset) : Lookup
    data class NotFound(val code: String) : Lookup
    data class Failed(val code: String, val message: String) : Lookup
}

/** Asset tag rules shared by scanning, manual entry and the server calls. */
object AssetCodes {
    const val MAX_LENGTH = 64
    private val ALLOWED = Regex("[A-Z0-9][A-Z0-9 ._/-]*")

    /** Trimmed, upper-cased tag, or null if it can't be an asset tag (empty, too long, odd characters). */
    fun normalize(raw: String): String? {
        val clean = raw.trim().uppercase()
        if (clean.isEmpty() || clean.length > MAX_LENGTH) return null
        return clean.takeIf { ALLOWED.matches(it) }
    }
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
