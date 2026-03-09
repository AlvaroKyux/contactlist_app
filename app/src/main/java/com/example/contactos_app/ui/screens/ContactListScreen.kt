package com.example.contactos_app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contactos_app.data.entity.Contact
import com.example.contactos_app.ui.theme.*
import com.example.contactos_app.viewmodel.ContactViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(
    viewModel: ContactViewModel,
    onContactClick: (Int) -> Unit,
    onAddContact: () -> Unit
) {
    val contacts by viewModel.allContacts.collectAsState()

    var selectedLetter by remember { mutableStateOf<Char?>(null) }

    val filteredContacts = remember(contacts, selectedLetter) {
        if (selectedLetter == null) contacts
        else contacts.filter { it.name.firstOrNull()?.uppercaseChar() == selectedLetter }
    }

    val availableLetters = remember(contacts) {
        contacts.mapNotNull { it.name.firstOrNull()?.uppercaseChar() }.toSortedSet()
    }

    // Agrupar contactos filtrados por su inicial
    val groupedContacts = remember(filteredContacts) {
        filteredContacts.groupBy { it.name.firstOrNull()?.uppercaseChar() ?: '#' }
            .toSortedMap()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Contactos", fontWeight = FontWeight.Bold, color = OnPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddContact,
                containerColor = PrimaryBlue,
                contentColor = OnPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar contacto")
            }
        },
        containerColor = BackgroundLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Filtro por letra ───────────────────────────────
            if (contacts.isNotEmpty()) {
                AlphabetFilterBar(
                    availableLetters = availableLetters,
                    selectedLetter = selectedLetter,
                    onLetterSelected = { letter ->
                        selectedLetter = if (selectedLetter == letter) null else letter
                    }
                )
            }

            // ── Contenido ──────────────────────────────────────
            when {
                contacts.isEmpty() -> {
                    EmptyState(
                        icon = { Icon(Icons.Default.Person, null, Modifier.size(80.dp), tint = DividerColor) },
                        title = "No hay contactos aún",
                        subtitle = "Toca + para agregar uno"
                    )
                }
                filteredContacts.isEmpty() -> {
                    EmptyState(
                        icon = { Icon(Icons.Default.Search, null, Modifier.size(64.dp), tint = DividerColor) },
                        title = "Sin contactos con \"$selectedLetter\"",
                        subtitle = "Toca la letra de nuevo para quitar el filtro"
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        groupedContacts.forEach { (letter, group) ->
                            // ── Encabezado de sección ──────────
                            item(key = "header_$letter") {
                                SectionHeader(letter = letter)
                            }
                            // ── Contactos de esa letra ─────────
                            items(group, key = { it.id }) { contact ->
                                ContactListItem(
                                    contact = contact,
                                    onClick = { onContactClick(contact.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Encabezado de sección alfabética ───────────────────────
@Composable
fun SectionHeader(letter: Char) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(PrimaryBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter.toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = PrimaryBlueLight.copy(alpha = 0.4f),
            thickness = 1.dp
        )
    }
}

// ── Estado vacío reutilizable ───────────────────────────────
@Composable
fun EmptyState(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            icon()
            Spacer(Modifier.height(16.dp))
            Text(title, color = TextSecondary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = TextSecondary, fontSize = 13.sp)
        }
    }
}

// ── Barra de letras ─────────────────────────────────────────
@Composable
fun AlphabetFilterBar(
    availableLetters: Set<Char>,
    selectedLetter: Char?,
    onLetterSelected: (Char) -> Unit
) {
    val alphabet = ('A'..'Z').toList()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceWhite)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = if (selectedLetter != null) "Filtrando por: $selectedLetter  (toca de nuevo para quitar)"
                   else "Filtrar por letra:",
            fontSize = 11.sp,
            color = TextSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
        )
        alphabet.chunked(13).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { letter ->
                    val hasContacts = letter in availableLetters
                    val isSelected  = letter == selectedLetter
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected  -> PrimaryBlue
                                    hasContacts -> PrimaryBlueLight.copy(alpha = 0.25f)
                                    else        -> Color.Transparent
                                }
                            )
                            .then(
                                if (hasContacts) Modifier.clickable { onLetterSelected(letter) }
                                else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter.toString(),
                            fontSize = 11.sp,
                            fontWeight = if (isSelected || hasContacts) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                isSelected  -> Color.White
                                hasContacts -> PrimaryBlue
                                else        -> DividerColor
                            }
                        )
                    }
                }
            }
        }
    }
    HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
}

// ── Item de contacto ────────────────────────────────────────
@Composable
fun ContactListItem(contact: Contact, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AvatarBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contact.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(contact.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
                if (contact.phone.isNotBlank()) {
                    Text(contact.phone, fontSize = 13.sp, color = TextSecondary)
                }
            }
            Icon(Icons.Default.Person, null, tint = PrimaryBlueLight, modifier = Modifier.size(18.dp))
        }
    }
}
