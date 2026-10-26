package com.example.custodescommand.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.custodescommand.R

/** Deliberately independent of Navigation 3: the existing backStack remains the source of truth. */
data class CustodesTabItem(val key: String, val label: String, val symbol: String)

@Composable
fun CustodesNavigationBar(
    items: List<CustodesTabItem>,
    selectedKey: String,
    onSelect: (String) -> Unit
) {
    NavigationBar(
        containerColor = CustodesPalette.Surface,
        contentColor = CustodesPalette.Gold,
        tonalElevation = 0.dp
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = item.key == selectedKey,
                onClick = { onSelect(item.key) },
                icon = { Text(item.symbol) },
                label = {
                    Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CustodesPalette.Gold,
                    selectedTextColor = CustodesPalette.Gold,
                    indicatorColor = CustodesPalette.Outline,
                    unselectedIconColor = CustodesPalette.SubtleText,
                    unselectedTextColor = CustodesPalette.SubtleText
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustodesTopBar(
    title: String,
    canGoBack: Boolean,
    onBack: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge, color = CustodesPalette.Gold, maxLines = 1)
                Text("ADEPTUS CUSTODES", style = MaterialTheme.typography.labelSmall, color = CustodesPalette.SubtleText)
            }
        },
        navigationIcon = {
            if (canGoBack) {
                IconButton(onClick = onBack) {
                    Text("‹", style = MaterialTheme.typography.headlineLarge, color = CustodesPalette.Gold)
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = CustodesPalette.Surface)
    )
}

@Composable
fun CustodesScrollTabs(
    tabs: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    if (tabs.isEmpty()) return
    val index = tabs.indexOf(selected).coerceAtLeast(0)
    ScrollableTabRow(
        selectedTabIndex = index,
        edgePadding = 8.dp,
        containerColor = CustodesPalette.Surface,
        contentColor = CustodesPalette.Gold
    ) {
        tabs.forEach { title ->
            Tab(
                selected = title == selected,
                onClick = { onSelect(title) },
                text = { Text(title) },
                selectedContentColor = CustodesPalette.Gold,
                unselectedContentColor = CustodesPalette.SubtleText
            )
        }
    }
}

/** Used across Datasheets, Detachments, Enhancements, Rules and Game Mode. */
@Composable
fun CustodesReferenceRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emblemId: String? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CustodesPalette.Card),
        border = BorderStroke(1.dp, CustodesPalette.Outline)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (emblemId == null) {
                Image(
                    painter = painterResource(R.drawable.ic_custodes_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
            } else {
                CustodesHeraldry(emblemId, Modifier.size(44.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, color = CustodesPalette.Text, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = CustodesPalette.SubtleText, style = MaterialTheme.typography.bodySmall)
            }
            Text("›", color = CustodesPalette.Gold, style = MaterialTheme.typography.titleLarge)
        }
    }
}

/** Minimal rules card: designed to stay readable, not overdecorate rules text. */
@Composable
fun CustodesRuleReminder(
    title: String,
    subtitle: String,
    description: String,
    modifier: Modifier = Modifier
) {
    CustodesPanel(modifier) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = CustodesPalette.Gold)
        Text(subtitle, style = MaterialTheme.typography.labelMedium, color = CustodesPalette.SubtleText)
        Text(description, style = MaterialTheme.typography.bodyMedium, color = CustodesPalette.Text)
    }
}
