package mw.ac.must.fixedassets.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate

/** The Register > Details form. Kept in the ViewModel so it survives going to the scanner and back. */
class RegisterDraft {
    var name by mutableStateOf("")
    var category by mutableStateOf("")
        private set
    var subcategory by mutableStateOf("")
    var serialNumber by mutableStateOf("")
    var condition by mutableStateOf("New")
    var site by mutableStateOf("")
        private set
    var building by mutableStateOf("")
    var room by mutableStateOf("")
    var department by mutableStateOf("")
    var custodian by mutableStateOf("")
    var purchaseDate by mutableStateOf<LocalDate?>(null)
    var cost by mutableStateOf("")

    /** Errors stay hidden until the user first presses "Next". */
    var showErrors by mutableStateOf(false)

    fun selectCategory(value: String) {
        if (value != category) {
            category = value
            subcategory = ""
        }
    }

    fun selectSite(value: String) {
        if (value != site) {
            site = value
            building = ""
        }
    }

    val costValue: Long? get() = cost.filter { it.isDigit() }.toLongOrNull()

    val nameError: String? get() = if (name.isBlank()) "Enter the asset name" else null
    val categoryError: String? get() = if (category.isBlank()) "Choose a category" else null
    val siteError: String? get() = if (site.isBlank()) "Choose a site" else null
    val buildingError: String? get() = if (building.isBlank()) "Choose a building" else null
    val departmentError: String? get() = if (department.isBlank()) "Choose a department" else null
    val purchaseDateError: String? get() = if (purchaseDate == null) "Pick the purchase date" else null
    val costError: String? get() = if (costValue == null) "Enter the cost" else null

    val isValid: Boolean
        get() = listOf(
            nameError, categoryError, siteError, buildingError,
            departmentError, purchaseDateError, costError,
        ).all { it == null }

    /** "ICT Equipment · Desktop" */
    val categoryLine: String get() = joinNonBlank(" · ", category, subcategory)

    /** "Administration Block, Ndata Campus – Thyolo" */
    val locationLine: String get() = joinNonBlank(", ", building, site)

    /** "ICT Equipment · Desktop · Administration Block, Ndata Campus – Thyolo" */
    val summaryLine: String get() = joinNonBlank(" · ", category, subcategory, locationLine)

    fun toAsset(tag: String, registeredBy: String, today: LocalDate = LocalDate.now()): Asset = Asset(
        tag = tag,
        name = name.trim(),
        category = category,
        subcategory = subcategory,
        room = room.trim(),
        building = building,
        site = site,
        department = department,
        custodian = custodian.trim(),
        serialNumber = serialNumber.trim(),
        condition = condition,
        purchaseDate = purchaseDate ?: today,
        cost = costValue ?: 0,
        registeredOn = today,
        registeredBy = registeredBy,
    )

    fun reset() {
        name = ""
        category = ""
        subcategory = ""
        serialNumber = ""
        condition = "New"
        site = ""
        building = ""
        room = ""
        department = ""
        custodian = ""
        purchaseDate = null
        cost = ""
        showErrors = false
    }
}
