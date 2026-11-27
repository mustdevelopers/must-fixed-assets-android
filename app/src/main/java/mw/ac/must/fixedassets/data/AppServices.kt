package mw.ac.must.fixedassets.data

import android.content.Context
import mw.ac.must.fixedassets.BuildConfig
import mw.ac.must.fixedassets.data.api.ApiAssetRepository
import mw.ac.must.fixedassets.data.api.ApiAuthService
import mw.ac.must.fixedassets.data.api.ApiClient
import mw.ac.must.fixedassets.data.api.KeystoreTokenStore

/**
 * Chooses where data comes from:
 * - no API address set (the default) → sample data in memory, nothing saved;
 * - `must.apiBaseUrl=https://…` in local.properties → the web app's API and its shared database.
 */
class AppServices(val assets: AssetRepository, val auth: AuthService, val usesServer: Boolean) {
    companion object {
        fun create(context: Context): AppServices {
            val baseUrl = BuildConfig.API_BASE_URL
            if (baseUrl.isBlank()) {
                return AppServices(InMemoryAssetRepository(), InMemoryAuthService(), usesServer = false)
            }
            val client = ApiClient(baseUrl, KeystoreTokenStore(context), allowCleartext = BuildConfig.DEBUG)
            return AppServices(ApiAssetRepository(client), ApiAuthService(client), usesServer = true)
        }
    }
}
