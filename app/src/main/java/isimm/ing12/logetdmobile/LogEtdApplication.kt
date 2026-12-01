package isimm.ing12.logetdmobile

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import isimm.ing12.logetdmobile.data.local.AppDatabase
import isimm.ing12.logetdmobile.data.local.OwnerListingRegistry
import isimm.ing12.logetdmobile.data.local.SessionManager
import isimm.ing12.logetdmobile.data.remote.ApiClient
import isimm.ing12.logetdmobile.data.repository.FavoritesRepository
import isimm.ing12.logetdmobile.data.repository.OwnerAccommodationRepository
import isimm.ing12.logetdmobile.data.repository.UserRequestRepository
import kotlinx.coroutines.runBlocking

/**
 * Application class providing global singletons for Database, Repositories, and SessionManager.
 */
class LogEtdApplication : Application(), ImageLoaderFactory {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val sessionManager: SessionManager by lazy { SessionManager(this) }
    val favoritesRepository: FavoritesRepository by lazy { FavoritesRepository() }
    val userRequestRepository: UserRequestRepository by lazy { UserRequestRepository(database.userRequestDao()) }
    val ownerAccommodationRepository: OwnerAccommodationRepository by lazy { OwnerAccommodationRepository(database.ownerAccommodationDao()) }
    val ownerListingRegistry: OwnerListingRegistry by lazy { OwnerListingRegistry(this) }

    override fun onCreate() {
        super.onCreate()
        ApiClient.tokenProvider = {
            runBlocking { sessionManager.getAccessToken() }
        }
        Coil.setImageLoader(this)
    }

    /**
     * Coil image loader for backend listing photos.
     *
     * The underlying client only sends the Bearer token to `/api/v1/...` routes,
     * so third-party image hosts are never authenticated with the user token.
     */
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient(ApiClient.imageHttpClient)
            .crossfade(true)
            .build()
    }
}
