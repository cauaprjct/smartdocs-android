package com.cauaalves.smartdocspro.presentation.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cauaalves.smartdocspro.presentation.home.DocumentViewModel
import com.cauaalves.smartdocspro.presentation.home.ScanUiState
import com.cauaalves.smartdocspro.presentation.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanPreviewScreen(
    onConfirm: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: DocumentViewModel = viewModel()
) {
    val scanState by viewModel.scanUiState.collectAsState()
    val docType = (scanState as? ScanUiState.TypeSelected)?.docType
        ?: (scanState as? ScanUiState.Captured)?.docType

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Preview",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Documento selecionado: ${docType?.name ?: ""}",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = AppColors.MutedForeground
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppColors.Card),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = AppColors.MutedForeground,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "Imagem capturada",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = AppColors.MutedForeground
                            )
                        )
                        Text(
                            text = "(Simulação — em produção seria a foto real)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = AppColors.MutedForeground.copy(alpha = 0.6f)
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = "Confira se a imagem está nítida e legível antes de prosseguir.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = AppColors.MutedForeground
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        viewModel.setCapturedImage("mock://image/${System.currentTimeMillis()}")
                        viewModel.processDocument()
                        onConfirm()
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
                    Text(
                        text = "Processar com IA",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
