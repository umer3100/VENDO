package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.VendoDatabase
import com.example.data.repository.VendoRepository
import com.example.ui.components.LoadingOverlayType
import com.example.ui.viewmodel.LocationViewModel
import com.example.ui.viewmodel.VendoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GlobalLoadingOverlayTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var application: Application
    private lateinit var database: VendoDatabase
    private lateinit var repository: VendoRepository
    private lateinit var vendoViewModel: VendoViewModel
    private lateinit var locationViewModel: LocationViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        application = ApplicationProvider.getApplicationContext()
        database = VendoDatabase.getDatabase(application)
        repository = VendoRepository(database.vendoDao())
        vendoViewModel = VendoViewModel(repository)
        locationViewModel = LocationViewModel(application)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test initial global loading state is inactive`() {
        assertFalse(vendoViewModel.isGlobalLoading.value)
        assertFalse(locationViewModel.uiState.value.isLoading)
    }

    @Test
    fun `test manual global loading activation and dismissal`() {
        vendoViewModel.setGlobalLoading(
            isLoading = true,
            title = "Fetching Project Bid Lists...",
            subtitle = "Connecting to backend...",
            type = LoadingOverlayType.PROJECT_BIDS
        )

        assertTrue(vendoViewModel.isGlobalLoading.value)
        assertEquals("Fetching Project Bid Lists...", vendoViewModel.globalLoadingTitle.value)
        assertEquals("Connecting to backend...", vendoViewModel.globalLoadingSubtitle.value)
        assertEquals(LoadingOverlayType.PROJECT_BIDS, vendoViewModel.globalLoadingType.value)

        vendoViewModel.dismissGlobalLoading()
        assertFalse(vendoViewModel.isGlobalLoading.value)
    }

    @Test
    fun `test fetchProjectBids activates loading and completes`() = runTest(testDispatcher) {
        vendoViewModel.fetchProjectBids(jobId = 1L, jobTitle = "Municipal Hospital Expansion")
        advanceUntilIdle()
        assertFalse(vendoViewModel.isGlobalLoading.value)
        assertNotNull(vendoViewModel.snackbarMessage.value)
        assertTrue(vendoViewModel.snackbarMessage.value!!.contains("bid proposal"))
    }

    @Test
    fun `test refreshBackendData completes with feedback`() = runTest(testDispatcher) {
        vendoViewModel.refreshBackendData()
        advanceUntilIdle()
        assertFalse(vendoViewModel.isGlobalLoading.value)
        assertNotNull(vendoViewModel.snackbarMessage.value)
        assertTrue(vendoViewModel.snackbarMessage.value!!.contains("Cloud synchronization complete"))
    }
}
