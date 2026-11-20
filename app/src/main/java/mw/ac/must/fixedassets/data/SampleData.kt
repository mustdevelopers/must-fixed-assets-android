package mw.ac.must.fixedassets.data

import java.time.LocalDate

/**
 * Sample data that matches the design. Replace with data from the Laravel API
 * (assets, asset_category, campus/building/room, departments) when the backend is ready.
 */
object SampleData {

    /** Prototype login: staff ID MUST001, password audit123. */
    val staff: List<Pair<String, Pair<String, StaffUser>>> = listOf(
        "MUST001" to ("audit123" to StaffUser(staffId = "MUST001", name = "Tamani Chinyengo")),
    )

    /** Category -> sub-categories (asset_category, parent_id = NULL for categories). */
    val categories: Map<String, List<String>> = linkedMapOf(
        "ICT Equipment" to listOf("Desktop", "Laptop", "Printer", "Projector", "Network device"),
        "Furniture" to listOf("Office desk", "Chair", "Cabinet", "Table", "Shelf"),
        "Office Equipment" to listOf("Photocopier", "Shredder", "Air conditioner"),
        "Lab Equipment" to listOf("Microscope", "Centrifuge", "Balance"),
        "Vehicles" to listOf("Saloon", "Pick-up", "Bus"),
    )

    /** Site -> buildings. */
    val sites: Map<String, List<String>> = linkedMapOf(
        "Ndata Campus – Thyolo" to listOf(
            "Administration Block", "Library", "MIT Block", "NSCES Block", "AMS Block",
            "BISCH Block", "Science Laboratory", "Lecture Theatres", "Student Hostels",
        ),
        "Staff Housing – Ndata" to listOf("Staff Houses"),
    )

    val departments: List<String> = listOf(
        "ICT", "Finance", "Procurement", "Estates", "Registry", "Human Resources", "Library",
        "Malawi Institute of Technology (MIT)",
        "Ndata School of Climate and Earth Sciences (NSCES)",
        "Academy of Medical Sciences (AMS)",
        "Bingu School of Culture and Heritage (BISCH)",
    )

    val conditions: List<String> = listOf("New", "Good", "Fair", "Poor")

    val assets: List<Asset> = listOf(
        Asset(
            tag = "999000",
            name = "pRINTER",
            category = "ICT Equipment",
            subcategory = "Desktop",
            room = "24",
            building = "Administration Block",
            site = "Ndata Campus – Thyolo",
            department = "ICT",
            custodian = "ict",
            serialNumber = "00000",
            condition = "New",
            purchaseDate = LocalDate.of(2026, 11, 20),
            cost = 1_250_000,
            registeredOn = LocalDate.of(2026, 11, 13),
            registeredBy = "Tamani Chinyengo",
        ),
        Asset(
            tag = "FA-000118",
            name = "Dell Latitude 5440 laptop",
            category = "ICT Equipment",
            subcategory = "Laptop",
            room = "Room 105",
            building = "MIT Block",
            site = "Ndata Campus – Thyolo",
            department = "Finance",
            custodian = "Chikondi Banda",
            serialNumber = "5CD3421KQ8",
            condition = "Good",
            purchaseDate = LocalDate.of(2026, 3, 15),
            cost = 2_450_000,
            registeredOn = LocalDate.of(2026, 3, 20),
            registeredBy = "Tamani Chinyengo",
            lastAuditedOn = LocalDate.of(2026, 9, 2),
            lastAuditedBy = "Tamani Chinyengo",
        ),
        Asset(
            tag = "FA-000231",
            name = "Executive desk, oak",
            category = "Furniture",
            subcategory = "Office desk",
            room = "Room 210",
            building = "Administration Block",
            site = "Ndata Campus – Thyolo",
            department = "Human Resources",
            custodian = "Thokozani Phiri",
            serialNumber = "EXD-2209",
            condition = "New",
            purchaseDate = LocalDate.of(2026, 11, 2),
            cost = 850_000,
            registeredOn = LocalDate.of(2026, 11, 17),
            registeredBy = "Tamani Chinyengo",
        ),
    )

    /** Tags offered on the Audit scanner: three on the register, one that is not. */
    val auditPrototypeTags: List<PrototypeTag> = listOf(
        PrototypeTag("FA-000231"),
        PrototypeTag("FA-000118"),
        PrototypeTag("999000"),
        PrototypeTag("FA-999999"),
    )

    /** Tags offered on the Register scanner: a fresh tag and one already in use. */
    val registerPrototypeTags: List<PrototypeTag> = listOf(
        PrototypeTag("FA-000232", "new tag"),
        PrototypeTag("FA-000231", "already used"),
    )
}
