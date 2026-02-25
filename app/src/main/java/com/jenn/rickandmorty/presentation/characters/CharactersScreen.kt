package com.jenn.rickandmorty.presentation.characters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jenn.rickandmorty.presentation.characters.components.CharacterCard
import com.jenn.rickandmorty.presentation.characters.components.SearchBar
import com.jenn.rickandmorty.presentation.characters.components.StatusFilterRow
import com.jenn.rickandmorty.presentation.characters.viewmodel.CharactersUiState
import com.jenn.rickandmorty.presentation.characters.viewmodel.CharactersViewModel
import com.jenn.rickandmorty.presentation.components.ErrorView
import com.jenn.rickandmorty.presentation.components.PortalLoadingIndicator
import com.jenn.rickandmorty.presentation.theme.PortalCyan
import com.jenn.rickandmorty.presentation.theme.RickGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersScreen(
    onCharacterClick: (Int) -> Unit,
    viewModel: CharactersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val filterState by viewModel.filterState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = RickGreen)) { append("Rick") }
                            append(" & ")
                            withStyle(SpanStyle(color = PortalCyan)) { append("Morty") }
                        },
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            SearchBar(
                query = filterState.query,
                onQueryChange = viewModel::onSearchQueryChanged
            )
            Spacer(Modifier.height(10.dp))
            StatusFilterRow(
                selectedStatus = filterState.statusFilter,
                onStatusSelected = viewModel::onStatusFilterChanged
            )
            Spacer(Modifier.height(12.dp))

            when (val state = uiState) {
                is CharactersUiState.Loading -> PortalLoadingIndicator()

                is CharactersUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = viewModel::retry
                )

                is CharactersUiState.Success -> {
                    val listState = rememberLazyListState()
                    val shouldLoadMore by remember {
                        derivedStateOf {
                            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            val totalItems = listState.layoutInfo.totalItemsCount
                            lastVisible >= totalItems - 4 && state.hasNextPage && !state.isLoadingMore
                        }
                    }

                    LaunchedEffect(shouldLoadMore) {
                        if (shouldLoadMore) viewModel.loadNextPage()
                    }

                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(
                            items = state.characters,
                            key = { _, character -> character.id }
                        ) { _, character ->
                            CharacterCard(
                                character = character,
                                onClick = { onCharacterClick(character.id) }
                            )
                        }

                        if (state.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = PortalCyan)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
