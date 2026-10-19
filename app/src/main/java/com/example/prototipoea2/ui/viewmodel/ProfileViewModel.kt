package com.example.prototipoea2.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.prototipoea2.model.ProfileModel

class ProfileViewModel : ViewModel() {
    var uiState by mutableStateOf(ProfileModel())
        private set
}
