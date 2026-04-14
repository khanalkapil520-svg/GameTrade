package com.example.myfirstapp.model

data class Order(
    val id: String,
    val buyerId: String,
    val buyerName: String,
    val buyerEmail: String,
    val items: List<CartItem>,
    val total: Double,
    val paymentMethod: String,
    val shippingInfo: ShippingInfo,
    val status: String,
    val createdAt: String
)
