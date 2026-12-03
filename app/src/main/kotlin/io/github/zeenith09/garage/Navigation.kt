package io.github.zeenith09.garage

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.zeenith09.garage.domain.Make
import io.github.zeenith09.garage.ui.about.AboutScreen
import io.github.zeenith09.garage.ui.common.GarageBottomNav
import io.github.zeenith09.garage.ui.common.GarageHeaderIcon
import io.github.zeenith09.garage.ui.common.GarageIcons
import io.github.zeenith09.garage.ui.common.GarageTab
import io.github.zeenith09.garage.ui.common.GarageTopBar
import io.github.zeenith09.garage.ui.common.rememberReduceMotion
import io.github.zeenith09.garage.ui.favorites.FavoritesScreen
import io.github.zeenith09.garage.ui.favorites.FavoritesViewModel
import io.github.zeenith09.garage.ui.favorites.FolderStore
import io.github.zeenith09.garage.ui.makes.MakesScreen
import io.github.zeenith09.garage.ui.models.ModelsScreen
import io.github.zeenith09.garage.ui.theme.GaragePalette
import io.github.zeenith09.garage.ui.theme.LocalGarageColors
import io.github.zeenith09.garage.ui.theme.swatches

private const val TRANSITION_MS = 550

@Composable
fun MainNavigation(
    palette: GaragePalette,
    darkTheme: Boolean,
    onPaletteChange: (GaragePalette) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onMakeSelected: (Int) -> Unit,
) {
    val colors = LocalGarageColors.current
    val backStack = rememberNavBackStack(GarageRoute.Makes)
    val folders = remember { FolderStore() }
    val favoritesViewModel: FavoritesViewModel = hiltViewModel()
    val favoriteState by favoritesViewModel.uiState.collectAsStateWithLifecycle()
    val reduceMotion = rememberReduceMotion()
    val current = backStack.last()
    val showBackButton = backStack.size > 1
    val showBottomNav = current != GarageRoute.About
    var showPalette by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    fun selectTab(tab: GarageTab) {
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        if (tab == GarageTab.FAVORITES && current != GarageRoute.Favorites) {
            backStack.add(GarageRoute.Favorites)
        }
    }

    Column(Modifier.fillMaxSize().background(colors.surface)) {
        GarageTopBar(
            leading = {
                if (showBackButton) {
                    GarageHeaderIcon(GarageIcons.ArrowBack, stringResource(R.string.back)) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                } else {
                    Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(GarageIcons.Garage, contentDescription = null, tint = colors.headerInk)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.headerInk,
                        )
                    }
                }
            },
            actions = {
                Box {
                    GarageHeaderIcon(GarageIcons.Palette, stringResource(R.string.change_palette)) { showPalette = true }
                    DropdownMenu(expanded = showPalette, onDismissRequest = { showPalette = false }) {
                        Text(
                            text = stringResource(R.string.choose_finish),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.muted,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        GaragePalette.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(stringResource(paletteLabel(option))) },
                                leadingIcon = { PaletteSwatches(option) },
                                trailingIcon = {
                                    if (option == palette) Icon(GarageIcons.Check, contentDescription = null)
                                },
                                onClick = {
                                    onPaletteChange(option)
                                    showPalette = false
                                },
                            )
                        }
                    }
                }
                Box {
                    GarageHeaderIcon(GarageIcons.Settings, stringResource(R.string.settings)) { showSettings = true }
                    DropdownMenu(expanded = showSettings, onDismissRequest = { showSettings = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.dark_mode)) },
                            trailingIcon = { Switch(checked = darkTheme, onCheckedChange = null) },
                            onClick = { onDarkThemeChange(!darkTheme) },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.about_garage)) },
                            onClick = {
                                showSettings = false
                                if (current != GarageRoute.About) backStack.add(GarageRoute.About)
                            },
                        )
                    }
                }
            },
        )

        NavDisplay(
            modifier = Modifier.fillMaxSize().weight(1f),
            backStack = backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (fadeIn(tween(TRANSITION_MS)) + slideInHorizontally(tween(TRANSITION_MS)) { it / 12 }) togetherWith
                        (fadeOut(tween(TRANSITION_MS)) + slideOutHorizontally(tween(TRANSITION_MS)) { -it / 12 })
                }
            },
            popTransitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (fadeIn(tween(TRANSITION_MS)) + slideInHorizontally(tween(TRANSITION_MS)) { -it / 12 }) togetherWith
                        (fadeOut(tween(TRANSITION_MS)) + slideOutHorizontally(tween(TRANSITION_MS)) { it / 12 })
                }
            },
            // Without this, the system back gesture uses the library's zoom animation instead.
            predictivePopTransitionSpec = { _ ->
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (fadeIn(tween(TRANSITION_MS)) + slideInHorizontally(tween(TRANSITION_MS)) { -it / 12 }) togetherWith
                        (fadeOut(tween(TRANSITION_MS)) + slideOutHorizontally(tween(TRANSITION_MS)) { it / 12 })
                }
            },
            onBack = {
                if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
            },
            entryProvider = entryProvider {
                entry<GarageRoute.Makes> {
                    MakesScreen(onMakeClick = { make ->
                        if (backStack.last() == GarageRoute.Makes) {
                            backStack.add(GarageRoute.Models(make.name, make.id))
                            onMakeSelected(make.id)
                        }
                    })
                }
                entry<GarageRoute.Models> { route ->
                    ModelsScreen(make = Make(id = route.makeId, name = route.makeName))
                }
                entry<GarageRoute.Favorites> {
                    FavoritesScreen(
                        folders = folders,
                        onExplore = { selectTab(GarageTab.MAKES) },
                    )
                }
                entry<GarageRoute.About> {
                    AboutScreen()
                }
            },
        )

        if (showBottomNav) {
            GarageBottomNav(
                selected = if (current == GarageRoute.Favorites) GarageTab.FAVORITES else GarageTab.MAKES,
                favoriteCount = favoriteState.makes.size + favoriteState.models.size,
                onSelect = ::selectTab,
            )
        }
    }
}

@Composable
private fun PaletteSwatches(palette: GaragePalette) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        palette.swatches.forEach { color ->
            Box(
                Modifier
                    .size(14.dp)
                    .background(color, CircleShape),
            )
        }
    }
}

private fun paletteLabel(palette: GaragePalette): Int = when (palette) {
    GaragePalette.CERULEAN -> R.string.palette_cerulean
    GaragePalette.NAVY -> R.string.palette_navy
    GaragePalette.MONO -> R.string.palette_mono
}
