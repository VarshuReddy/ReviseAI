package com.project.reviseai.activity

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.project.reviseai.ui.theme.ReviseAITheme
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
                                try {
                                    pdfError = null
                                    extractedText = extractPdfText(this@MainActivity, uri)

                                    if (extractedText.isBlank()) {
                                        pdfError = "No selectable text found."
                                    }
                                } catch (error: Exception) {
                                    pdfError = error.message ?: "Could not read this PDF."
                                }
                            }
                        }
                    }


                var generatedQuiz by remember { mutableStateOf<List<QuizQuestion>?>(null) }
                var isGenerating by remember { mutableStateOf(false) }
                var generationError by remember { mutableStateOf<String?>(null) }

                val quizGenerator = remember { GeminiQuizGenerator() }

                if (generatedQuiz != null) {
                    QuizScreen(
                        questions = generatedQuiz!!,
                        onExit = { generatedQuiz = null }
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background
                    )
                    { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(horizontal = 22.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Text(
                                text = "ReviseAI",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = "Study smarter, one question at a time.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Your study material",
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Text(
                                        text = "Choose a PDF. ReviseAI will read its text on your device.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    OutlinedButton(
                                        onClick = {
                                            pdfPicker.launch(arrayOf("application/pdf"))
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Choose PDF")
                                    }

                                    selectdePdfName?.let { name ->
                                        Text(
                                            text = "Selected: $name",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }

                                    if (extractedText.isNotBlank()) {
                                        Text(
                                            text = "Ready to make a quiz · ${extractedText.length} characters",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    pdfError?.let { message ->
                                        Text(
                                            text = message,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                isGenerating = true
                                                generationError = null

                                                try {
                                                    generatedQuiz =
                                                        quizGenerator.generateQuiz(extractedText)
                                                } catch (error: Exception) {
                                                    generationError =
                                                        error.message ?: "Quiz generation failed."
                                                } finally {
                                                    isGenerating = false
                                                }
                                            }
                                        },
                                        enabled = extractedText.isNotBlank() && !isGenerating,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text(
                                            if (isGenerating) "Creating your quiz…" else "Generate quiz"
                                        )
                                    }

                                    generationError?.let { message ->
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


data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

data class QuizResponse(
    val questions: List<QuizQuestion>
)