package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.BidProposal
import com.example.data.model.BidStatus
import com.example.data.model.ClientProfile
import com.example.data.model.ContractorProfile
import com.example.data.model.GpsLeadAlert
import com.example.data.model.Invoice
import com.example.data.model.InvoiceStatus
import com.example.data.model.JobPost
import com.example.data.model.JobStatus
import com.example.data.model.Message
import com.example.data.model.Milestone
import com.example.data.model.MilestoneStatus
import com.example.data.model.Review
import com.example.data.model.SenderRole
import com.example.data.model.TenderType
import com.example.data.model.TradeCategory
import com.example.data.model.VerificationStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class VendoTypeConverters {
    @TypeConverter
    fun fromJobStatus(value: JobStatus): String = value.name
    @TypeConverter
    fun toJobStatus(value: String): JobStatus = try { JobStatus.valueOf(value) } catch (e: Exception) { JobStatus.OPEN_FOR_BIDS }

    @TypeConverter
    fun fromTenderType(value: TenderType): String = value.name
    @TypeConverter
    fun toTenderType(value: String): TenderType = try { TenderType.valueOf(value) } catch (e: Exception) { TenderType.STANDARD_JOB }

    @TypeConverter
    fun fromTradeCategory(value: TradeCategory): String = value.name
    @TypeConverter
    fun toTradeCategory(value: String): TradeCategory = try { TradeCategory.valueOf(value) } catch (e: Exception) { TradeCategory.GENERAL_CONTRACTING }

    @TypeConverter
    fun fromMilestoneStatus(value: MilestoneStatus): String = value.name
    @TypeConverter
    fun toMilestoneStatus(value: String): MilestoneStatus = try { MilestoneStatus.valueOf(value) } catch (e: Exception) { MilestoneStatus.PENDING_ESCROW }

    @TypeConverter
    fun fromBidStatus(value: BidStatus): String = value.name
    @TypeConverter
    fun toBidStatus(value: String): BidStatus = try { BidStatus.valueOf(value) } catch (e: Exception) { BidStatus.SUBMITTED }

    @TypeConverter
    fun fromSenderRole(value: SenderRole): String = value.name
    @TypeConverter
    fun toSenderRole(value: String): SenderRole = try { SenderRole.valueOf(value) } catch (e: Exception) { SenderRole.SYSTEM }

    @TypeConverter
    fun fromInvoiceStatus(value: InvoiceStatus): String = value.name
    @TypeConverter
    fun toInvoiceStatus(value: String): InvoiceStatus = try { InvoiceStatus.valueOf(value) } catch (e: Exception) { InvoiceStatus.ISSUED }

    @TypeConverter
    fun fromVerificationStatus(value: VerificationStatus): String = value.name
    @TypeConverter
    fun toVerificationStatus(value: String): VerificationStatus = try { VerificationStatus.valueOf(value) } catch (e: Exception) { VerificationStatus.VERIFIED }
}

@Database(
    entities = [
        JobPost::class,
        Milestone::class,
        BidProposal::class,
        Message::class,
        Invoice::class,
        Review::class,
        ContractorProfile::class,
        ClientProfile::class,
        GpsLeadAlert::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(VendoTypeConverters::class)
abstract class VendoDatabase : RoomDatabase() {
    abstract fun vendoDao(): VendoDao

    companion object {
        @Volatile
        private var INSTANCE: VendoDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): VendoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VendoDatabase::class.java,
                    "vendo_marketplace_database.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(VendoDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class VendoDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database.vendoDao())
                    }
                }
            }

            suspend fun populateDatabase(dao: VendoDao) {
                dao.insertOrUpdateProfile(SeedData.initialProfile)
                dao.insertOrUpdateClientProfile(SeedData.initialClientProfile)
                dao.insertContractorProfiles(SeedData.sampleRankedContractors)
                dao.insertJobs(SeedData.sampleJobs)
                dao.insertMilestones(SeedData.sampleMilestones)
                dao.insertBids(SeedData.sampleBids)
                dao.insertMessages(SeedData.sampleMessages)
                dao.insertInvoices(SeedData.sampleInvoices)
                dao.insertReviews(SeedData.sampleReviews)
                dao.insertGpsAlerts(SeedData.sampleGpsAlerts)
            }
        }
    }
}
