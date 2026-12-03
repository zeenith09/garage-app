package io.github.zeenith09.garage.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.zeenith09.garage.R
import io.github.zeenith09.garage.ui.theme.LocalGarageColors

enum class GarageTab { MAKES, FAVORITES }

// Top bar on the dark "header" token: brand or back on the left, actions on the right.
@Composable
fun GarageTopBar(
    leading: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    val colors = LocalGarageColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.header)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

// Kicker, title and optional accented tail, shown at the top of each screen body.
@Composable
fun GarageScreenTitle(kicker: String, title: String, accentTitle: String? = null, accentSeparator: String? = null) {
    val colors = LocalGarageColors.current
    Column(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = kicker,
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted,
        )
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(title) }
                if (accentTitle != null) {
                    if (accentSeparator != null) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Normal)) { append(accentSeparator) }
                    }
                    withStyle(SpanStyle(color = colors.accent, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal)) {
                        append(accentTitle)
                    }
                }
            },
            style = MaterialTheme.typography.displaySmall,
            color = colors.ink,
            modifier = Modifier.semantics { heading() },
        )
    }
}

// Plain header icon button; color comes from the header token so it reads on every palette.
@Composable
fun GarageHeaderIcon(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = contentDescription, tint = LocalGarageColors.current.headerInk)
    }
}

@Composable
fun GarageBottomNav(
    selected: GarageTab,
    favoriteCount: Int,
    onSelect: (GarageTab) -> Unit,
) {
    val colors = LocalGarageColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(78.dp)
            .background(colors.card)
            .navigationBarsPadding(),
    ) {
        GarageTabItem(
            label = stringResource(R.string.makes),
            icon = GarageIcons.Car,
            selected = selected == GarageTab.MAKES,
            count = null,
            onClick = { onSelect(GarageTab.MAKES) },
        )
        GarageTabItem(
            label = stringResource(R.string.favorites),
            icon = GarageIcons.Star,
            selected = selected == GarageTab.FAVORITES,
            count = favoriteCount,
            onClick = { onSelect(GarageTab.FAVORITES) },
        )
    }
}

@Composable
private fun RowScope.GarageTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    count: Int?,
    onClick: () -> Unit,
) {
    val colors = LocalGarageColors.current
    val rule by animateColorAsState(if (selected) colors.accent else Color.Transparent, label = "tabRule")
    val tint = if (selected) colors.ink else colors.muted
    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(selected = selected, onClick = onClick, role = Role.Tab),
    ) {
        // The rule is pinned to the top edge of the tab, not the centered content below it.
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(2.dp)
                .background(rule),
        )
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint)
            Text(
                text = if (count != null) "$label  $count" else label,
                style = MaterialTheme.typography.labelMedium,
                color = tint,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
        }
    }
}

@Composable
fun GarageSearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    val colors = LocalGarageColors.current
    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        leadingIcon = { Icon(GarageIcons.Search, contentDescription = null, tint = colors.muted) },
        placeholder = { Text(placeholder, color = colors.muted) },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = colors.ink,
            unfocusedIndicatorColor = colors.line,
            focusedTextColor = colors.ink,
            unfocusedTextColor = colors.ink,
            cursorColor = colors.ink,
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
    )
}

@Composable
fun GarageSectionRule(left: String, right: String? = null) {
    val colors = LocalGarageColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(left, style = MaterialTheme.typography.labelLarge, color = colors.ink, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        if (right != null) {
            Text(right, style = MaterialTheme.typography.labelSmall, color = colors.muted)
        }
    }
}

@Composable
fun GarageFavoriteToggle(checked: Boolean, contentDescription: String, onCheckedChange: (Boolean) -> Unit) {
    val colors = LocalGarageColors.current
    IconToggleButton(checked = checked, onCheckedChange = onCheckedChange) {
        Icon(
            imageVector = if (checked) GarageIcons.Star else GarageIcons.StarOutline,
            contentDescription = contentDescription,
            tint = if (checked) colors.accent else colors.muted,
        )
    }
}

@Composable
fun GarageMessage(text: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    val colors = LocalGarageColors.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel, color = colors.ink) }
        }
    }
}

@Composable
fun GarageIndexStamp(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = LocalGarageColors.current.muted,
        modifier = Modifier.padding(horizontal = 20.dp),
    )
}
