package com.example.jargoldapplication.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jargoldapplication.data.model.OnboardingData
import com.example.jargoldapplication.data.repository.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OnBoardingViewModel : ViewModel() {

    private val _jsonString: MutableStateFlow<Result<OnboardingData>> = MutableStateFlow(
        Result.failure(
            Exception("Initialized")
        )
    )
    val jsonString: StateFlow<Result<OnboardingData>> = _jsonString

    private var repository: Repository = Repository()

    init {
        getOnboardingData()
    }

    fun getOnboardingData() {
        viewModelScope.launch {
            val json = withContext(Dispatchers.IO) { repository.getJson() }
            Log.d("TAG", "Json : $json")
            _jsonString.emit(json)
        }
    }
}