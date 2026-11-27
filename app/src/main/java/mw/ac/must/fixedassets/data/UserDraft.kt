package mw.ac.must.fixedassets.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue


/**
 * State and validation for the admin's "Add user" / "Edit user" form.
 * [editing] is the account being changed, or null when creating a new one.
 */
class UserDraft {
    var editing by mutableStateOf<StaffAccount?>(null)
        private set

    var name by mutableStateOf("")
    var staffId by mutableStateOf("")
    var password by mutableStateOf("")
    var role by mutableStateOf(Role.Staff)
    var active by mutableStateOf(true)
    var showErrors by mutableStateOf(false)

    /** Set by the view model when the staff ID is already taken. */
    var takenStaffId by mutableStateOf<String?>(null)

    val isNew: Boolean get() = editing == null

    fun startNew() {
        editing = null
        name = ""
        staffId = ""
        password = ""
        role = Role.Staff
        active = true
        showErrors = false
        takenStaffId = null
    }

    fun startEdit(account: StaffAccount) {
        editing = account
        name = account.user.name
        staffId = account.staffId
        password = ""
        role = account.user.role
        active = account.active
        showErrors = false
        takenStaffId = null
    }

    val nameError: String?
        get() = when {
            name.isBlank() -> "Enter the person’s full name"
            name.trim().length > 100 -> "Use 100 characters or fewer"
            else -> null
        }

    val staffIdError: String?
        get() = when {
            !isNew -> null
            staffId.isBlank() -> "Enter a staff ID"
            staffId.trim().length > 32 -> "Use 32 characters or fewer"
            !staffId.trim().matches(STAFF_ID_PATTERN) -> "Use letters, numbers and dashes only"
            takenStaffId != null && normalizeStaffId(takenStaffId!!) == normalizeStaffId(staffId) ->
                "Staff ID ${normalizeStaffId(staffId)} already has an account"
            else -> null
        }

    val passwordError: String?
        get() = when {
            isNew && password.isEmpty() -> "Set a password for this person"
            password.isNotEmpty() && password.length < MIN_PASSWORD -> "Use at least $MIN_PASSWORD characters"
            password.isNotEmpty() && password.isBlank() -> "Password can’t be only spaces"
            password.length > MAX_PASSWORD -> "Use $MAX_PASSWORD characters or fewer"
            else -> null
        }

    val isValid: Boolean get() = nameError == null && staffIdError == null && passwordError == null

    /** What to send to the server. Only call when [isValid]. */
    fun toRequest(): AccountRequest = AccountRequest(
        staffId = editing?.staffId ?: normalizeStaffId(staffId),
        name = name.trim().replace(Regex("\\s+"), " "),
        role = role,
        active = active,
        password = password.ifEmpty { null },
    )

    /** Forgets the typed password once it has been sent. */
    fun clearPassword() {
        password = ""
    }

    companion object {
        const val MIN_PASSWORD = 8
        const val MAX_PASSWORD = 128
        private val STAFF_ID_PATTERN = Regex("[A-Za-z0-9-]+")
    }
}
