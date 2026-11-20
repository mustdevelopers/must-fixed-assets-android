package mw.ac.must.fixedassets.data

import androidx.compose.runtime.mutableStateListOf
import java.time.LocalDate

/**
 * Where assets come from. The in-memory version below drives the prototype;
 * swap in an implementation that calls the Laravel API without touching the screens.
 */
interface AssetRepository {
    val assets: List<Asset>
    fun find(code: String): Asset?
    fun add(asset: Asset)
    fun markAudited(tag: String, date: LocalDate, by: String)
}

interface AuthService {
    fun signIn(staffId: String, password: String): StaffUser?
}

class InMemoryAssetRepository(seed: List<Asset> = SampleData.assets) : AssetRepository {
    private val items = mutableStateListOf<Asset>().apply { addAll(seed) }

    override val assets: List<Asset> get() = items

    override fun find(code: String): Asset? {
        val key = normalize(code)
        if (key.isEmpty()) return null
        return items.firstOrNull { normalize(it.tag) == key }
    }

    override fun add(asset: Asset) {
        items.add(asset)
    }

    override fun markAudited(tag: String, date: LocalDate, by: String) {
        val index = items.indexOfFirst { normalize(it.tag) == normalize(tag) }
        if (index >= 0) items[index] = items[index].copy(lastAuditedOn = date, lastAuditedBy = by)
    }

    companion object {
        fun normalize(code: String): String = code.trim().uppercase()
    }
}

class SampleAuthService : AuthService {
    override fun signIn(staffId: String, password: String): StaffUser? =
        SampleData.staff
            .firstOrNull { (id, credentials) -> id.equals(staffId.trim(), ignoreCase = true) && credentials.first == password }
            ?.second
            ?.second
}
