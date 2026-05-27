package com.zerocode.studio.ui.screens.preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zerocode.studio.data.local.ProjectEntity
import com.zerocode.studio.data.repository.AiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class CodeTab { APP_TSX, PACKAGE_JSON, APP_JSON }

data class PreviewUiState(
    val project: ProjectEntity? = null,
    val selectedTab: CodeTab = CodeTab.APP_TSX,
    val isLoading: Boolean = true
)

@HiltViewModel
class PreviewViewModel @Inject constructor(
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PreviewUiState())
    val uiState: StateFlow<PreviewUiState> = _uiState.asStateFlow()

    fun loadProject(projectId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val project = aiRepository.getProject(projectId)
            _uiState.value = _uiState.value.copy(
                project = project,
                isLoading = false
            )
        }
    }

    fun selectTab(tab: CodeTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }
}
