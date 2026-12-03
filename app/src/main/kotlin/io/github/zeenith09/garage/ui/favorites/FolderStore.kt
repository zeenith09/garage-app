package io.github.zeenith09.garage.ui.favorites

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf

// Folder names and favorite-to-folder links for the redesign. Kept in memory only, so they reset when the process ends.
class FolderStore {
  val folders = mutableStateListOf<String>()
  private val assignments = mutableStateMapOf<String, String>()

  fun folderOf(key: String): String? = assignments[key]

  fun assign(key: String, folder: String?) {
    if (folder == null) assignments.remove(key) else assignments[key] = folder
  }

  // Unassigns the folder's favorites so they fall back to Unfiled.
  fun deleteFolder(name: String) {
    folders.remove(name)
    assignments.entries.removeAll { it.value == name }
  }

  // Returns false for a blank or duplicate name so the sheet can stay open.
  fun createFolder(name: String): Boolean {
    val trimmed = name.trim()
    if (trimmed.isEmpty() || trimmed in folders) return false
    folders.add(trimmed)
    return true
  }
}
