package com.cauaalves.smartdocspro.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cauaalves.smartdocspro.domain.model.Document
import com.cauaalves.smartdocspro.presentation.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onDocumentClick: (String) -> Unit,
    onScanClick: () -> Unit,
    viewModel: DocumentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (uiState is DocumentUiState.Loading) {
            viewModel.loadDocuments()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SmartDocs Pro",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.loadDocuments() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Atualizar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppColors.Background,
                    titleContentColor = AppColors.Foreground,
                    actionIconContentColor = AppColors.Foreground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onScanClick,
                containerColor = AppColors.Primary,
                contentColor = AppColors.PrimaryForeground,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Novo documento")
            }
        },
        containerColor = AppColors.Background
    ) { padding ->
        when (val state = uiState) {
            is DocumentUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AppColors.Primary)
                }
            }
            is DocumentUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = AppColors.Destructive,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = state.message,
                            color = AppColors.Destructive,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            }
            is DocumentUiState.Success -> {
                if (state.documents.isEmpty()) {
                    EmptyDocumentsState(modifier = Modifier.padding(padding))
                } else {
                    DocumentsList(
                        documents = state.documents,
                        onDocumentClick = onDocumentClick,
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyDocumentsState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                tint = AppColors.MutedForeground,
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = "Nenhum documento ainda",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = AppColors.Foreground,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = "Toque no botão + para escanear seu primeiro documento",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AppColors.MutedForeground
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DocumentsList(
    documents: List<Document>,
    onDocumentClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val processedToday = documents.count {
        System.currentTimeMillis() - it.createdAt < 86400000
    }
    val avgConfidence = if (documents.isNotEmpty()) {
        documents.map { it.confidenceScore }.average()
    } else 0.0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = AppColors.Primary.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    label = "Documentos",
                    value = "${documents.size}",
                    icon = Icons.Default.Description,
                    iconColor = AppColors.Primary,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Hoje",
                    value = "$processedToday",
                    icon = Icons.Default.Today,
                    iconColor = AppColors.Success,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Confiança",
                    value = "${(avgConfidence * 100).toInt()}%",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    iconColor = AppColors.Info,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Documentos Recentes",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "${documents.size} documentos processados pela IA",
                style = MaterialTheme.typography.bodyMedium.copy(color = AppColors.MutedForeground)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(documents, key = { it.id }) { doc ->
            DocumentCard(
                document = doc,
                onClick = { onDocumentClick(doc.id) }
            )
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Card),
        border = BorderStroke(1.dp, AppColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 22.sp),
                color = AppColors.Foreground
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = AppColors.MutedForeground,
                    fontSize = 12.sp
                )
            )
        }
    }
}

@Composable
private fun DocumentCard(
    document: Document,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Card),
        border = BorderStroke(1.dp, AppColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = AppColors.Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = document.type.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp)
                    )
                }
                ConfidenceBadge(score = document.confidenceScore)
            }

            Text(
                text = document.extractedFields["Nome"] ?: "Sem nome",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AppColors.MutedForeground
                ),
                maxLines = 1
            )

            Text(
                text = formatTimeAgo(document.createdAt),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = AppColors.MutedForeground,
                    fontSize = 11.sp
                )
            )
        }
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
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = "${(score * 100).toInt()}%",
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun formatTimeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / 60000
    val hours = diff / 3600000
    val days = diff / 86400000
    return when {
        minutes < 1 -> "Agora"
        minutes < 60 -> "${minutes}min"
        hours < 24 -> "${hours}h"
        else -> "${days}d"
    }
}
