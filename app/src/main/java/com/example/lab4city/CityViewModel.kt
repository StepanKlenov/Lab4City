package com.example.lab4city

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CityUiState(
    val selectedCategoryId: Int = 1,
    val selectedRecommendationId: Int = 1
)

class CityViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CityUiState())
    val uiState: StateFlow<CityUiState> = _uiState.asStateFlow()

    fun selectCategory(categoryId: Int) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId)
    }

    fun selectRecommendation(recId: Int) {
        _uiState.value = _uiState.value.copy(selectedRecommendationId = recId)
    }
}