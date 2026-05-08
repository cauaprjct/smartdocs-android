package com.cauaalves.smartdocspro.domain.model

enum class DocumentType {
    CPF, RG, CNH, CNH_VERSO, OUTRO
}

data class Document(
    val id: String,
    val type: DocumentType,
    val imageUrl: String,
    val extractedFields: Map<String, String>,
    val confidenceScore: Double,
    val createdAt: Long
)
