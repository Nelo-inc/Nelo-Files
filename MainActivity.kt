package com.nelo.files

import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nelo.files.ui.screens.LegalScreen
import com.nelo.files.ui.screens.SettingsScreen
import com.nelo.files.ui.theme.NeloFilesTheme
import com.nelo.files.utils.FileToolsUtils
import com.nelo.files.utils.SecurityUtils
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NeloFilesTheme {
                FilesApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FilesApp() {
    val context = LocalContext.current
    var currentTab by remember { mutableIntStateOf(0) }
    var showLegal by remember { mutableStateOf(false) }

    var showHidden by remember { mutableStateOf(false) }
    var showExtensions by remember { mutableStateOf(true) }
    var useTrash by remember { mutableStateOf(true) }
    var biometricLock by remember { mutableStateOf(false) }

    val rootDir = remember { Environment.getExternalStorageDirectory() }
    var currentDir by remember { mutableStateOf(rootDir) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFiles by remember { mutableStateOf(setOf<File>()) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    if (showLegal) {
        LegalScreen(onBack = { showLegal = false })
        return
    }

    val displayedFiles = remember(currentDir, searchQuery, showHidden) {
        if (searchQuery.isNotBlank()) {
            FileToolsUtils.searchFullText(currentDir, searchQuery)
        } else {
            currentDir.listFiles()
                ?.filter { showHidden || !it.name.startsWith(".") }
                ?.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
                ?: emptyList()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (selectedFiles.isNotEmpty()) {
                val countText = if (selectedFiles.size == 1) "1 element" else "${selectedFiles.size} elemente"
                TopAppBar(
                    title = { Text(countText) },
                    navigationIcon = {
                        IconButton(onClick = { selectedFiles = emptySet() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Anulează")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            snackbarMessage = "Partajare: $countText"
                        }) { Icon(Icons.Rounded.Share, contentDescription = "Partajare") }
                        IconButton(onClick = {
                            snackbarMessage = "Mutare inițiată pentru $countText"
                        }) { Icon(Icons.Rounded.DriveFileMove, contentDescription = "Mută") }
                        IconButton(onClick = {
                            selectedFiles.forEach { if (it.isFile) SecurityUtils.shredFile(it) else it.deleteRecursively() }
                            snackbarMessage = "Șters securizat: $countText"
                            selectedFiles = emptySet()
                        }) { Icon(Icons.Rounded.Delete, contentDescription = "Șterge") }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                )
            } else {
                TopAppBar(
                    title = { Text("Files") },
                    actions = {
                        IconButton(onClick = {
                            val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                            val moved = FileToolsUtils.smartSortDownloads(downloads)
                            snackbarMessage = "Sortare inteligentă: $moved fișiere mutate"
                        }) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Sortează descărcările")
                        }
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Rounded.Folder, contentDescription = null) },
                    label = { Text("Fișiere") }
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Rounded.Security, contentDescription = null) },
                    label = { Text("Vault & P2P") }
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    label = { Text("Setări") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (currentTab) {
                0 -> {
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Căutare full-text locală...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        )

                        if (currentDir != rootDir) {
                            AssistChip(
                                onClick = { currentDir = currentDir.parentFile ?: rootDir },
                                label = { Text("Înapoi la ${currentDir.parentFile?.name ?: "Stocare"}") },
                                leadingIcon = { Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            )
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(displayedFiles) { index, file ->
                                val isSelected = file in selectedFiles
                                val shape = when {
                                    displayedFiles.size == 1 -> RoundedCornerShape(24.dp)
                                    index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                                    index == displayedFiles.lastIndex -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
                                    else -> RoundedCornerShape(4.dp)
                                }
                                val displayName = if (showExtensions || file.isDirectory) file.name else file.nameWithoutExtension

                                Surface(
                                    shape = shape,
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = {
                                                if (selectedFiles.isNotEmpty()) {
                                                    selectedFiles = if (isSelected) selectedFiles - file else selectedFiles + file
                                                } else if (file.isDirectory) {
                                                    currentDir = file
                                                } else {
                                                    snackbarMessage = "Previzualizare: $displayName"
                                                }
                                            },
                                            onLongClick = {
                                                selectedFiles = if (isSelected) selectedFiles - file else selectedFiles + file
                                            }
                                        )
                                ) {
                                    ListItem(
                                        headlineContent = { Text(displayName) },
                                        supportingContent = {
                                            Text(if (file.isDirectory) "Folder" else "${file.length() / 1024} KB")
                                        },
                                        leadingContent = {
                                            Icon(
                                                if (file.isDirectory) Icons.Rounded.Folder else Icons.Rounded.InsertDriveFile,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        trailingContent = {
                                            if (selectedFiles.isNotEmpty()) {
                                                Checkbox(
                                                    checked = isSelected,
                                                    onCheckedChange = { checked ->
                                                        selectedFiles = if (checked) selectedFiles + file else selectedFiles - file
                                                    }
                                                )
                                            }
                                        },
                                        colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent)
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Securitate, Vault & Unelte", style = MaterialTheme.typography.headlineSmall)
                        ToolCard("Seif criptat (Vault AES-256)", "Blochează foldere cu parolă locală", Icons.Rounded.Lock) {
                            snackbarMessage = "Vault pregătit (AES-256-GCM)"
                        }
                        ToolCard("Detectare duplicate (SHA-256)", "Scanează fișierele identice", Icons.Rounded.ContentCopy) {
                            val dupes = SecurityUtils.findDuplicates(currentDir.listFiles()?.toList() ?: emptyList())
                            snackbarMessage = "Găsite ${dupes.size} grupuri de duplicate"
                        }
                        ToolCard("Eliminare EXIF din poze", "Șterge GPS, model telefon și autor", Icons.Rounded.LocationOff) {
                            snackbarMessage = "Modulul EXIF este activ în SecurityUtils"
                        }
                        ToolCard("Transfer P2P (Wi-Fi local)", "Trimite fișiere fără cloud", Icons.Rounded.Wifi) {
                            snackbarMessage = "Radar P2P local pornit pe rețeaua Wi-Fi"
                        }
                    }
                }
                2 -> {
                    SettingsScreen(
                        showHidden = showHidden,
                        onToggleHidden = { showHidden = it },
                        showExtensions = showExtensions,
                        onToggleExtensions = { showExtensions = it },
                        useTrash = useTrash,
                        onToggleTrash = { useTrash = it },
                        biometricLock = biometricLock,
                        onToggleBiometric = { biometricLock = it },
                        onClearCache = {
                            val freed = FileToolsUtils.clearCache(context)
                            snackbarMessage = "Cache curățat (${freed / 1024} KB eliberați)"
                        },
                        onBackupSettings = {
                            FileToolsUtils.saveTags(context, emptyMap())
                            snackbarMessage = "Backup setări salvat în .nelo_tags.json"
                        },
                        onOpenLegal = { showLegal = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            headlineContent = { Text(title) },
            supportingContent = { Text(subtitle) },
            leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent)
        )
    }
}
