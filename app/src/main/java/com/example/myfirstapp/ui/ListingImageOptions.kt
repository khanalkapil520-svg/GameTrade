package com.example.myfirstapp.ui

import com.example.myfirstapp.R

data class ListingImageOption(
    val label: String,
    val resId: Int
)

val listingImageOptions = listOf(
    ListingImageOption("PlayStation 5", R.drawable.ps5),
    ListingImageOption("Xbox Series X", R.drawable.xbox_series_x),
    ListingImageOption("Nintendo Switch", R.drawable.nintendo_switch),
    ListingImageOption("DualSense Controller", R.drawable.dualsense_controller),
    ListingImageOption("Xbox Controller", R.drawable.xbox_controller),
    ListingImageOption("Gaming Headset", R.drawable.gaming_headset),
    ListingImageOption("Gaming Chair", R.drawable.gaming_chair),
    ListingImageOption("RTX 4070", R.drawable.rtx_4070),
    ListingImageOption("Gaming Keyboard", R.drawable.gaming_keyboard),
    ListingImageOption("Gaming Mouse", R.drawable.gaming_mouse),
    ListingImageOption("Gaming Monitor", R.drawable.gaming_monitor),
    ListingImageOption("Elden Ring", R.drawable.elden_ring)
)
