package com.example.myfirstapp.model

data class Listing(
    val id: String,
    val sellerId: String,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val condition: String,
    val photos: List<Int> = emptyList(),
    val sellerPhotoUri: String? = null,
    val status: String = "Active",
    val createdAt: String = "2026-04-13",
    val sellerName: String = "Seller",
    val sellerEmail: String? = null
)
