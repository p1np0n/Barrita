package com.barrita.callcenters.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.barrita.callcenters.data.Company

@Composable
fun Screens(state: UiState, vm: CompaniesViewModel) {
    val selected = state.selected
    if (selected != null) {
        BackHandler { vm.select(null) }
        DetailScreen(
            company = selected,
            isFavorite = selected.id in state.favorites,
            onBack = { vm.select(null) },
            onToggleFavorite = { vm.toggleFavorite(selected.id) },
        )
    } else {
        ListScreen(state, vm)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListScreen(state: UiState, vm: CompaniesViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Call Centers") },
                actions = {
                    IconButton(onClick = vm::toggleOnlyFavorites) {
                        Icon(
                            if (state.onlyFavorites) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Solo favoritos",
                        )
                    }
                },
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::setQuery,
                leadingIcon = { Icon(Icons.Default.Search, null) },
                placeholder = { Text("Buscar empresa o rubro") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.categories) { cat ->
                    FilterChip(
                        selected = state.category == cat,
                        onClick = { vm.setCategory(cat) },
                        label = { Text(cat) },
                    )
                }
            }
            if (state.visible.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sin resultados")
                }
            } else {
                LazyColumn {
                    items(state.visible, key = { it.id }) { c ->
                        ListItem(
                            headlineContent = { Text(c.name) },
                            supportingContent = { Text("${c.category} · ${c.phone}") },
                            trailingContent = {
                                if (c.id in state.favorites) Icon(Icons.Default.Favorite, "Favorito")
                            },
                            modifier = Modifier.clickable { vm.select(c) },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreen(
    company: Company,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val ctx = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(company.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                },
                actions = {
                    IconButton(onClick = {
                        ctx.share(buildString {
                            appendLine(company.name)
                            appendLine("Tel: ${company.phone}")
                            company.whatsapp?.let { appendLine("WhatsApp: $it") }
                            company.email?.let { appendLine("Email: $it") }
                            company.website?.let { appendLine(it) }
                        })
                    }) { Icon(Icons.Default.Share, "Compartir") }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            "Favorito",
                        )
                    }
                },
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AssistChip(onClick = {}, label = { Text(company.category) })
            company.hours?.let { Text("Horario: $it") }

            ContactButton(Icons.Default.Call, "Llamar: ${company.phone}") { ctx.dial(company.phone) }
            company.phoneAlt?.let { ContactButton(Icons.Default.Call, "Llamar: $it") { ctx.dial(it) } }
            company.whatsapp?.let { ContactButton(Icons.Default.Chat, "WhatsApp: $it") { ctx.openWhatsApp(it) } }
            company.email?.let { ContactButton(Icons.Default.Email, it) { ctx.sendEmail(it) } }
            company.website?.let { ContactButton(Icons.Default.Language, it) { ctx.openWeb(it) } }

            company.notes?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ContactButton(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Icon(icon, null)
        Spacer(Modifier.width(8.dp))
        Text(text, modifier = Modifier.weight(1f))
    }
}
