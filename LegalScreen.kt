package com.nelo.files.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Despre & Legal") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Înapoi")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LegalCard(
                title = "Politica de Confidențialitate (100% Offline)",
                body = "Aplicația Files funcționează exclusiv offline. Nu colectează, nu stochează și nu trimite date personale către niciun server extern. Permisiunile de stocare sunt folosite strict pentru navigarea, organizarea și criptarea fișierelor pe dispozitivul tău. Permisiunea de rețea locală este utilizată exclusiv pentru transferul Peer-to-Peer (P2P) pe Wi-Fi."
            )
            LegalCard(
                title = "Termeni și Condiții (EULA & Disclaimer)",
                body = "Aplicația oferă funcții de ștergere securizată (File Shredder) și criptare AES-256 (Vault). Dezvoltatorul nu este responsabil pentru pierderea datelor cauzată de ștergerea accidentală a fișierelor sau de uitarea parolei de criptare. Recomandăm păstrarea copiilor de siguranță ale fișierelor importante."
            )
            LegalCard(
                title = "Licențe Open-Source (Third-Party Notices)",
                body = "• AndroidX Core, Lifecycle, Navigation, ExifInterface, Biometric — Apache License 2.0\n• Jetpack Compose & Material 3 — Apache License 2.0\n• Material Icons Extended — Apache License 2.0\n• Kotlin Standard Library — Apache License 2.0"
            )
        }
    }
}

@Composable
private fun LegalCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
