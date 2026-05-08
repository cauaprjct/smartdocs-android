package com.cauaalves.smartdocspro.presentation.scan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cauaalves.smartdocspro.domain.model.DocumentType
import com.cauaalves.smartdocspro.presentation.home.DocumentViewModel
import com.cauaalves.smartdocspro.presentation.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    onTypeSelected: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: DocumentViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Novo Documento",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Escolha o tipo de documento",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = AppColors.MutedForeground
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            item {
                DocumentTypeOption(
                    label = "CPF",
                    description = "Cartão com foto e dados pessoais",
                    iconColor = AppColors.Info,
                    onClick = {
                        viewModel.selectScanType(DocumentType.CPF)
                        onTypeSelected()
                    }
                )
            }
            item {
                DocumentTypeOption(
                    label = "RG",
                    description = "Registro Geral de identidade",
                    iconColor = AppColors.Success,
                    onClick = {
                        viewModel.selectScanType(DocumentType.RG)
                        onTypeSelected()
                    }
                )
            }
            item {
                DocumentTypeOption(
                    label = "CNH",
                    description = "Carteira Nacional de Habilitação",
                    iconColor = AppColors.Warning,
                    onClick = {
                        viewModel.selectScanType(DocumentType.CNH)
                        onTypeSelected()
                    }
                )
            }
            item {
                DocumentTypeOption(
                    label = "CNH Verso",
                    description = "Verso da carteira de motorista",
                    iconColor = AppColors.Primary,
                    onClick = {
                        viewModel.selectScanType(DocumentType.CNH_VERSO)
                        onTypeSelected()
                    }
                )
            }
            item {
                DocumentTypeOption(
                    label = "Outro",
                    description = "Qualquer outro tipo de documento",
                    iconColor = AppColors.MutedForeground,
                    onClick = {
                        viewModel.selectScanType(DocumentType.OUTRO)
                        onTypeSelected()
                    }
                )
            }
        }
    }
}

@Composable
private fun DocumentTypeOption(
    label: String,
    description: String,
    iconColor: Color,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                    color = AppColors.Foreground
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = AppColors.MutedForeground,
                        fontSize = 13.sp
                    )
                )
            }
        }
    }
}
