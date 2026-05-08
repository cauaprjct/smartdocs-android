package com.cauaalves.smartdocspro.presentation.scan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cauaalves.smartdocspro.domain.model.Document
import com.cauaalves.smartdocspro.presentation.home.DocumentViewModel
import com.cauaalves.smartdocspro.presentation.home.ScanUiState
import com.cauaalves.smartdocspro.presentation.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanResultScreen(
    onSave: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: DocumentViewModel = viewModel()
) {
    val scanState by viewModel.scanUiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Resultado",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppColors.Background,
                    titleContentColor = AppColors.Foreground,
                    navigationIconContentColor = AppColors.Foreground
                )
            )
        },
        containerColor = AppColors.Background
    ) { padding ->
        when (val state = scanState) {
            is ScanUiState.Processing -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        CircularProgressIndicator(
                            color = AppColors.Primary,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Processando documento...",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = AppColors.MutedForeground
                            )
                        )
                        Text(
                            text = "A IA está extraindo os dados",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = AppColors.MutedForeground.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
            }
            is ScanUiState.Result -> {
                ResultContent(
                    document = state.document,
                    onSave = { updatedDoc ->
                        viewModel.saveScannedDocument(updatedDoc)
                        onSave()
                    },
                    modifier = Modifier.padding(padding)
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum resultado disponível",
                        color = AppColors.MutedForeground
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultContent(
    document: Document,
    onSave: (Document) -> Unit,
    modifier: Modifier = Modifier
) {
    val fields = remember(document.id) {
        mutableStateMapOf<String, String>().apply {
            putAll(document.extractedFields)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.Card),
            border = BorderStroke(1.dp, AppColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dados Extraídos",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp)
                    )
                    ConfidenceBadge(score = document.confidenceScore)
                }

                Text(
                    text = "Revise e edite os campos antes de salvar.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = AppColors.MutedForeground
                    )
                )

                fields.toMap().forEach { (key, value) ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = { fields[key] = it },
                        label = { Text(key) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Primary,
                            unfocusedBorderColor = AppColors.Border,
                            focusedLabelColor = AppColors.Primary,
                            unfocusedLabelColor = AppColors.MutedForeground,
                            focusedTextColor = AppColors.Foreground,
                            unfocusedTextColor = AppColors.Foreground,
                            focusedContainerColor = AppColors.Background,
                            unfocusedContainerColor = AppColors.Background
                        ),
                        singleLine = true
                    )
                }
            }
        }

        Button(
            onClick = {
                val updated = document.copy(extractedFields = fields.toMap())
                onSave(updated)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Primary,
                contentColor = AppColors.PrimaryForeground
            )
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
            Text(
                text = "Salvar Documento",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ConfidenceBadge(score: Double) {
    val (color, bgColor) = when {
        score >= 0.95 -> Pair(AppColors.Success, AppColors.Success.copy(alpha = 0.12f))
        score >= 0.80 -> Pair(AppColors.Warning, AppColors.Warning.copy(alpha = 0.12f))
        else -> Pair(AppColors.Destructive, AppColors.Destructive.copy(alpha = 0.12f))
    }
    Box(
        modifier = androidx.compose.ui.Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = "${(score * 100).toInt()}% confiança",
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
