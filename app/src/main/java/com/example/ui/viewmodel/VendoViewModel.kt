package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BidProposal
import com.example.data.model.ClientProfile
import com.example.data.model.ContractorProfile
import com.example.data.model.GpsLeadAlert
import com.example.data.model.Invoice
import com.example.data.model.JobPost
import com.example.data.model.Message
import com.example.data.model.Milestone
import com.example.data.model.RankingEngine
import com.example.data.model.Review
import com.example.data.model.SenderRole
import com.example.data.model.TenderType
import com.example.data.model.TradeCategory
import com.example.data.model.VerificationStatus
import com.example.data.repository.VendoRepository
import com.example.ui.components.LoadingOverlayType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val title: String) {
    DASHBOARD("Control Panel"),
    JOBS_EXPLORER("Bids & Tenders"),
    VENDOR_RANKINGS("Vendor Ranks (1-10)"),
    REGISTRATION_VERIFY("ID & Legal Verify"),
    GPS_RADAR("GPS Radar"),
    PROJECTS("Milestones"),
    INVOICES("Billing & Invoices"),
    MESSAGES("Messages"),
    PROFILE("Profile & Wallet")
}

enum class UserRole(val label: String) {
    CONTRACTOR("Contractor"),
    CLIENT("Client / Employer")
}

data class GpsLocationPreset(
    val name: String,
    val description: String,
    val lat: Double,
    val lng: Double
)

class VendoViewModel(val repository: VendoRepository) : ViewModel() {

    // Role & Navigation
    private val _currentRole = MutableStateFlow(UserRole.CONTRACTOR)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _selectedJobId = MutableStateFlow<Long?>(null)
    val selectedJobId: StateFlow<Long?> = _selectedJobId.asStateFlow()

    private val _selectedContractor = MutableStateFlow<ContractorProfile?>(null)
    val selectedContractor: StateFlow<ContractorProfile?> = _selectedContractor.asStateFlow()

    // Filters for Jobs & Tenders
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<TradeCategory?>(null)
    val selectedCategory: StateFlow<TradeCategory?> = _selectedCategory.asStateFlow()

    private val _selectedTenderType = MutableStateFlow<TenderType?>(null)
    val selectedTenderType: StateFlow<TenderType?> = _selectedTenderType.asStateFlow()

    private val _maxDistanceKm = MutableStateFlow(50.0)
    val maxDistanceKm: StateFlow<Double> = _maxDistanceKm.asStateFlow()

    // Vendor Directory Filters
    private val _vendorSearchQuery = MutableStateFlow("")
    val vendorSearchQuery: StateFlow<String> = _vendorSearchQuery.asStateFlow()

    private val _selectedRankFilter = MutableStateFlow<Int?>(null) // null = all ranks, or 1 to 10
    val selectedRankFilter: StateFlow<Int?> = _selectedRankFilter.asStateFlow()

    // Location presets
    val locationPresets = listOf(
        GpsLocationPreset("Civic Center / Downtown", "San Francisco Metro Area", 37.7749, -122.4194),
        GpsLocationPreset("Tech Innovation Park", "Silicon Valley South Bay", 37.7650, -122.4050),
        GpsLocationPreset("Harbor & Industrial Docks", "Port Logistics District", 37.7300, -122.3800),
        GpsLocationPreset("Sunset & Ocean Beach", "West Residential Zone", 37.7550, -122.4800)
    )
    private val _currentLocation = MutableStateFlow(locationPresets[0])
    val currentLocation: StateFlow<GpsLocationPreset> = _currentLocation.asStateFlow()

    // UI Dialog & Sheet states
    private val _activeInvoicePreview = MutableStateFlow<Invoice?>(null)
    val activeInvoicePreview: StateFlow<Invoice?> = _activeInvoicePreview.asStateFlow()

    private val _activeReviewJob = MutableStateFlow<JobPost?>(null)
    val activeReviewJob: StateFlow<JobPost?> = _activeReviewJob.asStateFlow()

    private val _activeBidJob = MutableStateFlow<JobPost?>(null)
    val activeBidJob: StateFlow<JobPost?> = _activeBidJob.asStateFlow()

    private val _showPostJobDialog = MutableStateFlow(false)
    val showPostJobDialog: StateFlow<Boolean> = _showPostJobDialog.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Global Loading Overlay State
    private val _isGlobalLoading = MutableStateFlow(false)
    val isGlobalLoading: StateFlow<Boolean> = _isGlobalLoading.asStateFlow()

    private val _globalLoadingTitle = MutableStateFlow("Synchronizing Data...")
    val globalLoadingTitle: StateFlow<String> = _globalLoadingTitle.asStateFlow()

    private val _globalLoadingSubtitle = MutableStateFlow<String?>("Connecting to Vendo Cloud Engine")
    val globalLoadingSubtitle: StateFlow<String?> = _globalLoadingSubtitle.asStateFlow()

    private val _globalLoadingType = MutableStateFlow(LoadingOverlayType.GENERAL_SYNC)
    val globalLoadingType: StateFlow<LoadingOverlayType> = _globalLoadingType.asStateFlow()

    // Data streams from repository
    val allJobs: StateFlow<List<JobPost>> = repository.allJobs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allBids: StateFlow<List<BidProposal>> = repository.allBids.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allInvoices: StateFlow<List<Invoice>> = repository.allInvoices.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allReviews: StateFlow<List<Review>> = repository.allReviews.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val profile: StateFlow<ContractorProfile?> = repository.contractorProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val clientProfile: StateFlow<ClientProfile?> = repository.clientProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allContractors: StateFlow<List<ContractorProfile>> = repository.allContractors.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val gpsAlerts: StateFlow<List<GpsLeadAlert>> = repository.gpsAlerts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val selectedJob: StateFlow<JobPost?> = combine(allJobs, _selectedJobId) { jobs, id ->
        jobs.find { it.id == id }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Filtered Jobs based on search, trade, tender type, and distance
    val filteredJobs: StateFlow<List<JobPost>> = combine(
        allJobs,
        _searchQuery,
        _selectedCategory,
        _selectedTenderType
    ) { jobsList, query, cat, tender ->
        jobsList.filter { job ->
            val matchesQuery = query.isBlank() ||
                    job.title.contains(query, ignoreCase = true) ||
                    job.description.contains(query, ignoreCase = true) ||
                    (job.tenderReferenceNo?.contains(query, ignoreCase = true) == true) ||
                    job.locationName.contains(query, ignoreCase = true)

            val matchesCategory = cat == null || job.category == cat
            val matchesTenderType = tender == null || job.tenderType == tender

            matchesQuery && matchesCategory && matchesTenderType
        }
    }.combine(_maxDistanceKm) { filtered, maxDist ->
        val loc = _currentLocation.value
        filtered.filter { job ->
            val distance = repository.calculateDistanceKm(loc.lat, loc.lng, job.latitude, job.longitude)
            distance <= maxDist
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Filtered Contractors for Vendor Directory (1-10 Rank System)
    val filteredContractors: StateFlow<List<ContractorProfile>> = combine(
        allContractors,
        _vendorSearchQuery,
        _selectedRankFilter
    ) { list, query, rankFilter ->
        list.filter { contractor ->
            val matchesQuery = query.isBlank() ||
                    contractor.fullName.contains(query, ignoreCase = true) ||
                    contractor.businessName.contains(query, ignoreCase = true) ||
                    contractor.tradeSpecialty.displayName.contains(query, ignoreCase = true) ||
                    contractor.secondaryTrades.contains(query, ignoreCase = true)

            val matchesRank = if (rankFilter == null) true else {
                contractor.rankTier.rank == rankFilter
            }
            matchesQuery && matchesRank
        }.sortedBy { it.rankTier.rank } // Rank 1 is top, Rank 10 is bottom
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun getMilestonesFlow(jobId: Long) = repository.getMilestonesForJob(jobId)
    fun getBidsFlow(jobId: Long) = repository.getBidsForJob(jobId)
    fun getMessagesFlow(jobId: Long) = repository.getMessagesForJob(jobId)

    fun calculateDistance(job: JobPost): Double {
        val loc = _currentLocation.value
        return repository.calculateDistanceKm(loc.lat, loc.lng, job.latitude, job.longitude)
    }

    // Role switcher
    fun toggleRole() {
        _currentRole.value = if (_currentRole.value == UserRole.CONTRACTOR) {
            UserRole.CLIENT
        } else {
            UserRole.CONTRACTOR
        }
    }

    fun setRole(role: UserRole) {
        _currentRole.value = role
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectJob(jobId: Long?) {
        _selectedJobId.value = jobId
    }

    fun selectContractor(contractor: ContractorProfile?) {
        _selectedContractor.value = contractor
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setVendorSearchQuery(query: String) {
        _vendorSearchQuery.value = query
    }

    fun setRankFilter(rank: Int?) {
        _selectedRankFilter.value = rank
    }

    fun setCategory(category: TradeCategory?) {
        _selectedCategory.value = category
    }

    fun setTenderType(tenderType: TenderType?) {
        _selectedTenderType.value = tenderType
    }

    fun setMaxDistance(km: Double) {
        _maxDistanceKm.value = km
    }

    fun setLocation(preset: GpsLocationPreset) {
        _currentLocation.value = preset
        viewModelScope.launch {
            repository.updateGpsLocation(preset.lat, preset.lng)
            showSnackbar("GPS Location updated to ${preset.name}")
        }
    }

    fun openBidDialog(job: JobPost) {
        _activeBidJob.value = job
    }

    fun closeBidDialog() {
        _activeBidJob.value = null
    }

    fun openPostJobDialog() {
        _showPostJobDialog.value = true
    }

    fun closePostJobDialog() {
        _showPostJobDialog.value = false
    }

    fun openInvoicePreview(invoice: Invoice) {
        _activeInvoicePreview.value = invoice
    }

    fun closeInvoicePreview() {
        _activeInvoicePreview.value = null
    }

    fun openReviewDialog(job: JobPost) {
        _activeReviewJob.value = job
    }

    fun closeReviewDialog() {
        _activeReviewJob.value = null
    }

    fun showSnackbar(msg: String) {
        _snackbarMessage.value = msg
    }

    fun dismissSnackbar() {
        _snackbarMessage.value = null
    }

    fun setGlobalLoading(
        isLoading: Boolean,
        title: String = "Synchronizing Data...",
        subtitle: String? = null,
        type: LoadingOverlayType = LoadingOverlayType.GENERAL_SYNC
    ) {
        _globalLoadingTitle.value = title
        _globalLoadingSubtitle.value = subtitle
        _globalLoadingType.value = type
        _isGlobalLoading.value = isLoading
    }

    fun dismissGlobalLoading() {
        _isGlobalLoading.value = false
    }

    /**
     * Fetches and synchronizes latest project bid proposals from backend with global loading feedback.
     */
    fun fetchProjectBids(jobId: Long? = null, jobTitle: String? = null) {
        viewModelScope.launch {
            val titleText = if (jobTitle != null) "Syncing Bids for '$jobTitle'" else "Fetching Project Bid Proposals..."
            setGlobalLoading(
                isLoading = true,
                title = titleText,
                subtitle = "Querying Vendo cloud backend for verified contractor bids & rankings...",
                type = LoadingOverlayType.PROJECT_BIDS
            )
            delay(750) // Simulate fast network roundtrip
            dismissGlobalLoading()
            val count = if (jobId != null) allBids.value.count { it.jobId == jobId } else allBids.value.size
            showSnackbar("Synchronized $count bid proposal(s) from backend server.")
        }
    }

    /**
     * Synchronizes full application dataset (tenders, bids, escrow, and vendor rankings) with the backend.
     */
    fun refreshBackendData() {
        viewModelScope.launch {
            setGlobalLoading(
                isLoading = true,
                title = "Synchronizing Vendo Cloud...",
                subtitle = "Syncing live tenders, project bid lists, escrow vault, and contractor ranks...",
                type = LoadingOverlayType.GENERAL_SYNC
            )
            delay(850)
            dismissGlobalLoading()
            showSnackbar("Cloud synchronization complete. All data up to date.")
        }
    }

    /**
     * Calibrates geolocation radar against backend tender positions.
     */
    fun refreshGeolocationRadar(locationName: String? = null) {
        viewModelScope.launch {
            val name = locationName ?: _currentLocation.value.name
            setGlobalLoading(
                isLoading = true,
                title = "Calibrating Geolocation Radar...",
                subtitle = "Acquiring satellite fixes & computing Haversine proximity for $name...",
                type = LoadingOverlayType.GEOLOCATION
            )
            delay(650)
            dismissGlobalLoading()
            showSnackbar("GPS radar calibrated for $name.")
        }
    }

    // Contractor & Client Profile & Verification Actions
    fun updateContractorProfile(updated: ContractorProfile) {
        viewModelScope.launch {
            repository.updateContractorProfile(updated)
            val (rank, score) = RankingEngine.calculateRankScore(updated)
            val rankInfo = RankingEngine.getTier(rank)
            showSnackbar("Profile updated! Trust Score: $score/100 • Current Rank: #${rankInfo.rank} (${rankInfo.title})")
        }
    }

    fun updateClientProfile(updated: ClientProfile) {
        viewModelScope.launch {
            repository.updateClientProfile(updated)
            showSnackbar("Client identity & legal documents updated successfully!")
        }
    }

    fun toggleContractorDocVerification(docType: String) {
        val curr = profile.value ?: return
        viewModelScope.launch {
            val updated = when (docType) {
                "CNIC" -> curr.copy(cnicVerified = !curr.cnicVerified, cnicFrontAttached = true, cnicBackAttached = true)
                "POLICE" -> curr.copy(policeCertVerified = !curr.policeCertVerified, policeCertAttached = true)
                "EDUCATION" -> curr.copy(educationVerified = !curr.educationVerified, educationCertAttached = true)
                "COMPANY_TAX" -> curr.copy(companyTaxVerified = !curr.companyTaxVerified, companyTaxDocAttached = true)
                "INSURANCE" -> curr.copy(isInsured = !curr.isInsured, insuranceAttached = true)
                "BOND" -> curr.copy(isBonded = !curr.isBonded, bondAttached = true)
                else -> curr
            }
            repository.updateContractorProfile(updated)
            val (rank, score) = RankingEngine.calculateRankScore(updated)
            val rankInfo = RankingEngine.getTier(rank)
            showSnackbar("Updated $docType verification. New Rank: #${rankInfo.rank} (${rankInfo.title})")
        }
    }

    fun toggleClientCnicVerification() {
        val curr = clientProfile.value ?: return
        viewModelScope.launch {
            val newStatus = if (curr.cnicVerificationStatus == VerificationStatus.VERIFIED) {
                VerificationStatus.PENDING_REVIEW
            } else {
                VerificationStatus.VERIFIED
            }
            val updated = curr.copy(cnicVerificationStatus = newStatus, isCnicAttached = true)
            repository.updateClientProfile(updated)
            showSnackbar("Client ID Verification status set to ${newStatus.displayName}")
        }
    }

    // Core Business Actions
    fun submitBid(jobId: Long, proposedAmount: Double, estimatedDays: Int, coverLetter: String) {
        viewModelScope.launch {
            val p = profile.value
            val contractorName = p?.businessName ?: "Apex Master Contractors LLC"
            val contractorTrade = p?.tradeSpecialty ?: TradeCategory.GENERAL_CONTRACTING
            val rank = p?.rankTier?.rank ?: 1

            setGlobalLoading(
                isLoading = true,
                title = "Submitting Bid Proposal...",
                subtitle = "Encrypting proposal ($$proposedAmount) & attaching Rank #$rank verified badge to escrow backend...",
                type = LoadingOverlayType.SUBMIT_PROPOSAL
            )
            delay(600)

            repository.submitBid(
                jobId = jobId,
                contractorId = p?.id ?: "contractor_001",
                contractorName = contractorName,
                contractorTrade = contractorTrade,
                proposedAmount = proposedAmount,
                estimatedDays = estimatedDays,
                coverLetter = coverLetter
            )
            dismissGlobalLoading()
            closeBidDialog()
            showSnackbar("Bid proposal of $$proposedAmount placed with Rank #$rank credentials!")
        }
    }

    fun acceptBid(jobId: Long, bid: BidProposal) {
        viewModelScope.launch {
            setGlobalLoading(
                isLoading = true,
                title = "Locking Escrow & Awarding Tender...",
                subtitle = "Authorizing escrow deposit and locking milestone release conditions...",
                type = LoadingOverlayType.ESCROW_SETTLEMENT
            )
            delay(600)
            repository.acceptBid(jobId, bid)
            dismissGlobalLoading()
            showSnackbar("Bid accepted! Project is now In Progress & Escrow funded.")
        }
    }

    fun submitMilestoneWork(milestoneId: Long, jobId: Long, notes: String) {
        viewModelScope.launch {
            val p = profile.value
            val contractorName = p?.businessName ?: "Marcus Vance (Apex)"
            setGlobalLoading(
                isLoading = true,
                title = "Submitting Milestone Deliverables...",
                subtitle = "Uploading proof of work & compliance audit logs to client vault...",
                type = LoadingOverlayType.GENERAL_SYNC
            )
            delay(500)
            repository.submitMilestoneWork(milestoneId, jobId, notes, contractorName)
            dismissGlobalLoading()
            showSnackbar("Milestone deliverable submitted for client review!")
        }
    }

    fun releaseMilestonePayment(milestoneId: Long, jobId: Long) {
        viewModelScope.launch {
            setGlobalLoading(
                isLoading = true,
                title = "Releasing Escrow Funds...",
                subtitle = "Settling milestone payout & generating 10% Vendo platform invoice...",
                type = LoadingOverlayType.ESCROW_SETTLEMENT
            )
            delay(650)
            val invoice = repository.releaseMilestonePayment(milestoneId, jobId)
            dismissGlobalLoading()
            if (invoice != null) {
                showSnackbar("Payment released! 10% Vendo fee deducted. Invoice #${invoice.invoiceNumber} generated.")
                _activeInvoicePreview.value = invoice
            }
        }
    }

    fun sendMessage(jobId: Long, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val isContractor = _currentRole.value == UserRole.CONTRACTOR
            val p = profile.value
            val c = clientProfile.value

            val senderId = if (isContractor) (p?.id ?: "contractor_001") else (c?.id ?: "client_001")
            val senderName = if (isContractor) (p?.businessName ?: "Apex Master Contractors") else (c?.fullName ?: "Vanguard Holdings")
            val role = if (isContractor) SenderRole.CONTRACTOR else SenderRole.CLIENT

            repository.sendMessage(jobId, senderId, senderName, role, text)
        }
    }

    fun publishJobWithMilestones(
        title: String,
        description: String,
        category: TradeCategory,
        tenderType: TenderType,
        tenderRefNo: String?,
        budgetMin: Double,
        budgetMax: Double,
        locationName: String,
        latitude: Double,
        longitude: Double,
        complianceReqs: String,
        deadlineDays: Int,
        milestones: List<Milestone>,
        minRequiredRank: Int = 10
    ) {
        viewModelScope.launch {
            val pairs = milestones.map { it.title to it.amount }
            val c = clientProfile.value
            val newJobId = repository.publishJobWithMilestones(
                title = title,
                description = description,
                category = category,
                budgetMin = budgetMin,
                budgetMax = budgetMax,
                locationName = locationName,
                latitude = latitude,
                longitude = longitude,
                clientId = c?.id ?: "client_001",
                clientName = c?.organizationName ?: "Vanguard Commercial & Civic",
                tenderType = tenderType,
                tenderReferenceNo = tenderRefNo,
                complianceRequirements = complianceReqs,
                milestoneList = pairs
            )
            closePostJobDialog()
            showSnackbar("New project '$title' published with ${milestones.size} escrow milestones!")
            _selectedJobId.value = newJobId
            _currentTab.value = AppTab.PROJECTS
        }
    }

    fun submitReview(jobId: Long, rating: Float, comment: String, tags: String = "Quality Work, On-Time, Professional") {
        viewModelScope.launch {
            val isContractor = _currentRole.value == UserRole.CONTRACTOR
            val job = allJobs.value.find { it.id == jobId }
            val jobTitle = job?.title ?: "Completed Project"

            repository.submitReview(
                jobId = jobId,
                jobTitle = jobTitle,
                reviewerName = if (isContractor) "Apex Master Contractors" else "Project Client",
                reviewerRole = if (isContractor) SenderRole.CONTRACTOR else SenderRole.CLIENT,
                targetContractorId = "contractor_001",
                rating = rating,
                comment = comment,
                tags = tags
            )
            closeReviewDialog()
            showSnackbar("Review and rating submitted successfully!")
        }
    }

    fun markAlertRead(alertId: Long) {
        viewModelScope.launch {
            repository.markAlertRead(alertId)
        }
    }

    fun markAllAlertsRead() {
        viewModelScope.launch {
            repository.markAllAlertsRead()
            showSnackbar("All GPS lead notifications marked as read.")
        }
    }
}

class VendoViewModelFactory(private val repository: VendoRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VendoViewModel::class.java)) {
            return VendoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

