package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BidProposal
import com.example.data.model.BidStatus
import com.example.data.model.ClientProfile
import com.example.data.model.ContractorProfile
import com.example.data.model.GpsLeadAlert
import com.example.data.model.Invoice
import com.example.data.model.JobPost
import com.example.data.model.JobStatus
import com.example.data.model.Message
import com.example.data.model.Milestone
import com.example.data.model.MilestoneStatus
import com.example.data.model.Review
import com.example.data.model.TenderType
import kotlinx.coroutines.flow.Flow

@Dao
interface VendoDao {
    // --- Jobs ---
    @Query("SELECT * FROM jobs ORDER BY datePosted DESC")
    fun getAllJobs(): Flow<List<JobPost>>

    @Query("SELECT * FROM jobs WHERE tenderType != 'STANDARD_JOB' ORDER BY datePosted DESC")
    fun getTenderJobs(): Flow<List<JobPost>>

    @Query("SELECT * FROM jobs WHERE clientId = :clientId ORDER BY datePosted DESC")
    fun getJobsByClient(clientId: String): Flow<List<JobPost>>

    @Query("SELECT * FROM jobs WHERE status = :status ORDER BY datePosted DESC")
    fun getJobsByStatus(status: JobStatus): Flow<List<JobPost>>

    @Query("SELECT * FROM jobs WHERE id = :jobId")
    fun getJobByIdFlow(jobId: Long): Flow<JobPost?>

    @Query("SELECT * FROM jobs WHERE id = :jobId")
    suspend fun getJobById(jobId: Long): JobPost?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobPost): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<JobPost>)

    @Update
    suspend fun updateJob(job: JobPost)

    @Query("UPDATE jobs SET status = :status, acceptedBidId = :bidId, acceptedContractorId = :contractorId, acceptedContractorName = :contractorName WHERE id = :jobId")
    suspend fun assignJobToContractor(jobId: Long, status: JobStatus, bidId: Long, contractorId: String, contractorName: String)

    @Query("UPDATE jobs SET bidsCount = bidsCount + 1 WHERE id = :jobId")
    suspend fun incrementBidCount(jobId: Long)

    // --- Milestones ---
    @Query("SELECT * FROM milestones WHERE jobId = :jobId ORDER BY orderIndex ASC")
    fun getMilestonesForJob(jobId: Long): Flow<List<Milestone>>

    @Query("SELECT * FROM milestones WHERE jobId = :jobId ORDER BY orderIndex ASC")
    suspend fun getMilestonesForJobList(jobId: Long): List<Milestone>

    @Query("SELECT * FROM milestones WHERE id = :milestoneId")
    suspend fun getMilestoneById(milestoneId: Long): Milestone?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(milestone: Milestone): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestones(milestones: List<Milestone>)

    @Update
    suspend fun updateMilestone(milestone: Milestone)

    @Query("UPDATE milestones SET status = :status, completionDate = :completionDate, submissionNotes = :notes WHERE id = :milestoneId")
    suspend fun updateMilestoneSubmission(milestoneId: Long, status: MilestoneStatus, completionDate: Long, notes: String)

    @Query("UPDATE milestones SET status = :status, paidDate = :paidDate WHERE id = :milestoneId")
    suspend fun markMilestonePaid(milestoneId: Long, status: MilestoneStatus, paidDate: Long)

    // --- Bids ---
    @Query("SELECT * FROM bids WHERE jobId = :jobId ORDER BY timestamp DESC")
    fun getBidsForJob(jobId: Long): Flow<List<BidProposal>>

    @Query("SELECT * FROM bids WHERE contractorId = :contractorId ORDER BY timestamp DESC")
    fun getBidsByContractor(contractorId: String): Flow<List<BidProposal>>

    @Query("SELECT * FROM bids ORDER BY timestamp DESC")
    fun getAllBids(): Flow<List<BidProposal>>

    @Query("SELECT * FROM bids WHERE id = :bidId")
    suspend fun getBidById(bidId: Long): BidProposal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBid(bid: BidProposal): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBids(bids: List<BidProposal>)

    @Update
    suspend fun updateBid(bid: BidProposal)

    @Query("UPDATE bids SET status = :status WHERE id = :bidId")
    suspend fun updateBidStatus(bidId: Long, status: BidStatus)

    // --- Messages ---
    @Query("SELECT * FROM messages WHERE jobId = :jobId ORDER BY timestamp ASC")
    fun getMessagesForJob(jobId: Long): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<Message>)

    // --- Invoices ---
    @Query("SELECT * FROM invoices ORDER BY issueDate DESC")
    fun getAllInvoices(): Flow<List<Invoice>>

    @Query("SELECT * FROM invoices WHERE jobId = :jobId ORDER BY issueDate DESC")
    fun getInvoicesForJob(jobId: Long): Flow<List<Invoice>>

    @Query("SELECT * FROM invoices WHERE id = :invoiceId")
    suspend fun getInvoiceById(invoiceId: Long): Invoice?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(invoices: List<Invoice>)

    @Update
    suspend fun updateInvoice(invoice: Invoice)

    // --- Reviews ---
    @Query("SELECT * FROM reviews ORDER BY date DESC")
    fun getAllReviews(): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE targetContractorId = :contractorId ORDER BY date DESC")
    fun getReviewsForContractor(contractorId: String): Flow<List<Review>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<Review>)

    // --- Contractor Profile ---
    @Query("SELECT * FROM contractor_profile WHERE id = :id")
    fun getContractorProfileFlow(id: String = "contractor_001"): Flow<ContractorProfile?>

    @Query("SELECT * FROM contractor_profile WHERE id = :id")
    suspend fun getContractorProfile(id: String = "contractor_001"): ContractorProfile?

    @Query("SELECT * FROM contractor_profile")
    fun getAllContractorProfiles(): Flow<List<ContractorProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: ContractorProfile)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContractorProfiles(profiles: List<ContractorProfile>)

    @Query("UPDATE contractor_profile SET walletBalance = walletBalance + :payoutAmount, escrowLockedBalance = escrowLockedBalance - :escrowReleased, totalEarningsLifetime = totalEarningsLifetime + :grossAmount, totalCommissionPaidLifetime = totalCommissionPaidLifetime + :commissionAmount WHERE id = :id")
    suspend fun processContractorPayout(id: String, payoutAmount: Double, escrowReleased: Double, grossAmount: Double, commissionAmount: Double)

    @Query("UPDATE contractor_profile SET escrowLockedBalance = escrowLockedBalance + :amount WHERE id = :id")
    suspend fun addEscrowLocked(id: String, amount: Double)

    @Query("UPDATE contractor_profile SET latitude = :lat, longitude = :lng WHERE id = :id")
    suspend fun updateGpsLocation(id: String, lat: Double, lng: Double)

    // --- Client Profile ---
    @Query("SELECT * FROM client_profiles WHERE id = :id")
    fun getClientProfileFlow(id: String = "client_001"): Flow<ClientProfile?>

    @Query("SELECT * FROM client_profiles WHERE id = :id")
    suspend fun getClientProfile(id: String = "client_001"): ClientProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateClientProfile(profile: ClientProfile)

    // --- GPS Alerts ---
    @Query("SELECT * FROM gps_alerts ORDER BY timestamp DESC")
    fun getGpsAlerts(): Flow<List<GpsLeadAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGpsAlert(alert: GpsLeadAlert): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGpsAlerts(alerts: List<GpsLeadAlert>)

    @Query("UPDATE gps_alerts SET isRead = 1 WHERE id = :alertId")
    suspend fun markAlertRead(alertId: Long)

    @Query("UPDATE gps_alerts SET isRead = 1")
    suspend fun markAllAlertsRead()
}
