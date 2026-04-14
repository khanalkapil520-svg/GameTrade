package com.example.myfirstapp.service

import android.content.Context
import com.example.myfirstapp.model.CartItem
import com.example.myfirstapp.model.Listing
import org.json.JSONArray
import org.json.JSONObject

class CartStorage(context: Context) {

    private val prefs = context.getSharedPreferences("gametrade_cart", Context.MODE_PRIVATE)

    fun saveCart(userKey: String, cartItems: List<CartItem>) {
        val jsonArray = JSONArray()

        cartItems.forEach { item ->
            val obj = JSONObject().apply {
                put("quantity", item.quantity)

                put("listing", JSONObject().apply {
                    put("id", item.listing.id)
                    put("sellerId", item.listing.sellerId)
                    put("title", item.listing.title)
                    put("description", item.listing.description)
                    put("category", item.listing.category)
                    put("price", item.listing.price)
                    put("condition", item.listing.condition)

                    val photosArray = JSONArray()
                    item.listing.photos.forEach { photoRes ->
                        photosArray.put(photoRes)
                    }
                    put("photos", photosArray)

                    put("sellerPhotoUri", item.listing.sellerPhotoUri)
                    put("status", item.listing.status)
                    put("createdAt", item.listing.createdAt)
                    put("sellerName", item.listing.sellerName)
                    put("sellerEmail", item.listing.sellerEmail)
                })
            }
            jsonArray.put(obj)
        }

        prefs.edit().putString("cart_$userKey", jsonArray.toString()).apply()
    }

    fun loadCart(userKey: String): List<CartItem> {
        val raw = prefs.getString("cart_$userKey", null) ?: return emptyList()
        val jsonArray = JSONArray(raw)
        val items = mutableListOf<CartItem>()

        for (i in 0 until jsonArray.length()) {
            val itemObj = jsonArray.getJSONObject(i)
            val listingObj = itemObj.getJSONObject("listing")

            val photosJson = listingObj.getJSONArray("photos")
            val photos = mutableListOf<Int>()
            for (j in 0 until photosJson.length()) {
                photos.add(photosJson.getInt(j))
            }

            val listing = Listing(
                id = listingObj.getString("id"),
                sellerId = listingObj.getString("sellerId"),
                title = listingObj.getString("title"),
                description = listingObj.getString("description"),
                category = listingObj.getString("category"),
                price = listingObj.getDouble("price"),
                condition = listingObj.getString("condition"),
                photos = photos,
                sellerPhotoUri = if (listingObj.isNull("sellerPhotoUri")) null else listingObj.getString("sellerPhotoUri"),
                status = listingObj.getString("status"),
                createdAt = listingObj.getString("createdAt"),
                sellerName = listingObj.optString("sellerName", "Seller"),
                sellerEmail = if (listingObj.isNull("sellerEmail")) null else listingObj.optString("sellerEmail")
            )

            items.add(
                CartItem(
                    listing = listing,
                    quantity = itemObj.getInt("quantity")
                )
            )
        }

        return items
    }

    fun clearCart(userKey: String) {
        prefs.edit().remove("cart_$userKey").apply()
    }
}
