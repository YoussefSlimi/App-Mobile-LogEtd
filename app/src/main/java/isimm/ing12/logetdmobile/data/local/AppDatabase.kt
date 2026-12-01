package isimm.ing12.logetdmobile.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import isimm.ing12.logetdmobile.data.local.dao.FavoriteDao
import isimm.ing12.logetdmobile.data.local.dao.OwnerAccommodationDao
import isimm.ing12.logetdmobile.data.local.dao.UserRequestDao
import isimm.ing12.logetdmobile.data.local.entity.FavoriteEntity
import isimm.ing12.logetdmobile.data.local.entity.OwnerAccommodationEntity
import isimm.ing12.logetdmobile.data.local.entity.UserRequestEntity

/**
 * Single Room Database instance for LogEtdMobile application local persistence.
 */
@Database(
    entities = [FavoriteEntity::class, UserRequestEntity::class, OwnerAccommodationEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao
    abstract fun userRequestDao(): UserRequestDao
    abstract fun ownerAccommodationDao(): OwnerAccommodationDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE owner_accommodations ADD COLUMN ownerId TEXT NOT NULL DEFAULT 'owner_default'")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_requests ADD COLUMN tenantId TEXT NOT NULL DEFAULT 'tenant_default'")
                db.execSQL("ALTER TABLE user_requests ADD COLUMN ownerId TEXT NOT NULL DEFAULT 'owner_default'")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "logetd_mobile_db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
