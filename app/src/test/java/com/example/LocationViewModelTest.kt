package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.ui.viewmodel.GpsSignalQuality
import com.example.ui.viewmodel.LocationViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocationViewModelTest {

    private lateinit var viewModel: LocationViewModel
    private lateinit var application: Application

    @Before
    fun setUp() {
        application = ApplicationProvider.getApplicationContext()
        viewModel = LocationViewModel(application)
    }

    @Test
    fun `initial state has defined signal quality`() {
        val state = viewModel.uiState.value
        assertNotNull(state)
        assertTrue(
            state.signalQuality == GpsSignalQuality.PERMISSION_REQUIRED ||
                    state.signalQuality == GpsSignalQuality.LOCKED_HIGH_PRECISION ||
                    state.signalQuality == GpsSignalQuality.LOCKED_COARSE
        )
    }

    @Test
    fun `preset location updates state correctly`() {
        viewModel.setPresetLocation("Test City", "Downtown Center", 37.7749, -122.4194)
        val state = viewModel.uiState.value

        assertFalse(state.usingLiveGps)
        assertEquals("Test City", state.activeLocationName)
        assertNotNull(state.coordinates)
        assertEquals(37.7749, state.coordinates!!.latitude, 0.0001)
        assertEquals(-122.4194, state.coordinates!!.longitude, 0.0001)
        assertEquals(GpsSignalQuality.PRESET_SIMULATION, state.signalQuality)
    }

    @Test
    fun `calculateDistanceTo computes accurate distance`() {
        // Set origin at San Francisco (37.7749, -122.4194)
        viewModel.setPresetLocation("San Francisco", "Downtown", 37.7749, -122.4194)

        // Target at Oakland (~13.5 km away across the bay: 37.8044, -122.2712)
        val distanceKm = viewModel.calculateDistanceTo(37.8044, -122.2712)
        assertTrue("Distance should be around 13-14 km", distanceKm in 12.0..16.0)
    }
}
