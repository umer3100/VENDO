package com.example.data.repository

import com.example.data.local.VendoDao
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
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class VendoRepository(private val dao: VendoDao) {

    val allJobs: Flow<List<JobPost>> = dao.getAllJobs()
    val allBids: Flow<List<BidProposal>> = dao.getAllBids()
    val allInvoices: Flow<List<Invoice>> = dao.getAllInvoices()
    val allReviews: Flow<List<Review>> = dao.getAllReviews()
    val contractorProfile: Flow<ContractorProfile?> = dao.getContractorProfileFlow()
    val clientProfile: Flow<ClientProfile?> = dao.getClientProfileFlow()
    val allContractors: Flow<List<ContractorProfile>> = dao.getAllContractorProfiles()
    val gpsAlerts: Flow<List<GpsLeadAlert>> = dao.getGpsAlerts()

    suspend fun updateContractorProfile(profile: ContractorProfile) {
        dao.insertOrUpdateProfile(profile)
    }

    suspend fun updateClientProfile(profile: ClientProfile) {
        dao.insertOrUpdateClientProfile(profile)
    }

    fun getJobById(jobId: Long): Flow<JobPost?> = dao.getJobByIdFlow(jobId)
    fun getMilestonesForJob(jobId: Long): Flow<List<Milestone>> = dao.getMilestonesForJob(jobId)
    fun getBidsForJob(jobId: Long): Flow<List<BidProposal>> = dao.getBidsForJob(jobId)
    fun getMessagesForJob(jobId: Long): Flow<List<Message>> = dao.getMessagesForJob(jobId)

    // Calculate distance between two lat/lng points in kilometers (Haversine)
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return String.format(Locale.US, "%.1f", r * c).toDouble()
    }

    suspend fun submitBid(
        jobId: Long,
        contractorId: String,
        contractorName: String,
        contractorTrade: TradeCategory,
        proposedAmount: Double,
        estimatedDays: Int,
        coverLetter: String
    ): Long {
        val bid = BidProposal(
            jobId = jobId,
            contractorId = contractorId,
            contractorName = contractorName,
            contractorTrade = contractorTrade,
            proposedAmount = proposedAmount,
            estimatedDays = estimatedDays,
            coverLetter = coverLetter,
            timestamp = System.currentTimeMillis(),
            status = BidStatus.SUBMITTED
        )
        val bidId = dao.insertBid(bid)
        dao.incrementBidCount(jobId)

        // Add system message
        dao.insertMessage(
            Message(
                jobId = jobId,
                senderId = contractorId,
                senderName = contractorName,
                senderRole = SenderRole.CONTRACTOR,
                text = "Submitted competitive bid for $$proposedAmount with estimated completion in $estimatedDays days."
            )
        )
        return bidId
    }

    suspend fun acceptBid(jobId: Long, bid: BidProposal) {
        dao.updateBidStatus(bid.id, BidStatus.ACCEPTED)
        dao.assignJobToContractor(
            jobId = jobId,
            status = JobStatus.IN_PROGRESS,
            bidId = bid.id,
            contractorId = bid.contractorId,
            contractorName = bid.contractorName
        )

        // Fund existing milestones or default milestones into escrow
        val milestones = dao.getMilestonesForJobList(jobId)
        var totalEscrow = 0.0
        if (milestones.isNotEmpty()) {
            milestones.forEach { m ->
                dao.updateMilestone(m.copy(status = MilestoneStatus.FUNDED_IN_ESCROW))
                totalEscrow += m.amount
            }
        } else {
            // Create default 2 milestones based on bid amount
            val halfAmount = bid.proposedAmount / 2.0
            val m1 = Milestone(
                jobId = jobId,
                title = "Phase 1: Initial Setup & Rough-In",
                description = "Site prep, materials staging, and primary phase installation.",
                amount = halfAmount,
                orderIndex = 1,
                status = MilestoneStatus.FUNDED_IN_ESCROW
            )
            val m2 = Milestone(
                jobId = jobId,
                title = "Phase 2: Final Completion & Inspection",
                description = "Final trade finishes, cleanup, and verification.",
                amount = halfAmount,
                orderIndex = 2,
                status = MilestoneStatus.FUNDED_IN_ESCROW
            )
            dao.insertMilestones(listOf(m1, m2))
            totalEscrow = bid.proposedAmount
        }

        // Lock escrow in contractor profile
        dao.addEscrowLocked(bid.contractorId, totalEscrow)

        // System message
        dao.insertMessage(
            Message(
                jobId = jobId,
                senderId = "system",
                senderName = "Vendo Escrow Bot",
                senderRole = SenderRole.SYSTEM,
                text = "Proposal accepted! Job is now In Progress. Total escrow of $$totalEscrow funded securely into Vendo Escrow.",
                isSystemMilestoneUpdate = true
            )
        )
    }

    suspend fun submitMilestoneWork(milestoneId: Long, jobId: Long, notes: String, contractorName: String) {
        val now = System.currentTimeMillis()
        dao.updateMilestoneSubmission(milestoneId, MilestoneStatus.WORK_SUBMITTED, now, notes)

        val milestone = dao.getMilestoneById(milestoneId)
        val title = milestone?.title ?: "Milestone"
        val amount = milestone?.amount ?: 0.0

        dao.insertMessage(
            Message(
                jobId = jobId,
                senderId = "contractor_001",
                senderName = contractorName,
                senderRole = SenderRole.CONTRACTOR,
                text = "Submitted deliverable for '$title' ($$amount). Notes: $notes. Ready for client inspection & escrow release.",
                isSystemMilestoneUpdate = true
            )
        )
    }

    // 10% Commission Fee calculation and secure escrow release
    suspend fun releaseMilestonePayment(milestoneId: Long, jobId: Long): Invoice? {
        val milestone = dao.getMilestoneById(milestoneId) ?: return null
        val job = dao.getJobById(jobId) ?: return null

        val grossAmount = milestone.amount
        val commissionRate = 0.10 // 10% Vendo commission
        val commissionAmount = grossAmount * commissionRate
        val netPayout = grossAmount - commissionAmount
        val now = System.currentTimeMillis()

        // 1. Mark milestone as paid
        dao.markMilestonePaid(milestoneId, MilestoneStatus.APPROVED_PAID, now)

        // 2. Process contractor wallet & commission update
        val contractorId = job.acceptedContractorId ?: "contractor_001"
        dao.processContractorPayout(
            id = contractorId,
            payoutAmount = netPayout,
            escrowReleased = grossAmount,
            grossAmount = grossAmount,
            commissionAmount = commissionAmount
        )

        // 3. Generate automated invoice
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val invoiceNo = "VND-${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}-${(1000..9999).random()}"
        val invoice = Invoice(
            invoiceNumber = invoiceNo,
            jobId = jobId,
            jobTitle = job.title,
            milestoneId = milestoneId,
            milestoneTitle = milestone.title,
            clientId = job.clientId,
            clientName = job.clientName,
            contractorId = contractorId,
            contractorName = job.acceptedContractorName ?: "Apex Master Contractors LLC",
            issueDate = now,
            grossAmount = grossAmount,
            commissionRate = commissionRate,
            commissionAmount = commissionAmount,
            netContractorPayout = netPayout,
            status = InvoiceStatus.PAID_OUT,
            notes = "Automated Escrow Release: Gross $$grossAmount - 10% Vendo Commission ($$commissionAmount) = Net Payout $$netPayout."
        )
        dao.insertInvoice(invoice)

        // 4. Post system update in chat
        dao.insertMessage(
            Message(
                jobId = jobId,
                senderId = "system",
                senderName = "Vendo Billing Bot",
                senderRole = SenderRole.SYSTEM,
                text = "Milestone '${milestone.title}' ($$grossAmount) APPROVED! Escrow released.\n- Gross Amount: $$grossAmount\n- Vendo 10% Commission: -$$commissionAmount\n- Net Transferred to Contractor: $$netPayout\nInvoice #$invoiceNo generated.",
                isSystemMilestoneUpdate = true
            )
        )

        // 5. Check if all milestones are completed to close the job
        val remainingMilestones = dao.getMilestonesForJobList(jobId)
        val allCompleted = remainingMilestones.all { it.status == MilestoneStatus.APPROVED_PAID }
        if (allCompleted && remainingMilestones.isNotEmpty()) {
            val updatedJob = job.copy(status = JobStatus.COMPLETED, totalPaidOut = job.totalPaidOut + grossAmount)
            dao.updateJob(updatedJob)

            dao.insertMessage(
                Message(
                    jobId = jobId,
                    senderId = "system",
                    senderName = "Vendo System",
                    senderRole = SenderRole.SYSTEM,
                    text = "All project milestones have been fully completed and paid out! The project is officially closed. Please submit your review.",
                    isSystemMilestoneUpdate = true
                )
            )
        }

        return invoice
    }

    suspend fun sendMessage(jobId: Long, senderId: String, senderName: String, senderRole: SenderRole, text: String) {
        val msg = Message(
            jobId = jobId,
            senderId = senderId,
            senderName = senderName,
            senderRole = senderRole,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        dao.insertMessage(msg)
    }

    suspend fun publishJobWithMilestones(
        title: String,
        description: String,
        category: TradeCategory,
        budgetMin: Double,
        budgetMax: Double,
        locationName: String,
        latitude: Double,
        longitude: Double,
        clientId: String,
        clientName: String,
        tenderType: TenderType,
        tenderReferenceNo: String?,
        complianceRequirements: String,
        milestoneList: List<Pair<String, Double>> // Pair(Title, Amount)
    ): Long {
        val job = JobPost(
            title = title,
            description = description,
            category = category,
            budgetMin = budgetMin,
            budgetMax = budgetMax,
            locationName = locationName,
            latitude = latitude,
            longitude = longitude,
            clientId = clientId,
            clientName = clientName,
            tenderType = tenderType,
            tenderReferenceNo = tenderReferenceNo,
            complianceRequirements = complianceRequirements,
            status = JobStatus.OPEN_FOR_BIDS,
            datePosted = System.currentTimeMillis(),
            totalEscrowFunded = 0.0
        )
        val jobId = dao.insertJob(job)

        // Insert milestones
        if (milestoneList.isNotEmpty()) {
            val entities = milestoneList.mapIndexed { index, pair ->
                Milestone(
                    jobId = jobId,
                    title = pair.first,
                    description = "Deliverable milestone #${index + 1}",
                    amount = pair.second,
                    orderIndex = index + 1,
                    status = MilestoneStatus.PENDING_ESCROW
                )
            }
            dao.insertMilestones(entities)
        }

        // Generate GPS alert for contractors nearby
        val profile = dao.getContractorProfile()
        val contractorLat = profile?.latitude ?: 37.7749
        val contractorLng = profile?.longitude ?: -122.4194
        val dist = calculateDistanceKm(contractorLat, contractorLng, latitude, longitude)

        dao.insertGpsAlert(
            GpsLeadAlert(
                jobId = jobId,
                jobTitle = title,
                category = category,
                budgetMin = budgetMin,
                budgetMax = budgetMax,
                distanceKm = dist,
                locationName = "$locationName ($dist km)",
                isTender = tenderType != TenderType.STANDARD_JOB,
                isRead = false
            )
        )

        return jobId
    }

    suspend fun submitReview(
        jobId: Long,
        jobTitle: String,
        reviewerName: String,
        reviewerRole: SenderRole,
        targetContractorId: String,
        rating: Float,
        comment: String,
        tags: String
    ) {
        val review = Review(
            jobId = jobId,
            jobTitle = jobTitle,
            reviewerName = reviewerName,
            reviewerRole = reviewerRole,
            targetContractorId = targetContractorId,
            rating = rating,
            comment = comment,
            tags = tags,
            date = System.currentTimeMillis()
        )
        dao.insertReview(review)
    }

    suspend fun updateGpsLocation(lat: Double, lng: Double) {
        dao.updateGpsLocation("contractor_001", lat, lng)
    }

    suspend fun markAlertRead(alertId: Long) {
        dao.markAlertRead(alertId)
    }

    suspend fun markAllAlertsRead() {
        dao.markAllAlertsRead()
    }
}
