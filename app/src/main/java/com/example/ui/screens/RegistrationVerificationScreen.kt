package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClientProfile
import com.example.data.model.ContractorProfile
import com.example.data.model.RankingEngine
import com.example.data.model.VerificationStatus
import com.example.ui.components.GoogleLogoBanner
import com.example.ui.components.LegalDocumentCard
import com.example.ui.components.VendorRankBadge
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleBlueBg
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleGreenBg
import com.example.ui.theme.GoogleGreenDark
import com.example.ui.theme.GoogleGrey100
import com.example.ui.theme.GoogleGrey200
import com.example.ui.theme.GoogleGrey50
import com.example.ui.theme.GoogleGrey600
import com.example.ui.theme.GoogleGrey800
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.GoogleYellowBg
import com.example.ui.viewmodel.VendoViewModel

@Composable
fun RegistrationVerificationScreen(
    viewModel: VendoViewModel,
    modifier: Modifier = Modifier
) {
    val contractorProfile by viewModel.profile.collectAsState()
    val clientProfile by viewModel.clientProfile.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Vendor / Contractor, 1: Client / Employer

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GoogleGrey50)
    ) {
        // Google Style Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                GoogleLogoBanner(title = "Vendo Identity & Legal Compliance Suite", subtitle = "Official Registration & Rank 1-10 Verification")

                Spacer(modifier = Modifier.height(10.dp))

                // Dual Role Registration Tabs (Vendor vs Client)
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = GoogleBlue,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = GoogleBlue,
                            height = 3.dp
                        )
                    },
                    divider = { HorizontalDivider(color = GoogleGrey200) }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Badge,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selectedTab == 0) GoogleBlue else GoogleGrey600
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Vendor / Contractor",
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedTab == 0) GoogleBlue else GoogleGrey600
                                )
                            }
                        }
                    )

                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Business,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selectedTab == 1) GoogleBlue else GoogleGrey600
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Client / Employer",
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedTab == 1) GoogleBlue else GoogleGrey600
                                )
                            }
                        }
                    )
                }
            }
        }

        // Scrollable Form Body
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            if (selectedTab == 0) {
                contractorProfile?.let { profile ->
                    VendorRegistrationForm(
                        profile = profile,
                        viewModel = viewModel
                    )
                }
            } else {
                clientProfile?.let { client ->
                    ClientRegistrationForm(
                        client = client,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun VendorRegistrationForm(
    profile: ContractorProfile,
    viewModel: VendoViewModel
) {
    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var businessName by remember(profile.businessName) { mutableStateOf(profile.businessName) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var email by remember(profile.email) { mutableStateOf(profile.email) }
    var address by remember(profile.address) { mutableStateOf(profile.address) }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio) }

    var cnicNumber by remember(profile.cnicNumber) { mutableStateOf(profile.cnicNumber) }
    var policeCertificateNo by remember(profile.policeCertificateNo) { mutableStateOf(profile.policeCertificateNo) }
    var policeStation by remember(profile.policeStation) { mutableStateOf(profile.policeStation) }
    var educationDegree by remember(profile.educationDegree) { mutableStateOf(profile.educationDegree) }
    var educationInstitute by remember(profile.educationInstitute) { mutableStateOf(profile.educationInstitute) }
    var companyRegistrationNo by remember(profile.companyRegistrationNo) { mutableStateOf(profile.companyRegistrationNo) }
    var chamberOfCommerce by remember(profile.chamberOfCommerce) { mutableStateOf(profile.chamberOfCommerce) }

    val liveRankInfo = remember(
        profile.cnicVerified, profile.policeCertVerified, profile.educationVerified,
        profile.companyTaxVerified, profile.isInsured, profile.isBonded
    ) {
        val updatedForCalculation = profile.copy(
            fullName = fullName,
            businessName = businessName,
            policeCertificateNo = policeCertificateNo,
            policeStation = policeStation,
            educationDegree = educationDegree,
            educationInstitute = educationInstitute,
            companyRegistrationNo = companyRegistrationNo,
            chamberOfCommerce = chamberOfCommerce
        )
        val (calcRank, calcScore) = RankingEngine.calculateRankScore(updatedForCalculation)
        Pair(calcRank, calcScore)
    }

    val liveRank = liveRankInfo.first
    val liveScore = liveRankInfo.second
    val liveTier = RankingEngine.getTier(liveRank)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Live Rank & Trust Score Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.5.dp, if (liveRank == 1) Color(0xFFF59E0B) else GoogleBlue),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Live Vendor Profile Rank Calculation",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoogleGrey600
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            VendorRankBadge(rank = liveRank, trustScore = liveScore)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Score: $liveScore/100",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = GoogleBlue
                            )
                        }
                    }

                    // Progress Ring simulation
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (liveScore >= 80) GoogleGreenBg else GoogleYellowBg,
                        border = BorderStroke(1.dp, if (liveScore >= 80) GoogleGreen else GoogleYellow)
                    ) {
                        Text(
                            text = "Tier: ${liveTier.title.split(" ").first()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (liveScore >= 80) GoogleGreenDark else Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = GoogleGrey100)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = liveTier.description,
                    fontSize = 11.sp,
                    color = GoogleGrey600
                )
            }
        }

        // Section 1: Basic Identity & Bio (A to Z Registration)
        RegistrationSectionCard(
            title = "1. Basic Identity & Contact Information",
            icon = Icons.Filled.Person,
            color = GoogleBlue
        ) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Legal Name (as on Identity Card)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = businessName,
                onValueChange = { businessName = it },
                label = { Text("Registered Business / Contractor Company Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = outlinedColors()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = outlinedColors()
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Physical Business / Residential Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Professional Profile Bio & Experience Summary") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                colors = outlinedColors()
            )
        }

        // Section 2: National Identity Card (CNIC)
        RegistrationSectionCard(
            title = "2. National Identity Card (CNIC)",
            icon = Icons.Filled.Security,
            color = GoogleGreen
        ) {
            OutlinedTextField(
                value = cnicNumber,
                onValueChange = { cnicNumber = it },
                label = { Text("CNIC / Citizen National Identity No.") },
                placeholder = { Text("e.g. 35201-1234567-1") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LegalDocumentCard(
                docTitle = "CNIC Front & Back Scans",
                docNumber = cnicNumber,
                issuer = "National Database & Registration Authority (NADRA)",
                isAttached = profile.cnicFrontAttached && profile.cnicBackAttached,
                isVerified = profile.cnicVerified,
                icon = Icons.Filled.Badge,
                onVerifyClick = { viewModel.toggleContractorDocVerification("CNIC") }
            )
        }

        // Section 3: Police Character & Clearance Certificate
        RegistrationSectionCard(
            title = "3. Police Character & Background Clearance",
            icon = Icons.Filled.Policy,
            color = GoogleBlue
        ) {
            OutlinedTextField(
                value = policeCertificateNo,
                onValueChange = { policeCertificateNo = it },
                label = { Text("Police Clearance Certificate Number") },
                placeholder = { Text("e.g. POL-2026-KH-88219") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = policeStation,
                onValueChange = { policeStation = it },
                label = { Text("Issuing Police Station / District Branch") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LegalDocumentCard(
                docTitle = "Police Character Certificate (Clean Record)",
                docNumber = policeCertificateNo,
                issuer = policeStation,
                isAttached = profile.policeCertAttached,
                isVerified = profile.policeCertVerified,
                icon = Icons.Filled.Policy,
                onVerifyClick = { viewModel.toggleContractorDocVerification("POLICE") }
            )
        }

        // Section 4: Education & Trade Certifications
        RegistrationSectionCard(
            title = "4. Educational Qualifications & Technical Trade",
            icon = Icons.Filled.School,
            color = GoogleYellow
        ) {
            OutlinedTextField(
                value = educationDegree,
                onValueChange = { educationDegree = it },
                label = { Text("Degree / Technical Trade Diploma Title") },
                placeholder = { Text("e.g. B.Sc Civil Engineering / CSLB Board") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = educationInstitute,
                onValueChange = { educationInstitute = it },
                label = { Text("University / Technical Training Institute") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LegalDocumentCard(
                docTitle = "Education & Trade Diploma Certificate",
                docNumber = educationDegree,
                issuer = educationInstitute,
                isAttached = profile.educationCertAttached,
                isVerified = profile.educationVerified,
                icon = Icons.Filled.School,
                onVerifyClick = { viewModel.toggleContractorDocVerification("EDUCATION") }
            )
        }

        // Section 5: Company Registration & Tax Compliance
        RegistrationSectionCard(
            title = "5. Company & Tax Compliance (NTN / SECP)",
            icon = Icons.Filled.AccountBalance,
            color = GoogleBlue
        ) {
            OutlinedTextField(
                value = companyRegistrationNo,
                onValueChange = { companyRegistrationNo = it },
                label = { Text("National Tax Number (NTN) & Corporate Registration") },
                placeholder = { Text("e.g. NTN-7849201-4 / SECP-LLC-2016") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = chamberOfCommerce,
                onValueChange = { chamberOfCommerce = it },
                label = { Text("Chamber of Commerce / Registry Reference") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LegalDocumentCard(
                docTitle = "Company Registration & Active Tax Filer Certificate",
                docNumber = companyRegistrationNo,
                issuer = chamberOfCommerce,
                isAttached = profile.companyTaxDocAttached,
                isVerified = profile.companyTaxVerified,
                icon = Icons.Filled.Business,
                onVerifyClick = { viewModel.toggleContractorDocVerification("COMPANY_TAX") }
            )
        }

        // Section 6: Insurance & Surety Bond
        RegistrationSectionCard(
            title = "6. Insurance & Commercial Surety Bond",
            icon = Icons.Filled.Shield,
            color = GoogleGreen
        ) {
            LegalDocumentCard(
                docTitle = "Commercial General Liability ($2M Policy)",
                docNumber = profile.insurancePolicyNo,
                issuer = "Pacific Crest Underwriters",
                isAttached = profile.insuranceAttached,
                isVerified = profile.isInsured,
                icon = Icons.Filled.Shield,
                onVerifyClick = { viewModel.toggleContractorDocVerification("INSURANCE") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            LegalDocumentCard(
                docTitle = "State Surety License Bond ($50,000 Guarantee)",
                docNumber = profile.bondCertificateNo,
                issuer = "Golden Gate Surety Group",
                isAttached = profile.bondAttached,
                isVerified = profile.isBonded,
                icon = Icons.Filled.Verified,
                onVerifyClick = { viewModel.toggleContractorDocVerification("BOND") }
            )
        }

        // Save & Submit Button
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GoogleBlue,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val updated = profile.copy(
                        fullName = fullName,
                        businessName = businessName,
                        phone = phone,
                        email = email,
                        address = address,
                        bio = bio,
                        cnicNumber = cnicNumber,
                        policeCertificateNo = policeCertificateNo,
                        policeStation = policeStation,
                        educationDegree = educationDegree,
                        educationInstitute = educationInstitute,
                        companyRegistrationNo = companyRegistrationNo,
                        chamberOfCommerce = chamberOfCommerce
                    )
                    viewModel.updateContractorProfile(updated)
                }
                .testTag("submit_vendor_registration")
        ) {
            Row(
                modifier = Modifier.padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save & Submit Vendor Registration (Rank #$liveRank)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun ClientRegistrationForm(
    client: ClientProfile,
    viewModel: VendoViewModel
) {
    var fullName by remember(client.fullName) { mutableStateOf(client.fullName) }
    var organizationName by remember(client.organizationName) { mutableStateOf(client.organizationName) }
    var clientType by remember(client.clientType) { mutableStateOf(client.clientType) }
    var phone by remember(client.phone) { mutableStateOf(client.phone) }
    var email by remember(client.email) { mutableStateOf(client.email) }
    var address by remember(client.address) { mutableStateOf(client.address) }
    var cnicOrTaxId by remember(client.cnicOrTaxId) { mutableStateOf(client.cnicOrTaxId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Client Trust Status Banner
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.5.dp, GoogleBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(GoogleBlueBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Business,
                            contentDescription = null,
                            tint = GoogleBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Verified Employer / Client Account",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoogleGrey800
                        )
                        Text(
                            text = "Authenticated for posting jobs, tenders & funding escrow",
                            fontSize = 11.sp,
                            color = GoogleGrey600
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (client.cnicVerificationStatus == VerificationStatus.VERIFIED) GoogleGreenBg else GoogleYellowBg,
                    border = BorderStroke(1.dp, if (client.cnicVerificationStatus == VerificationStatus.VERIFIED) GoogleGreen else GoogleYellow)
                ) {
                    Text(
                        text = client.cnicVerificationStatus.displayName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (client.cnicVerificationStatus == VerificationStatus.VERIFIED) GoogleGreenDark else Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Section 1: Employer / Client Identity
        RegistrationSectionCard(
            title = "1. Employer / Organization Profile",
            icon = Icons.Filled.Business,
            color = GoogleBlue
        ) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Authorized Officer / Representative Full Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = organizationName,
                onValueChange = { organizationName = it },
                label = { Text("Company / Municipality / Private Organization Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = clientType,
                onValueChange = { clientType = it },
                label = { Text("Client Category (e.g. Enterprise, Government Agency, Homeowner)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
        }

        // Section 2: Contact & Location
        RegistrationSectionCard(
            title = "2. Contact & Billing Address",
            icon = Icons.Filled.LocationOn,
            color = GoogleGreen
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Official Phone") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = outlinedColors()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Corporate Email") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = outlinedColors()
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Office / Billing Street Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
        }

        // Section 3: Legal Identity / Tax ID Verification
        RegistrationSectionCard(
            title = "3. Legal Identity & Tax Documentation (CNIC / NTN)",
            icon = Icons.Filled.Security,
            color = GoogleBlue
        ) {
            OutlinedTextField(
                value = cnicOrTaxId,
                onValueChange = { cnicOrTaxId = it },
                label = { Text("Client CNIC or Corporate Tax ID (NTN / EIN)") },
                placeholder = { Text("e.g. 35201-9876543-2 or NTN-1928374") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = outlinedColors()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LegalDocumentCard(
                docTitle = "Client Identity / Corporate Certificate",
                docNumber = cnicOrTaxId,
                issuer = "Government Civil Registry & Revenue Service",
                isAttached = client.isCnicAttached,
                isVerified = client.cnicVerificationStatus == VerificationStatus.VERIFIED,
                icon = Icons.Filled.Badge,
                onVerifyClick = { viewModel.toggleClientCnicVerification() }
            )
        }

        // Submit Client Profile
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GoogleBlue,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val updated = client.copy(
                        fullName = fullName,
                        organizationName = organizationName,
                        clientType = clientType,
                        phone = phone,
                        email = email,
                        address = address,
                        cnicOrTaxId = cnicOrTaxId
                    )
                    viewModel.updateClientProfile(updated)
                }
                .testTag("submit_client_registration")
        ) {
            Row(
                modifier = Modifier.padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save & Update Client Profile",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun RegistrationSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GoogleGrey200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoogleGrey800
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun outlinedColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoogleBlue,
    unfocusedBorderColor = GoogleGrey200,
    focusedContainerColor = GoogleGrey50,
    unfocusedContainerColor = GoogleGrey50,
    focusedLabelColor = GoogleBlue,
    unfocusedLabelColor = GoogleGrey600
)
