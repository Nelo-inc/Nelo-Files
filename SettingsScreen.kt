package com.nelo.files.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    showHidden: Boolean,
    onToggleHidden: (Boolean) -> Unit,
    showExtensions: Boolean,
    onToggleExtensions: (Boolean) -> Unit,
    useTrash: Boolean,
    onToggleTrash: (Boolean) -> Unit,
    biometricLock: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onBackupSettings: () -> Unit,
    onOpenLegal: () -> Unit
) {
    var transferBehavior by remember { mutableStateOf("Întreabă mereu") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item {
            Text(
                "Setări",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
        item {
            SettingsCard(
                title = "Backup & Restaurare Setări",
                subtitle = "Exportă etichetele, favoritele și preferințele în .json",
                icon = Icons.Rounded.Backup,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                onClick = onBackupSettings
            )
        }
        item {
            SettingsSwitchCard(
                title = "Coș de gunoi intern (Trash)",
                subtitle = "Păstrează fișierele șterse timp de 30 de zile",
                checked = useTrash,
                onCheckedChange = onToggleTrash
            )
        }
        item {
            SettingsCard(
                title = "Curățare Cache și Thumbnails",
                subtitle = "Eliberează memoria ocupată de previzualizări",
                icon = Icons.Rounded.CleaningServices,
                shape = RoundedCornerShape(4.dp),
                onClick = onClearCache
            )
        }
        item {
            SettingsSwitchCard(
                title = "Securitate la deschidere (Vault / App)",
                subtitle = "Solicită amprentă sau cod PIN",
                checked = biometricLock,
                onCheckedChange = onToggleBiometric
            )
        }
        item {
            SettingsSwitchCard(
                title = "Afișează fișiere ascunse",
                subtitle = "Include fișierele care încep cu punct (ex: .gitignore)",
                checked = showHidden,
                onCheckedChange = onToggleHidden
            )
        }
        item {
            SettingsSwitchCard(
                title = "Afișează extensiile fișierelor",
                subtitle = "Ex: .pdf, .jpg, .apk",
                checked = showExtensions,
                onCheckedChange = onToggleExtensions
            )
        }
        item {
            SettingsCard(
                title = "Comportament la transfer",
                subtitle = "La conflict de nume: $transferBehavior",
                icon = Icons.Rounded.SyncAlt,
                shape = RoundedCornerShape(4.dp),
                onClick = {
                    transferBehavior = when (transferBehavior) {
                        "Întreabă mereu" -> "Redenumește automat"
                        "Redenumește automat" -> "Suprascrie"
                        else -> "Întreabă mereu"
                    }
                }
            )
        }
        item {
            SettingsCard(
                title = "Despre și Legal",
                subtitle = "Confidențialitate, Termeni (EULA), Licențe Open-Source",
                icon = Icons.Rounded.Gavel,
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                onClick = onOpenLegal
            )
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    shape: RoundedCornerShape,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            headlineContent = { Text(title) },
            supportingContent = { Text(subtitle) },
            leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        )
    }
}

@Composable
private fun SettingsSwitchCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            headlineContent = { Text(title) },
            supportingContent = { Text(subtitle) },
            trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        )
    }
}
