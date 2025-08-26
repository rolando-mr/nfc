package com.example.nfc



import android.app.PendingIntent
import android.content.Intent
import android.nfc.*
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember


class MainActivity : ComponentActivity() {

    private var nfcAdapter: NfcAdapter? = null
    private lateinit var pendingIntent: PendingIntent

    private val nfcReadData = mutableStateOf("Esperando tarjeta NFC...")
    private val nfcWriteData = mutableStateOf("") // Texto a escribir
    private val writeMode = mutableStateOf(false) // Modo escritura activado

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null) {
            nfcReadData.value = "Este dispositivo no soporta NFC"
        } else if (!nfcAdapter!!.isEnabled) {
            startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
        }

        pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_MUTABLE
        )

        setContent {

                NfcReaderWriterScreen(
                    readMessage = nfcReadData,
                    writeMessage = nfcWriteData,
                    writeMode = writeMode,
                    onWriteClick = {
                        writeMode.value = true
                        nfcReadData.value = "Acerca una tarjeta para grabar..."
                    }
                )

            val persona = Persona("Luisa", 22)
            persona.saludar()  // Output: Hola, me llamo Luisa.
            persona.edad=45
            persona.saludar()
        }
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, null, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent?.let {
            val tag = it.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
            if (tag != null) {
                if (writeMode.value) {
                    writeToTag(nfcWriteData.value, tag)
                    writeMode.value = false
                } else {
                    readFromTag(tag)
                }
            }
        }
    }

    private fun readFromTag(tag: Tag) {
        try {
            val ndef = Ndef.get(tag)
            ndef?.connect()
            val message = ndef?.ndefMessage
            val payload = message?.records?.get(0)?.payload
            val text = payload?.toString(Charsets.UTF_8)?.drop(3) ?: "Sin datos"
            nfcReadData.value = "Leído: $text"
            ndef?.close()
        } catch (e: Exception) {
            nfcReadData.value = "Error al leer la tarjeta"
        }
    }

    private fun writeToTag(text: String, tag: Tag) {
        val message = NdefMessage(
            arrayOf(NdefRecord.createTextRecord("es", text))
        )

        try {
            val ndef = Ndef.get(tag)
            if (ndef != null) {
                ndef.connect()
                if (!ndef.isWritable) {
                    showToast("La tarjeta no es escribible")
                    return
                }
                if (ndef.maxSize < message.toByteArray().size) {
                    showToast("Mensaje demasiado grande para esta tarjeta")
                    return
                }
                ndef.writeNdefMessage(message)
                showToast("¡Mensaje escrito exitosamente!")
                ndef.close()
            } else {
                val formatable = NdefFormatable.get(tag)
                if (formatable != null) {
                    formatable.connect()
                    formatable.format(message)
                    showToast("¡Tarjeta formateada y mensaje escrito!")
                    formatable.close()
                } else {
                    showToast("La tarjeta no soporta NDEF")
                }
            }
        } catch (e: Exception) {
            showToast("Error al escribir en la tarjeta")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

