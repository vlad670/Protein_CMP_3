package org.protein.project

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.protein.project.data.AppContainer
import org.protein.project.platform.observeBrowserUrlAccession
import org.protein.project.platform.readInitialAccessionFromUrl
import org.protein.project.platform.syncBrowserUrl
import org.protein.project.resources.Res
import org.protein.project.resources.back
import org.protein.project.resources.detail_pane_empty
import org.protein.project.resources.ic_arrow_back
import org.protein.project.ui.components.AppScaffold
import org.protein.project.ui.currentLanguage
import org.protein.project.ui.initAppSettings
import org.protein.project.ui.screens.detail.ProteinDetailScreen
import org.protein.project.ui.screens.detail.ProteinDetailViewModel
import org.protein.project.ui.screens.list.ProteinListScreen
import org.protein.project.ui.screens.list.ProteinListViewModel
import org.protein.project.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun App() {
    remember {
        initAppSettings(AppContainer.settingsStore)
    }

    val backStack = remember {
        val initialAccession = readInitialAccessionFromUrl()
        if (initialAccession != null) {
            mutableStateListOf<Route>(Route.ProteinList, Route.ProteinDetail(initialAccession))
        } else {
            mutableStateListOf<Route>(Route.ProteinList)
        }
    }

    val currentTop = backStack.lastOrNull()
    LaunchedEffect(backStack.size, currentTop) {
        val accession = (currentTop as? Route.ProteinDetail)?.accession
        syncBrowserUrl(accession)
    }

    DisposableEffect(Unit) {
        val dispose = observeBrowserUrlAccession { accession ->
            if (accession == null) {
                while (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            } else {
                val target = Route.ProteinDetail(accession)
                if (backStack.lastOrNull() != target) {
                    while (backStack.size > 1) {
                        backStack.removeLastOrNull()
                    }
                    backStack.add(target)
                }
            }
        }
        onDispose { dispose() }
    }

    key(currentLanguage) {
        AppTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                AppScaffold(
                    navigationIcon = {
                        if (backStack.size > 1) {
                            IconButton(onClick = { backStack.removeLastOrNull() }) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_arrow_back),
                                    contentDescription = stringResource(Res.string.back)
                                )
                            }
                        }
                    }
                ) {
                    val listDetailStrategy = rememberListDetailSceneStrategy<Route>()

                    NavDisplay(
                        backStack = backStack,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator()
                        ),
                        sceneStrategies = listOf(listDetailStrategy),
                        transitionSpec = {
                            slideInHorizontally(initialOffsetX = { it }) togetherWith
                                slideOutHorizontally(targetOffsetX = { -it })
                        },
                        popTransitionSpec = {
                            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                                slideOutHorizontally(targetOffsetX = { it })
                        },
                        predictivePopTransitionSpec = {
                            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                                slideOutHorizontally(targetOffsetX = { it })
                        },
                        entryProvider = entryProvider {
                            entry<Route.ProteinList>(
                                metadata = ListDetailSceneStrategy.listPane(
                                    detailPlaceholder = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.detail_pane_empty),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                )
                            ) {
                                val viewModel = viewModel { ProteinListViewModel() }
                                val state by viewModel.state.collectAsStateWithLifecycle()

                                ProteinListScreen(
                                    state = state,
                                    onIntent = viewModel::onIntent,
                                    onProteinClick = { accession ->
                                        while (backStack.size > 1) {
                                            backStack.removeLastOrNull()
                                        }
                                        backStack.add(Route.ProteinDetail(accession))
                                    }
                                )
                            }
                            entry<Route.ProteinDetail>(
                                metadata = ListDetailSceneStrategy.detailPane()
                            ) { key ->
                                val viewModel = viewModel(key = "detail-${key.accession}") {
                                    ProteinDetailViewModel(key.accession)
                                }
                                val state by viewModel.state.collectAsStateWithLifecycle()

                                ProteinDetailScreen(
                                    state = state,
                                    onProteinClick = { accession ->
                                        if (backStack.lastOrNull() != Route.ProteinDetail(accession)) {
                                            backStack.add(Route.ProteinDetail(accession))
                                        }
                                    },
                                    onToggleFavoriteClick = viewModel::toggleFavorite,
                                    onRetryClick = viewModel::retry
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
