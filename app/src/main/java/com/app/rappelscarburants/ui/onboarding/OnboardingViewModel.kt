package com.app.rappelscarburants.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.rappelscarburants.domain.model.FuelType
import com.app.rappelscarburants.util.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val prefs: UserPreferences
) : ViewModel() {

    fun selectFuelAndFinish(fuelType: FuelType, onDone: () -> Unit) {
        viewModelScope.launch {
            prefs.setFavoriteFuel(fuelType.name)
            prefs.setOnboardingDone(true)
            onDone()
        }
    }
}
