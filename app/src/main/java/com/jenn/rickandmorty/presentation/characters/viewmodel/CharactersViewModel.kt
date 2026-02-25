package com.jenn.rickandmorty.presentation.characters.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenn.rickandmorty.domain.model.Character
import com.jenn.rickandmorty.domain.usecase.GetCharactersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CharactersUiState {
    data object Loading : CharactersUiState
    data class Success(
        val characters: List<Character>,
        val currentPage: Int,
        val totalPages: Int,
        val hasNextPage: Boolean,
        val isLoadingMore: Boolean = false
    ) : CharactersUiState
    data class Error(val message: String) : CharactersUiState
}

data class FilterState(
    val query: String = "",
    val statusFilter: String? = null
)

@HiltViewModel
class CharactersViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CharactersUiState>(CharactersUiState.Loading)
    val uiState: StateFlow<CharactersUiState> = _uiState.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    private var currentPage = 1
    private var accumulatedCharacters = mutableListOf<Character>()
    private var searchJob: Job? = null

    init {
        loadCharacters()
    }

    fun loadCharacters(reset: Boolean = true) {
        if (reset) {
            currentPage = 1
            accumulatedCharacters.clear()
            _uiState.value = CharactersUiState.Loading
        }
        viewModelScope.launch {
            getCharactersUseCase(
                page = currentPage,
                name = _filterState.value.query.takeIf { it.isNotBlank() },
                status = _filterState.value.statusFilter
            ).fold(
                onSuccess = { page ->
                    accumulatedCharacters.addAll(page.characters)
                    _uiState.value = CharactersUiState.Success(
                        characters = accumulatedCharacters.toList(),
                        currentPage = currentPage,
                        totalPages = page.totalPages,
                        hasNextPage = page.hasNextPage
                    )
                },
                onFailure = { error ->
                    _uiState.value = CharactersUiState.Error(
                        message = error.message ?: "Unknown error occurred"
                    )
                }
            )
        }
    }

    fun loadNextPage() {
        val state = _uiState.value as? CharactersUiState.Success ?: return
        if (!state.hasNextPage || state.isLoadingMore) return

        _uiState.update {
            (it as CharactersUiState.Success).copy(isLoadingMore = true)
        }
        currentPage++
        viewModelScope.launch {
            getCharactersUseCase(
                page = currentPage,
                name = _filterState.value.query.takeIf { it.isNotBlank() },
                status = _filterState.value.statusFilter
            ).fold(
                onSuccess = { page ->
                    accumulatedCharacters.addAll(page.characters)
                    _uiState.value = CharactersUiState.Success(
                        characters = accumulatedCharacters.toList(),
                        currentPage = currentPage,
                        totalPages = page.totalPages,
                        hasNextPage = page.hasNextPage,
                        isLoadingMore = false
                    )
                },
                onFailure = {
                    currentPage--
                    _uiState.update {
                        (it as? CharactersUiState.Success)?.copy(isLoadingMore = false) ?: it
                    }
                }
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _filterState.update { it.copy(query = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadCharacters(reset = true)
        }
    }

    fun onStatusFilterChanged(status: String?) {
        _filterState.update { it.copy(statusFilter = status) }
        loadCharacters(reset = true)
    }

    fun retry() = loadCharacters(reset = true)
}
