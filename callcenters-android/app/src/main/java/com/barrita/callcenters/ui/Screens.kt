package com.barrita.callcenters.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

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

@Composable
private fun Avatar(category: String, size: Int = 44) {
    val style = catStyle(category)
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(style.color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(style.icon, null, tint = style.color, modifier = Modifier.size((size * 0.55f).dp))
    }
}

@Composable
private fun ListScreen(state: UiState, vm: CompaniesViewModel) {
    val ctx = LocalContext.current
    Scaffold(containerColor = Color.Transparent) { pad ->
        Column(Modifier.padding(pad)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Call Centers", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${state.visible.size} de ${state.companies.size} contactos · sin internet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = vm::toggleOnlyFavorites) {
                    Icon(
                        if (state.onlyFavorites) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Solo favoritos",
                        tint = if (state.onlyFavorites) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::setQuery,
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (state.query.isNotEmpty())
                        IconButton(onClick = { vm.setQuery("") }) { Icon(Icons.Default.Close, "Borrar") }
                },
                placeholder = { Text("Buscar empresa o rubro") },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            )
            Row(
                Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf<Pair<String?, String>>(null to "Todas", "publica" to "Públicas", "privada" to "Privadas").forEach { (t, label) ->
                    FilterChip(
                        selected = state.type == t,
                        onClick = { vm.setType(t) },
                        label = { Text(label) },
                        shape = CircleShape,
                    )
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.categories) { cat ->
                    val style = catStyle(cat)
                    FilterChip(
                        selected = state.category == cat,
                        onClick = { vm.setCategory(cat) },
                        label = { Text(cat) },
                        leadingIcon = { Icon(style.icon, null, Modifier.size(18.dp), tint = style.color) },
                        shape = CircleShape,
                    )
                }
            }
            if (state.visible.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.outline)
                        Text("Sin resultados", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.visible, key = { it.id }) { c ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable { vm.select(c) },
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Avatar(c.category)
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        c.name, style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        "${c.category} · ${typeLabel(c.type)}", style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        c.phone, style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium,
                                    )
                                }
                                if (c.id in state.favorites) {
                                    Icon(Icons.Default.Favorite, "Favorito", tint = Color(0xFFE53935), modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                }
                                FilledTonalIconButton(onClick = { ctx.dial(c.phone) }) {
                                    Icon(Icons.Default.Call, "Llamar a ${c.name}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailScreen(
    company: com.barrita.callcenters.data.Company,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val ctx = LocalContext.current
    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { ctx.dial(company.phone) },
                icon = { Icon(Icons.Default.Call, null) },
                text = { Text("Llamar") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                Spacer(Modifier.weight(1f))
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
                        tint = if (isFavorite) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar(company.category, size = 84)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            company.name, style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        AssistChip(onClick = {}, label = { Text("${company.category} · ${typeLabel(company.type)}") }, shape = CircleShape)
                        Spacer(Modifier.height(8.dp))
                    }
                }
                company.hours?.let { item { ContactRow(Icons.Default.Schedule, "Horario", it, null) } }
                item { ContactRow(Icons.Default.Call, company.phone, "Teléfono") { ctx.dial(company.phone) } }
                company.phoneAlt?.let { item { ContactRow(Icons.Default.Call, it, "Teléfono alternativo") { ctx.dial(it) } } }
                company.whatsapp?.let { item { ContactRow(Icons.Default.Chat, it, "WhatsApp") { ctx.openWhatsApp(it) } } }
                company.email?.let { item { ContactRow(Icons.Default.Email, it, "Email") { ctx.sendEmail(it) } } }
                company.website?.let { item { ContactRow(Icons.Default.Language, it, "Sitio web") { ctx.openWeb(it) } } }
                company.notes?.let {
                    item {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer).padding(14.dp),
                        ) {
                            Icon(Icons.Default.Info, null, Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(it, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactRow(icon: ImageVector, title: String, subtitle: String, onClick: (() -> Unit)?) {
    val shape = RoundedCornerShape(16.dp)
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth().clip(shape).then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun typeLabel(type: String) = if (type == "publica") "Pública" else "Privada"
