package com.example.nfc



import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NfcReaderWriterScreen(
    readMessage: State<String>,
    writeMessage: MutableState<String>,
    writeMode: State<Boolean>,
    onWriteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Lectura NFC", style = MaterialTheme.typography.headlineSmall)
        Text(readMessage.value)

        HorizontalDivider(thickness = 2.dp)

        Text("Escritura NFC", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = writeMessage.value,
            onValueChange = { writeMessage.value = it },
            label = { Text("Texto a escribir") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = onWriteClick) {
            Text("Grabar en tarjeta")
        }

        if (writeMode.value) {
            Text("¡Acerca una tarjeta NFC para escribir!", color = MaterialTheme.colorScheme.primary)
        }
    }
}

