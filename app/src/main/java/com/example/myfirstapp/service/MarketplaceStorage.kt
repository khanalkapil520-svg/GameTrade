package com.example.myfirstapp.service

import android.content.Context
import com.example.myfirstapp.model.CartItem
import com.example.myfirstapp.model.Listing
import com.example.myfirstapp.model.Order
import com.example.myfirstapp.model.ShippingInfo
import org.json.JSONArray
import org.json.JSONObject

class MarketplaceStorage(context: Context) {

    private val prefs = context.getSharedPreferences("gametrade_marketplace", Context.MODE_PRIVATE)

    fun loadListings(): List<Listing> {
        val raw = prefs.getString(LISTINGS_KEY, null) ?: return emptyList()
        val jsonArray = JSONArray(raw)
        return buildList {
            for (i in 0 until jsonArray.length()) {
                add(listingFromJson(jsonArray.getJSONObject(i)))
            }
        }
    }

    fun saveListings(listings: List<Listing>) {
        val jsonArray = JSONArray()
        listings.forEach { jsonArray.put(listingToJson(it)) }
        prefs.edit().putString(LISTINGS_KEY, jsonArray.toString()).apply()
    }

    fun loadOrders(): List<Order> {
        val raw = prefs.getString(ORDERS_KEY, null) ?: return emptyList()
        val jsonArray = JSONArray(raw)
        return buildList {
            for (i in 0 until jsonArray.length()) {
                add(orderFromJson(jsonArray.getJSONObject(i)))
            }
        }
    }

    fun saveOrders(orders: List<Order>) {
        val jsonArray = JSONArray()
        orders.forEach { jsonArray.put(orderToJson(it)) }
        prefs.edit().putString(ORDERS_KEY, jsonArray.toString()).apply()
    }

    private fun listingToJson(listing: Listing): JSONObject {
        return JSONObject().apply {
            put("id", listing.id)
            put("sellerId", listing.sellerId)
            put("title", listing.title)
            put("description", listing.description)
            put("category", listing.category)
            put("price", listing.price)
            put("condition", listing.condition)
            put("photos", JSONArray().apply { listing.photos.forEach { put(it) } })
            put("sellerPhotoUri", listing.sellerPhotoUri)
            put("status", listing.status)
            put("createdAt", listing.createdAt)
            put("sellerName", listing.sellerName)
            put("sellerEmail", listing.sellerEmail)
        }
    }

    private fun listingFromJson(obj: JSONObject): Listing {
        val photosArray = obj.optJSONArray("photos") ?: JSONArray()
        val photos = buildList {
            for (i in 0 until photosArray.length()) {
                add(photosArray.getInt(i))
            }
        }

        return Listing(
            id = obj.getString("id"),
            sellerId = obj.getString("sellerId"),
            title = obj.getString("title"),
            description = obj.getString("description"),
            category = obj.getString("category"),
            price = obj.getDouble("price"),
            condition = obj.getString("condition"),
            photos = photos,
            sellerPhotoUri = if (obj.isNull("sellerPhotoUri")) null else obj.getString("sellerPhotoUri"),
            status = obj.optString("status", "Active"),
            createdAt = obj.optString("createdAt", "2026-04-13"),
            sellerName = obj.optString("sellerName", "Seller"),
            sellerEmail = if (obj.isNull("sellerEmail")) null else obj.optString("sellerEmail")
        )
    }

    private fun orderToJson(order: Order): JSONObject {
        return JSONObject().apply {
            put("id", order.id)
            put("buyerId", order.buyerId)
            put("buyerName", order.buyerName)
            put("buyerEmail", order.buyerEmail)
            put("items", JSONArray().apply {
                order.items.forEach { item ->
                    put(
                        JSONObject().apply {
                            put("quantity", item.quantity)
                            put("listing", listingToJson(item.listing))
                        }
                    )
                }
            })
            put("total", order.total)
            put("paymentMethod", order.paymentMethod)
            put(
                "shippingInfo",
                JSONObject().apply {
                    put("fullName", order.shippingInfo.fullName)
                    put("address", order.shippingInfo.address)
                    put("city", order.shippingInfo.city)
                    put("state", order.shippingInfo.state)
                    put("zipCode", order.shippingInfo.zipCode)
                }
            )
            put("status", order.status)
            put("createdAt", order.createdAt)
        }
    }

    private fun orderFromJson(obj: JSONObject): Order {
        val itemsArray = obj.getJSONArray("items")
        val items = buildList {
            for (i in 0 until itemsArray.length()) {
                val itemObj = itemsArray.getJSONObject(i)
                add(
                    CartItem(
                        listing = listingFromJson(itemObj.getJSONObject("listing")),
                        quantity = itemObj.getInt("quantity")
                    )
                )
            }
        }

        val shippingObj = obj.getJSONObject("shippingInfo")
        val shippingInfo = ShippingInfo(
            fullName = shippingObj.getString("fullName"),
            address = shippingObj.getString("address"),
            city = shippingObj.getString("city"),
            state = shippingObj.getString("state"),
            zipCode = shippingObj.getString("zipCode")
        )

        return Order(
            id = obj.getString("id"),
            buyerId = obj.getString("buyerId"),
            buyerName = obj.getString("buyerName"),
            buyerEmail = obj.getString("buyerEmail"),
            items = items,
            total = obj.getDouble("total"),
            paymentMethod = obj.getString("paymentMethod"),
            shippingInfo = shippingInfo,
            status = obj.getString("status"),
            createdAt = obj.getString("createdAt")
        )
    }

    private companion object {
        const val LISTINGS_KEY = "listings"
        const val ORDERS_KEY = "orders"
    }
}
