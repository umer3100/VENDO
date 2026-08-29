package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class JobStatus(val displayName: String) {
    OPEN_FOR_BIDS("Open for Bids"),
    IN_PROGRESS("In Progress"),
    UNDER_REVIEW("Under Review"),
    COMPLETED("Completed"),
    PAID("Paid & Closed"),
    CANCELLED("Cancelled")
}

enum class TenderType(val displayName: String) {
    STANDARD_JOB("Local Service Job"),
    GOVERNMENT("Government Public Tender"),
    PRIVATE_RFP("Private / Corporate RFP"),
    COMMERCIAL("Commercial Contract")
}

enum class TradeCategory(val displayName: String, val iconName: String) {
    ELECTRICAL("Electrical", "bolt"),
    PLUMBING("Plumbing", "water_drop"),
    HVAC("HVAC & Cooling", "air"),
    GENERAL_CONTRACTING("General Contracting", "construction"),
    ROOFING("Roofing & Siding", "roofing"),
    CARPENTRY("Carpentry & Framing", "handyman"),
    MASONRY("Masonry & Concrete", "foundation"),
    PAINTING("Painting & Finishing", "format_paint"),
    CIVIL_INFRASTRUCTURE("Civil & Roads", "engineering"),
    LANDSCAPING("Landscaping & Site", "park")
}

enum class MilestoneStatus(val displayName: String) {
    PENDING_ESCROW("Pending Escrow Funding"),
    FUNDED_IN_ESCROW("Funded in Escrow"),
    WORK_SUBMITTED("Work Submitted for Approval"),
    APPROVED_PAID("Approved & Paid Out"),
    DISPUTED("In Dispute")
}

enum class BidStatus(val displayName: String) {
    SUBMITTED("Bid Submitted"),
    SHORTLISTED("Shortlisted"),
    ACCEPTED("Bid Accepted"),
    REJECTED("Declined"),
    WITHDRAWN("Withdrawn")
}

enum class SenderRole {
    CLIENT,
    CONTRACTOR,
    SYSTEM
}

enum class InvoiceStatus(val displayName: String) {
    DRAFT("Draft"),
    ISSUED("Issued to Client"),
    ESCROW_HELD("Held in Escrow"),
    PAID_OUT("Settled & Paid Out")
}

enum class VerificationStatus(val displayName: String) {
    UNVERIFIED("Not Submitted"),
    PENDING_REVIEW("Pending Verification"),
    VERIFIED("Legally Verified"),
    REJECTED("Action Required")
}

data class RankTierInfo(
    val rank: Int, // 1 to 10 (1 is top, 10 is least)
    val title: String,
    val scoreRange: String,
    val colorHex: String,
    val description: String,
    val badgeLabel: String
)

object RankingEngine {
    val RANK_TIERS = listOf(
        RankTierInfo(1, "Elite Master Partner", "90-100 pts", "#1A73E8", "Top 1% Tier: 100% Legal Docs + Police + NTN + Degree + 30+ Projects", "RANK #1 ELITE"),
        RankTierInfo(2, "Prime Certified Contractor", "80-89 pts", "#188038", "Top Tier: Full Legal Verification + 20+ Completed Projects", "RANK #2 PRIME"),
        RankTierInfo(3, "Senior Verified Vendor", "70-79 pts", "#4285F4", "High Trust: CNIC + Police Clearance + Degrees Verified", "RANK #3 SENIOR"),
        RankTierInfo(4, "Established Contractor", "60-69 pts", "#34A853", "Verified Business: CNIC + Police + NTN Tax License", "RANK #4 PRO"),
        RankTierInfo(5, "Verified Practitioner", "50-59 pts", "#F29900", "Certified Worker: CNIC + Police Clearance Approved", "RANK #5 VERIFIED"),
        RankTierInfo(6, "Standard Certified", "40-49 pts", "#FBBC05", "Standard Profile: CNIC + Trade Education Verified", "RANK #6 STANDARD"),
        RankTierInfo(7, "Active Associate", "30-39 pts", "#5F6368", "Basic Active: National Identity CNIC Approved", "RANK #7 ASSOCIATE"),
        RankTierInfo(8, "Basic Verified", "20-29 pts", "#80868B", "Partial Profile: CNIC in Review & Phone Verified", "RANK #8 BASIC"),
        RankTierInfo(9, "Document Pending Tier", "10-19 pts", "#D93025", "Needs Attention: Legal Documents Awaiting Submission", "RANK #9 PENDING"),
        RankTierInfo(10, "Unverified Profile", "0-9 pts", "#EA4335", "New Profile: Unverified. Must upload CNIC & Police Certificate", "RANK #10 NEW")
    )

    fun getTier(rank: Int): RankTierInfo {
        val clamped = rank.coerceIn(1, 10)
        return RANK_TIERS.firstOrNull { it.rank == clamped } ?: RANK_TIERS.last()
    }

    fun calculateRankScore(profile: ContractorProfile): Pair<Int, Int> {
        var score = 0
        // 1. CNIC / National ID (20 pts)
        if (profile.cnicVerified) score += 20
        else if (profile.cnicFrontAttached && profile.cnicBackAttached) score += 10

        // 2. Police Clearance Certificate (20 pts)
        if (profile.policeCertVerified) score += 20
        else if (profile.policeCertAttached) score += 10

        // 3. Education / Trade Certifications (15 pts)
        if (profile.educationVerified) score += 15
        else if (profile.educationCertAttached) score += 8

        // 4. Company Tax / NTN / Chamber Registration (15 pts)
        if (profile.companyTaxVerified) score += 15
        else if (profile.companyTaxDocAttached) score += 8

        // 5. Insurance & Surety Bond (10 pts)
        if (profile.isBonded && profile.isInsured) score += 10
        else if (profile.isBonded || profile.isInsured) score += 5

        // 6. Completed Projects Record (up to 10 pts: 1 pt per 3 projects)
        val projectPts = (profile.completedProjects / 3).coerceAtMost(10)
        score += projectPts

        // 7. Rating Record (up to 10 pts)
        val ratingPts = when {
            profile.rating >= 4.9f -> 10
            profile.rating >= 4.7f -> 8
            profile.rating >= 4.5f -> 6
            profile.rating >= 4.0f -> 4
            else -> 2
        }
        score += ratingPts

        // Calculate Rank (1 is top, 10 is least)
        val rank = when {
            score >= 90 -> 1
            score >= 80 -> 2
            score >= 70 -> 3
            score >= 60 -> 4
            score >= 50 -> 5
            score >= 40 -> 6
            score >= 30 -> 7
            score >= 20 -> 8
            score >= 10 -> 9
            else -> 10
        }
        return Pair(rank, score)
    }
}

@Entity(tableName = "client_profiles")
data class ClientProfile(
    @PrimaryKey val id: String = "client_001",
    val fullName: String = "Sarah Jenkins",
    val organizationName: String = "Vanguard Commercial & Civic Holdings",
    val clientType: String = "Corporate Enterprise & Civic Sponsor",
    val cnicOrTaxId: String = "35201-9876543-2",
    val isCnicAttached: Boolean = true,
    val cnicVerificationStatus: VerificationStatus = VerificationStatus.VERIFIED,
    val phone: String = "+1 (555) 234-5678",
    val email: String = "sarah.jenkins@vanguardcivic.org",
    val address: String = "Civic Center District, Bay Ave, Suite 900",
    val totalJobsPosted: Int = 12,
    val rating: Float = 4.9f,
    val memberSince: String = "March 2024"
)

@Entity(tableName = "jobs")
data class JobPost(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: TradeCategory,
    val budgetMin: Double,
    val budgetMax: Double,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val clientId: String,
    val clientName: String,
    val clientRating: Float = 4.8f,
    val isClientVerified: Boolean = true,
    val minRequiredRank: Int = 10, // 1 = Rank 1 Elite only, 10 = Open to all ranks
    val datePosted: Long = System.currentTimeMillis(),
    val deadlineDays: Int = 14,
    val status: JobStatus = JobStatus.OPEN_FOR_BIDS,
    val tenderType: TenderType = TenderType.STANDARD_JOB,
    val tenderReferenceNo: String? = null,
    val complianceRequirements: String = "CNIC Verified, Police Clearance, Licensed & Bonded",
    val requiredEquipment: String = "Standard commercial trade equipment",
    val bidsCount: Int = 0,
    val acceptedBidId: Long? = null,
    val acceptedContractorId: String? = null,
    val acceptedContractorName: String? = null,
    val totalEscrowFunded: Double = 0.0,
    val totalPaidOut: Double = 0.0
)

@Entity(tableName = "milestones")
data class Milestone(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val title: String,
    val description: String,
    val amount: Double,
    val orderIndex: Int = 1,
    val status: MilestoneStatus = MilestoneStatus.PENDING_ESCROW,
    val submissionNotes: String? = null,
    val completionDate: Long? = null,
    val paidDate: Long? = null
)

@Entity(tableName = "bids")
data class BidProposal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val contractorId: String,
    val contractorName: String,
    val contractorTrade: TradeCategory,
    val proposedAmount: Double,
    val estimatedDays: Int,
    val coverLetter: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: BidStatus = BidStatus.SUBMITTED,
    val contractorRating: Float = 4.95f,
    val contractorRank: Int = 1, // Rank 1 to 10
    val completedProjectsCount: Int = 38,
    val isVerifiedContractor: Boolean = true,
    val hasCnicVerified: Boolean = true,
    val hasPoliceCertVerified: Boolean = true,
    val hasEducationVerified: Boolean = true,
    val hasCompanyTaxVerified: Boolean = true
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val senderId: String,
    val senderName: String,
    val senderRole: SenderRole,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSystemMilestoneUpdate: Boolean = false,
    val attachmentName: String? = null
)

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val jobId: Long,
    val jobTitle: String,
    val milestoneId: Long? = null,
    val milestoneTitle: String? = null,
    val clientId: String,
    val clientName: String,
    val contractorId: String,
    val contractorName: String,
    val issueDate: Long = System.currentTimeMillis(),
    val grossAmount: Double,
    val commissionRate: Double = 0.10, // 10% Vendo platform fee
    val commissionAmount: Double = grossAmount * commissionRate,
    val netContractorPayout: Double = grossAmount - commissionAmount,
    val status: InvoiceStatus = InvoiceStatus.ISSUED,
    val notes: String = "Automated invoice generated by Vendo billing engine"
)

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val jobTitle: String,
    val reviewerName: String,
    val reviewerRole: SenderRole,
    val targetContractorId: String,
    val rating: Float,
    val comment: String,
    val tags: String = "On-time, Professional, Quality Work",
    val date: Long = System.currentTimeMillis()
)

@Entity(tableName = "contractor_profile")
data class ContractorProfile(
    @PrimaryKey val id: String = "contractor_001",
    val fullName: String = "Marcus Vance",
    val businessName: String = "Apex Master Contractors LLC",
    val tradeSpecialty: TradeCategory = TradeCategory.GENERAL_CONTRACTING,
    val secondaryTrades: String = "Electrical, Civil Infrastructure, HVAC",
    val phone: String = "+1 (555) 892-4412",
    val email: String = "marcus@apexcontractors.com",
    val address: String = "742 Evergreen Terrace, Bay District",
    val experienceYears: Int = 14,
    val bio: String = "Licensed Master Builder & Certified Civil/Electrical Engineer. Top-ranked contractor delivering high-precision residential remodels, corporate RFPs, and civic infrastructure projects.",
    val rating: Float = 4.95f,
    val reviewCount: Int = 42,
    val completedProjects: Int = 38,
    val hourlyRate: Double = 95.0,
    val distanceRadiusKm: Double = 40.0,
    val latitude: Double = 37.7749,
    val longitude: Double = -122.4194,
    val walletBalance: Double = 16450.0,
    val escrowLockedBalance: Double = 7800.0,
    val totalEarningsLifetime: Double = 94200.0,
    val totalCommissionPaidLifetime: Double = 9420.0,

    // Legal Verification Documents (A to Z Full Verification Suite)
    // 1. CNIC / National Identity Card
    val cnicNumber: String = "35201-1234567-1",
    val cnicFrontAttached: Boolean = true,
    val cnicBackAttached: Boolean = true,
    val cnicVerified: Boolean = true,

    // 2. Police Character & Verification Certificate
    val policeCertificateNo: String = "POL-2026-KH-88219",
    val policeStation: String = "Bay Central District Police Headquarters",
    val policeCertAttached: Boolean = true,
    val policeCertVerified: Boolean = true,

    // 3. Educational & Trade Qualifications / Diplomas
    val educationDegree: String = "B.Sc Civil Engineering & Master Electrician (C-10)",
    val educationInstitute: String = "State Technical Institute of Engineering & CSLB Board",
    val educationCertAttached: Boolean = true,
    val educationVerified: Boolean = true,

    // 4. Company Registration & NTN Tax ID
    val companyRegistrationNo: String = "NTN-7849201-4 / SECP-LLC-2016",
    val chamberOfCommerce: String = "Chamber of Commerce & Commercial Registry #CC-9012",
    val companyTaxDocAttached: Boolean = true,
    val companyTaxVerified: Boolean = true,

    // 5. Insurance & Surety Bond
    val insurancePolicyNo: String = "POL-GL-2026-99214 ($2M Commercial General Liability)",
    val insuranceAttached: Boolean = true,
    val isInsured: Boolean = true,
    val bondCertificateNo: String = "BOND-SURETY-500K-88 ($500K Performance Bond)",
    val bondAttached: Boolean = true,
    val isBonded: Boolean = true,
    val isLicensed: Boolean = true,

    val isGpsRadarActive: Boolean = true
) {
    val rankInfo: Pair<Int, Int>
        get() = RankingEngine.calculateRankScore(this)

    val rank: Int
        get() = rankInfo.first

    val rankScore: Int
        get() = rankInfo.second

    val rankTier: RankTierInfo
        get() = RankingEngine.getTier(rank)
}

@Entity(tableName = "gps_alerts")
data class GpsLeadAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val jobTitle: String,
    val category: TradeCategory,
    val budgetMin: Double,
    val budgetMax: Double,
    val distanceKm: Double,
    val locationName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isTender: Boolean = false,
    val isRead: Boolean = false
)

