package io.github.zeenith09.garage.ui.favorites

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.zeenith09.garage.BuildConfig
import io.github.zeenith09.garage.R
import io.github.zeenith09.garage.ui.common.GarageIcons
import io.github.zeenith09.garage.ui.common.GarageIndexStamp
import io.github.zeenith09.garage.ui.common.GarageMessage
import io.github.zeenith09.garage.ui.common.GarageScreenTitle
import io.github.zeenith09.garage.ui.common.lazyScrollbar
import io.github.zeenith09.garage.ui.common.shimmer
import io.github.zeenith09.garage.ui.common.staggeredEnter
import io.github.zeenith09.garage.ui.theme.LocalGarageColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Which folder the list shows. "Unfiled" means favorites with no folder.
sealed interface FolderFilter {
  data object All : FolderFilter
  data object Unfiled : FolderFilter
  data class Named(val name: String) : FolderFilter
}

private data class FavoriteEntry(val key: String, val name: String, val label: String, val onRemove: () -> Unit)

// Debug-only test crash button. Red so it reads as destructive, not as a normal action.
private val DebugCrashRed = Color(0xFFD32F2F)

@Composable
fun FavoritesScreen(
  folders: FolderStore,
  onExplore: () -> Unit,
  viewModel: FavoritesViewModel = hiltViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val manufacturerLabel = stringResource(R.string.favorite_kind_manufacturer)
  val entries = buildList {
    state.makes.forEach { make ->
      add(FavoriteEntry("make-${make.id}", make.name, manufacturerLabel) {
        folders.assign("make-${make.id}", null)
        viewModel.removeMake(make.id)
      })
    }
    state.models.forEach { model ->
      // Models saved without a year (legacy rows) have no year to show, so they get no year label.
      val key = "model-${model.id}-${model.year ?: 0}"
      val label = model.year?.let { stringResource(R.string.favorite_kind_model_year, it) }
        ?: stringResource(R.string.favorite_kind_model)
      add(FavoriteEntry(key, model.name, label) {
        folders.assign(key, null)
        viewModel.removeModel(model.id, model.year)
      })
    }
  }
  FavoritesContent(
    isLoading = state.isLoading,
    removalFailed = state.removalFailed,
    entries = entries,
    folders = folders,
    onExplore = onExplore,
    onRemoveDebugCrash = { error("Garage debug test crash") },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FavoritesContent(
  isLoading: Boolean,
  removalFailed: Boolean,
  entries: List<FavoriteEntry>,
  folders: FolderStore,
  onExplore: () -> Unit,
  onRemoveDebugCrash: () -> Unit,
) {
  val colors = LocalGarageColors.current
  var filter by remember { mutableStateOf<FolderFilter>(FolderFilter.All) }
  var showCreate by remember { mutableStateOf(false) }
  var moveKey by remember { mutableStateOf<String?>(null) }
  var showCrashConfirm by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }
  var sortDescending by remember { mutableStateOf(false) }

  val visible = entries.filter { entry ->
    when (val f = filter) {
      FolderFilter.All -> true
      FolderFilter.Unfiled -> folders.folderOf(entry.key) == null
      is FolderFilter.Named -> folders.folderOf(entry.key) == f.name
    }
  }.let { if (sortDescending) it.sortedByDescending { entry -> entry.name } else it.sortedBy { entry -> entry.name } }
  val folderLabel = when (val f = filter) {
    FolderFilter.All -> stringResource(R.string.all_saved)
    FolderFilter.Unfiled -> stringResource(R.string.unfiled)
    is FolderFilter.Named -> f.name
  }

  Column(Modifier.fillMaxSize().background(colors.surface)) {
    GarageScreenTitle(
      kicker = stringResource(R.string.kicker_favorites, folderLabel),
      title = stringResource(R.string.title_favorites),
    )
    GarageIndexStamp(stringResource(R.string.favorites_count, visible.size))
    Spacer(Modifier.height(12.dp))

    FolderRail(
      folders = folders.folders,
      selected = filter,
      onSelect = { filter = it },
    )

    // Kept outside the scrolling rail so it stays put and new folders don't need a long scroll.
    Row(
      Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      PillButton(
        label = stringResource(R.string.new_folder),
        icon = GarageIcons.Plus,
        containerColor = colors.surface2,
        contentColor = colors.ink,
        onClick = { showCreate = true },
      )
      PillButton(
        label = stringResource(R.string.delete_folder),
        containerColor = colors.surface2,
        contentColor = colors.ink,
        enabled = filter is FolderFilter.Named,
        onClick = { showDeleteConfirm = true },
      )
      if (BuildConfig.DEBUG && BuildConfig.FIREBASE_CONFIGURED) {
        PillButton(
          label = stringResource(R.string.test_crash),
          containerColor = DebugCrashRed,
          contentColor = Color.White,
          onClick = { showCrashConfirm = true },
        )
      }
    }
    if (showCrashConfirm) {
      AlertDialog(
        onDismissRequest = { showCrashConfirm = false },
        title = { Text(stringResource(R.string.crash_confirm_title)) },
        confirmButton = {
          Button(
            onClick = onRemoveDebugCrash,
            colors = ButtonDefaults.buttonColors(containerColor = DebugCrashRed, contentColor = Color.White),
          ) {
            Text(stringResource(R.string.crash_confirm_yes))
          }
        },
        dismissButton = {
          Button(
            onClick = { showCrashConfirm = false },
            colors = ButtonDefaults.buttonColors(containerColor = colors.surface2, contentColor = colors.ink),
          ) {
            Text(stringResource(R.string.crash_confirm_no))
          }
        },
        containerColor = colors.card,
        titleContentColor = colors.ink,
      )
    }
    if (showDeleteConfirm) {
      AlertDialog(
        onDismissRequest = { showDeleteConfirm = false },
        title = { Text(stringResource(R.string.delete_folder_confirm_title)) },
        confirmButton = {
          Button(
            onClick = {
              showDeleteConfirm = false
              val named = filter as? FolderFilter.Named ?: return@Button
              folders.deleteFolder(named.name)
              filter = FolderFilter.All
            },
            colors = ButtonDefaults.buttonColors(containerColor = DebugCrashRed, contentColor = Color.White),
          ) {
            Text(stringResource(R.string.delete_folder_confirm_yes))
          }
        },
        dismissButton = {
          Button(
            onClick = { showDeleteConfirm = false },
            colors = ButtonDefaults.buttonColors(containerColor = colors.surface2, contentColor = colors.ink),
          ) {
            Text(stringResource(R.string.delete_folder_confirm_no))
          }
        },
        containerColor = colors.card,
        titleContentColor = colors.ink,
      )
    }
    if (removalFailed) {
      GarageMessage(stringResource(R.string.favorite_remove_error))
    }

    when {
      isLoading -> Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) {
          Box(Modifier.fillMaxWidth().height(84.dp).clip(RoundedCornerShape(16.dp)).shimmer())
        }
      }
      entries.isEmpty() -> EmptyFavorites(onExplore)
      visible.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        GarageMessage(stringResource(R.string.empty_favorites_body))
      }
      else -> {
        Row(
          Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.swipe_hint),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            modifier = Modifier.weight(1f),
          )
          PillButton(
            label = stringResource(if (sortDescending) R.string.sort_za else R.string.sort_az),
            containerColor = colors.surface2,
            contentColor = colors.ink,
            onClick = { sortDescending = !sortDescending },
          )
        }
        // Keyed on the filter so each folder starts at the top instead of keeping the previous scroll position.
        key(filter) {
          val listState = rememberLazyListState()
          LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().lazyScrollbar(listState, colors.muted),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            itemsIndexed(visible, key = { _, entry -> entry.key }) { index, entry ->
              SwipeRow(
                name = entry.name,
                label = entry.label,
                index = index,
                onMove = { moveKey = entry.key },
                onDelete = entry.onRemove,
              )
            }
          }
        }
      }
    }
  }

  if (showCreate) {
    CreateFolderSheet(
      onDismiss = { showCreate = false },
      onCreate = { name ->
        if (folders.createFolder(name)) {
          filter = FolderFilter.Named(name.trim())
          showCreate = false
        }
      },
    )
  }

  moveKey?.let { key ->
    val name = entries.firstOrNull { it.key == key }?.name.orEmpty()
    MoveFolderSheet(
      name = name,
      folders = folders.folders,
      onDismiss = { moveKey = null },
      onMove = { folder ->
        folders.assign(key, folder)
        moveKey = null
      },
    )
  }
}

@Composable
private fun FolderRail(
  folders: List<String>,
  selected: FolderFilter,
  onSelect: (FolderFilter) -> Unit,
) {
  LazyRow(
    contentPadding = PaddingValues(horizontal = 20.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    item {
      FolderChip(stringResource(R.string.all_saved), selected == FolderFilter.All) { onSelect(FolderFilter.All) }
    }
    item {
      FolderChip(stringResource(R.string.unfiled), selected == FolderFilter.Unfiled) { onSelect(FolderFilter.Unfiled) }
    }
    items(folders) { name ->
      val target = FolderFilter.Named(name)
      FolderChip(name, selected == target) { onSelect(target) }
    }
  }
}

@Composable
private fun FolderChip(label: String, selected: Boolean, onClick: () -> Unit) {
  val colors = LocalGarageColors.current
  Box(
    Modifier
      .height(PillHeight)
      .clip(RoundedCornerShape(50))
      .background(if (selected) colors.accent else colors.surface2)
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) colors.accentInk else colors.ink,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
    )
  }
}

// Folder chips and the action buttons share this height so the rail and actions line up.
private val PillHeight = 40.dp

@Composable
private fun PillButton(
  label: String,
  containerColor: Color,
  contentColor: Color,
  onClick: () -> Unit,
  icon: ImageVector? = null,
  enabled: Boolean = true,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = Modifier.height(PillHeight),
    shape = RoundedCornerShape(50),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
    colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
  ) {
    if (icon != null) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(4.dp))
    }
    Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
  }
}

// Swiping left reveals Move and Delete. Releasing past half the reveal width keeps them open.
@Composable
private fun SwipeRow(name: String, label: String, index: Int, onMove: () -> Unit, onDelete: () -> Unit) {
  val colors = LocalGarageColors.current
  val density = LocalDensity.current
  val scope = rememberCoroutineScope()
  val revealPx = with(density) { 144.dp.toPx() }
  val offsetX = remember { Animatable(0f) }
  val shape = RoundedCornerShape(16.dp)

  Box(
    Modifier
      .fillMaxWidth()
      .height(84.dp)
      .clip(shape)
      .staggeredEnter(index),
  ) {
    Row(Modifier.matchParentSize().background(colors.surface2)) {
      Spacer(Modifier.weight(1f))
      ActionSlot(GarageIcons.Move, stringResource(R.string.move_action), colors.ink) {
        scope.launch { offsetX.animateTo(0f) }
        onMove()
      }
      ActionSlot(GarageIcons.Delete, stringResource(R.string.delete_action), colors.ink) {
        onDelete()
      }
    }
    Row(
      Modifier
        .fillMaxSize()
        .offset { IntOffset(offsetX.value.roundToInt(), 0) }
        .background(colors.card)
        .pointerInput(name) {
          detectHorizontalDragGestures(
            onDragEnd = {
              scope.launch {
                offsetX.animateTo(if (offsetX.value < -revealPx / 2f) -revealPx else 0f)
              }
            },
            onHorizontalDrag = { change, dragAmount ->
              change.consume()
              scope.launch {
                offsetX.snapTo((offsetX.value + dragAmount).coerceIn(-revealPx, 0f))
              }
            },
          )
        }
        .padding(horizontal = 18.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(Modifier.weight(1f)) {
        Text(
          text = label.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = colors.muted,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = colors.ink,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun ActionSlot(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tint: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
  Column(
    Modifier
      .width(72.dp)
      .fillMaxSize()
      .clickable(onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(icon, contentDescription = null, tint = tint)
    Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
  }
}

@Composable
private fun EmptyFavorites(onExplore: () -> Unit) {
  val colors = LocalGarageColors.current
  Column(
    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = stringResource(R.string.empty_favorites_title),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.SemiBold,
      color = colors.ink,
    )
    Text(
      text = stringResource(R.string.empty_favorites_body),
      style = MaterialTheme.typography.bodyMedium,
      color = colors.muted,
    )
    TextButton(onClick = onExplore) { Text(stringResource(R.string.explore_makes), color = colors.ink) }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateFolderSheet(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
  var name by remember { mutableStateOf("") }
  val colors = LocalGarageColors.current
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(stringResource(R.string.create_folder_title), style = MaterialTheme.typography.titleLarge, color = colors.ink)
      Text(stringResource(R.string.create_folder_body), style = MaterialTheme.typography.bodyMedium, color = colors.muted)
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        singleLine = true,
        placeholder = { Text(stringResource(R.string.folder_name)) },
        modifier = Modifier.fillMaxWidth(),
      )
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = colors.muted) }
        TextButton(onClick = { onCreate(name) }) { Text(stringResource(R.string.create_folder_action), color = colors.ink) }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoveFolderSheet(
  name: String,
  folders: List<String>,
  onDismiss: () -> Unit,
  onMove: (String?) -> Unit,
) {
  val colors = LocalGarageColors.current
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(stringResource(R.string.move_title), style = MaterialTheme.typography.titleLarge, color = colors.ink)
      Text(stringResource(R.string.move_body, name), style = MaterialTheme.typography.bodyMedium, color = colors.muted)
      TextButton(onClick = { onMove(null) }) { Text(stringResource(R.string.unfiled), color = colors.ink) }
      folders.forEach { folder ->
        TextButton(onClick = { onMove(folder) }) { Text(folder, color = colors.ink) }
      }
    }
  }
}
