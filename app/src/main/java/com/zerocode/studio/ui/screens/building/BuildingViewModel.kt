package com.zerocode.studio.ui.screens.building

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zerocode.studio.data.model.BuildProgress
import com.zerocode.studio.data.model.BuildStatus
import com.zerocode.studio.data.repository.BuildRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BuildingViewModel @Inject constructor(
    private val buildRepository: BuildRepository
) : ViewModel() {

    private val _buildProgress = MutableStateFlow(BuildProgress())
    val buildProgress: StateFlow<BuildProgress> = _buildProgress.asStateFlow()

    fun startBuild(projectId: Long) {
        viewModelScope.launch {
            buildRepository.buildProject(projectId).collect { progress ->
                _buildProgress.value = progress
            }
        }
    }
}
