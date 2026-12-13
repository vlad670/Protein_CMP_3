package org.protein.project.ui.screens.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.protein.project.domain.Protein
import org.protein.project.platform.ExportResult
import org.protein.project.resources.Res
import org.protein.project.resources.action_export_favorites
import org.protein.project.resources.action_favorite_add
import org.protein.project.resources.action_favorite_remove
import org.protein.project.resources.empty_search_description
import org.protein.project.resources.error_loading
import org.protein.project.resources.export_dismiss
import org.protein.project.resources.export_failed
import org.protein.project.resources.export_handed
import org.protein.project.resources.export_saved_to
import org.protein.project.resources.favorites_empty
import org.protein.project.resources.filter_favorites_only
import org.protein.project.resources.found
import org.protein.project.resources.ic_export
import org.protein.project.resources.ic_star
import org.protein.project.resources.ic_star_filled
import org.protein.project.resources.list_from_cache
import org.protein.project.resources.not_found
import org.protein.project.resources.retry
import org.protein.project.ui.components.CardSurface
import org.protein.project.ui.components.SearchBar

@Composable
fun ProteinListScreen(
    state: ProteinListState,
    onIntent: (ProteinListIntent) -> Unit,
    onProteinClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        SearchBar(
            query = state.searchQuery,
            onQueryChange = { onIntent(ProteinListIntent.OnSearchQueryChange(it)) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = state.favoritesOnly,
                onClick = { onIntent(ProteinListIntent.OnToggleFavoritesOnly) },
                label = { Text(stringResource(Res.string.filter_favorites_only)) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(
                            if (state.favoritesOnly) Res.drawable.ic_star_filled else Res.drawable.ic_star
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            if (state.favorites.isNotEmpty()) {
                TextButton(onClick = { onIntent(ProteinListIntent.OnExportFavorites) }) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_export),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(Res.string.action_export_favorites))
                }
            }
        }

        when (state) {
            is ProteinListState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is ProteinListState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.error_loading),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        if (!state.message.isNullOrBlank()) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                        Button(onClick = { onIntent(ProteinListIntent.OnRetry) }) {
                            Text(text = stringResource(Res.string.retry))
                        }
                    }
                }
            }

            is ProteinListState.Loaded -> {
                if (state.fromCache) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.list_from_cache),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                state.exportResult?.let { result ->
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (result) {
                                    is ExportResult.SavedTo -> stringResource(Res.string.export_saved_to, result.path)
                                    ExportResult.Handed -> stringResource(Res.string.export_handed)
                                    is ExportResult.Failed -> stringResource(Res.string.export_failed, result.reason)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { onIntent(ProteinListIntent.OnDismissExportResult) }) {
                                Text(stringResource(Res.string.export_dismiss))
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(Res.string.found, state.totalFound),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall
                )

                if (state.items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.not_found),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(
                                    if (state.favoritesOnly && state.searchQuery.isBlank()) {
                                        Res.string.favorites_empty
                                    } else {
                                        Res.string.empty_search_description
                                    }
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.items, key = { it.primaryAccession }) { item ->
                            ProteinRow(
                                protein = item,
                                isFavorite = item.primaryAccession in state.favorites,
                                onFavoriteClick = {
                                    onIntent(ProteinListIntent.OnToggleFavorite(item.primaryAccession))
                                },
                                onClick = { onProteinClick(item.primaryAccession) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProteinRow(
    protein: Protein,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {
    CardSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = protein.primaryAccession,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = protein.proteinName, style = MaterialTheme.typography.titleLarge)
                Text(text = protein.organismName, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    painter = painterResource(
                        if (isFavorite) Res.drawable.ic_star_filled else Res.drawable.ic_star
                    ),
                    contentDescription = stringResource(
                        if (isFavorite) Res.string.action_favorite_remove else Res.string.action_favorite_add
                    ),
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
