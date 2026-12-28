package com.project.reviseai

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project.reviseai.ui.theme.ReviseAITheme
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PDFBoxResourceLoader.init(applicationContext)
        setContent {
            ReviseAITheme {

                var selectdePdfName by remember { mutableStateOf<String?>(null) }
                val scope = rememberCoroutineScope()
                var extractedText by remember { mutableStateOf("") }
                var pdfError by remember { mutableStateOf<String?>(null) }

                val pdfPicker =
                    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri ->
                        if (uri != null) {
                            contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )

                            selectdePdfName = contentResolver.query(
                                uri, arrayOf(OpenableColumns.DISPLAY_NAME),
                                null, null, null
                            )?.use { cursor ->
                                val nameColum = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                                if (cursor.moveToFirst() && nameColum >= 0) {
                                    cursor.getString(nameColum)
                                } else {
                                    "Selected PDF"
                                }
                            } ?: "Selected PDF"

                            scope.launch {
                                try{
                                    pdfError = null
                                    extractedText = extractPdfText(this@MainActivity,uri)

                                    if(extractedText.isBlank()){
                                        pdfError ="No selectable text found."
                                    }
                                }catch (error: Exception) {
                                    pdfError = error.message ?: "Could not read this PDF."
                                }
                            }
                        }


                    }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier.fillMaxSize().padding(innerPadding)
                            .padding(24.dp)
                    ) {
                        Text(
                            text = "ReviseAI",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Turn your study material into a quiz."
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                pdfPicker.launch(arrayOf("application/pdf"))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Upload study material")
                        }
                        selectdePdfName?.let { name ->
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "Selected: $name")
                        }

                        if(extractedText.isNotEmpty()){
                            Text("Extracted ${extractedText.length} characters")
                        }
                        pdfError?.let { message ->
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    private suspend fun extractPdfText(
        context: Context,
        uri: Uri
    ): String = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Could not open the selected PDF." }

            PDDocument.load(input).use { document ->
                PDFTextStripper().getText(document).trim()
            }
        }
    }

}