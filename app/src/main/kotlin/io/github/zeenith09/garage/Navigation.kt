package io.github.zeenith09.garage

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import io.github.zeenith09.garage.domain.Make
import io.github.zeenith09.garage.ui.favorites.FavoritesScreen
import io.github.zeenith09.garage.ui.makes.MakesScreen
import io.github.zeenith09.garage.ui.models.ModelsScreen

@Composable
fun MainNavigation(onMakeSelected: (Int) -> Unit) {
  val backStack = rememberNavBackStack(GarageRoute.Makes)
  val showingFavorites = backStack.last() == GarageRoute.Favorites

  Scaffold(
    bottomBar = {
      NavigationBar {
        NavigationBarItem(
          selected = !showingFavorites,
          onClick = {
            while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
          },
          icon = {
            Icon(painterResource(android.R.drawable.ic_menu_agenda), contentDescription = null)
          },
          label = { Text(stringResource(R.string.makes)) },
        )
        NavigationBarItem(
          selected = showingFavorites,
          onClick = {
            if (!showingFavorites) {
              while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
              backStack.add(GarageRoute.Favorites)
            }
          },
          icon = {
            Icon(painterResource(android.R.drawable.btn_star_big_on), contentDescription = null)
          },
          label = { Text(stringResource(R.string.favorites)) },
        )
      }
    },
  ) { innerPadding ->
    NavDisplay(
      modifier = Modifier.padding(innerPadding),
      backStack = backStack,
      entryDecorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator(),
      ),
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
          FavoritesScreen()
        }
      },
    )
  }
}
