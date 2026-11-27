package mw.ac.must.fixedassets.data

import java.time.LocalDate

/**
 * Sample data that matches the design. Replace with data from the Laravel API
 * (assets, asset_category, campus/building/room, departments) when the backend is ready.
 */
object SampleData {

    /**
     * Prototype logins. MUST001 / audit123 is an admin (can manage users);
     * MUST002 / staff123 is a regular staff account. Not used when the app is connected to the server.
     */
    val staffAccounts: List<StaffAccount> = listOf(
        StaffAccount(user = StaffUser(staffId = "MUST001", name = "Tamani Chinyengo", role = Role.Admin)),
        StaffAccount(user = StaffUser(staffId = "MUST002", name = "Chikondi Banda", role = Role.Staff)),
    )

    val staffPasswords: Map<String, String> = mapOf(
        "MUST001" to "audit123",
        "MUST002" to "staff123",
    )

    /** Category -> sub-categories (asset_category, parent_id = NULL for categories). */
    val categories: Map<String, List<String>> = linkedMapOf(
        "ICT Equipment" to listOf("Desktop", "Laptop", "Printer", "Projector", "Network device"),
        "Furniture" to listOf("Office desk", "Chair", "Cabinet", "Table", "Shelf"),
        "Office Equipment" to listOf("Photocopier", "Shredder", "Air conditioner"),
        "Lab Equipment" to listOf("Microscope", "Centrifuge", "Balance"),
        "Vehicles" to listOf("Saloon", "Pick-up", "Bus"),
    )

    /**
     * MUST campuses -> buildings. A campus with an empty list has no building list yet,
     * so the Register form lets the user type the building name instead.
     */
    val sites: Map<String, List<String>> = linkedMapOf(
        "Ndata Campus – Thyolo" to listOf(
            "Administration Block",
            "Library",
            "Cafeteria",
            "Clinic",
            "Auditorium",
            "Classes Block A",
            "Classes Block B",
            "Classes Block C",
            "Classes Block D",
            "Workshop (Ceramics and Engineering)",
            "Residence Hall 1",
            "Residence Hall 2",
            "Residence Hall 3",
            "Residence Hall 4",
            "Residence Hall 5",
            "Residence Hall 6",
            "Residence Hall 7",
            "Residence Hall 8",
            "Chinese Camp Residence",
        ),
        "BT City Campus – Blantyre" to emptyList(),
        "Chigumula Campus – Blantyre" to emptyList(),
        "Nathenje Campus – Lilongwe" to emptyList(),
    )

    val departments: List<String> = listOf(
        "ICT", "Finance", "Procurement", "Estates", "Registry", "Human Resources", "Library",
        "Malawi Institute of Technology (MIT)",
        "Ndata School of Climate and Earth Sciences (NSCES)",
        "Academy of Medical Sciences (AMS)",
        "Bingu School of Culture and Heritage (BISCH)",
    )

    val conditions: List<String> = listOf("New", "Good", "Fair", "Poor")

    val lookups: Lookups get() = Lookups(categories, sites, departments, conditions)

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
            building = "Classes Block A",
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
}
