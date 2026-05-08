package com.cauaalves.smartdocspro.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cauaalves.smartdocspro.domain.model.Document
import com.cauaalves.smartdocspro.domain.model.DocumentType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed class DocumentUiState {
    data object Loading : DocumentUiState()
    data class Success(val documents: List<Document>) : DocumentUiState()
    data class Error(val message: String) : DocumentUiState()
}

sealed class ScanUiState {
    data object Idle : ScanUiState()
    data class TypeSelected(val docType: DocumentType) : ScanUiState()
    data class Captured(val imageUri: String, val docType: DocumentType) : ScanUiState()
    data class Processing(val docType: DocumentType) : ScanUiState()
    data class Result(val document: Document) : ScanUiState()
}

class DocumentViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<DocumentUiState>(DocumentUiState.Loading)
    val uiState: StateFlow<DocumentUiState> = _uiState

    private val _scanUiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanUiState: StateFlow<ScanUiState> = _scanUiState

    private val _documents = mutableListOf<Document>()

    init {
        loadDocuments()
    }

    fun loadDocuments() {
        viewModelScope.launch {
            _uiState.value = DocumentUiState.Loading
            try {
                if (_documents.isEmpty()) {
                    _documents.addAll(
                        listOf(
                            Document(
                                id = "1",
                                type = DocumentType.CPF,
                                imageUrl = "",
                                extractedFields = mapOf(
                                    "Nome" to "João da Silva",
                                    "CPF" to "123.456.789-00",
                                    "Data de Nascimento" to "15/03/1990",
                                    "RG" to "12.345.678-9"
                                ),
                                confidenceScore = 0.97,
                                createdAt = System.currentTimeMillis() - 3600000
                            ),
                            Document(
                                id = "2",
                                type = DocumentType.CNH,
                                imageUrl = "",
                                extractedFields = mapOf(
                                    "Nome" to "Maria Oliveira",
                                    "CPF" to "987.654.321-00",
                                    "CNH" to "12345678901",
                                    "Validade" to "10/2028",
                                    "Categoria" to "AB"
                                ),
                                confidenceScore = 0.94,
                                createdAt = System.currentTimeMillis() - 86400000
                            ),
                            Document(
                                id = "3",
                                type = DocumentType.RG,
                                imageUrl = "",
                                extractedFields = mapOf(
                                    "Nome" to "Carlos Souza",
                                    "RG" to "45.678.901-2",
                                    "Órgão Emissor" to "SSP/SP",
                                    "Data de Nascimento" to "22/07/1985"
                                ),
                                confidenceScore = 0.89,
                                createdAt = System.currentTimeMillis() - 172800000
                            )
                        )
                    )
                }
                _uiState.value = DocumentUiState.Success(_documents.toList())
            } catch (e: Exception) {
                _uiState.value = DocumentUiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    fun selectScanType(docType: DocumentType) {
        _scanUiState.value = ScanUiState.TypeSelected(docType)
    }

    fun setCapturedImage(imageUri: String) {
        val current = _scanUiState.value
        if (current is ScanUiState.TypeSelected) {
            _scanUiState.value = ScanUiState.Captured(imageUri, current.docType)
        }
    }

    fun processDocument() {
        viewModelScope.launch {
            val current = _scanUiState.value
            if (current !is ScanUiState.Captured) return@launch
            _scanUiState.value = ScanUiState.Processing(current.docType)
            delay(1500)

            val extracted = when (current.docType) {
                DocumentType.CPF -> mapOf(
                    "Nome" to "Novo Documento",
                    "CPF" to "000.000.000-00",
                    "Data de Nascimento" to "01/01/2000",
                    "RG" to "00.000.000-0"
                )
                DocumentType.CNH -> mapOf(
                    "Nome" to "Novo Documento",
                    "CPF" to "000.000.000-00",
                    "CNH" to "00000000000",
                    "Validade" to "12/2030",
                    "Categoria" to "B"
                )
                DocumentType.RG -> mapOf(
                    "Nome" to "Novo Documento",
                    "RG" to "00.000.000-0",
                    "Órgão Emissor" to "SSP/SP",
                    "Data de Nascimento" to "01/01/2000"
                )
                DocumentType.CNH_VERSO -> mapOf(
                    "Nome" to "Novo Documento",
                    "CPF" to "000.000.000-00",
                    "Observações" to "Sem restrições"
                )
                DocumentType.OUTRO -> mapOf(
                    "Nome" to "Novo Documento",
                    "Informação" to "Texto detectado"
                )
            }

            val doc = Document(
                id = UUID.randomUUID().toString(),
                type = current.docType,
                imageUrl = current.imageUri,
                extractedFields = extracted,
                confidenceScore = (85..98).random() / 100.0,
                createdAt = System.currentTimeMillis()
            )
            _scanUiState.value = ScanUiState.Result(doc)
        }
    }

    fun saveScannedDocument(document: Document) {
        _documents.add(0, document)
        _uiState.value = DocumentUiState.Success(_documents.toList())
        resetScan()
    }

    fun resetScan() {
        _scanUiState.value = ScanUiState.Idle
    }
}
