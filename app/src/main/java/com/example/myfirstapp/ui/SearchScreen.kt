package com.example.myfirstapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myfirstapp.R
import com.example.myfirstapp.model.Listing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    listings: List<Listing>,
    onOpenListing: (Listing) -> Unit,
    onBack: () -> Unit
) {
    var keyword by remember { mutableStateOf("") }
    val categories = listOf("All", "Consoles", "Controllers", "Headsets", "Gaming chairs", "PC components", "Video games")
    val sortOptions = listOf("Newest", "Price: Low to High", "Price: High to Low")
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedSort by remember { mutableStateOf("Newest") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }
    var searchTriggered by remember { mutableStateOf(false) }

    val demoListings = listOf(
        Listing("1", "seller1", "PlayStation 5", "Latest Sony console", "Consoles", 499.99, "Like New", listOf(R.drawable.ps5), null, "Active", "2026-04-13", "Sony Seller", "sony@gametrade.com"),
        Listing("2", "seller2", "Xbox Series X", "Powerful Xbox console", "Consoles", 479.99, "New", listOf(R.drawable.xbox_series_x), null, "Active", "2026-04-13", "Xbox Hub", "xbox@gametrade.com"),
        Listing("3", "seller3", "Nintendo Switch", "Portable Nintendo console", "Consoles", 279.99, "Used", listOf(R.drawable.nintendo_switch), null, "Active", "2026-04-13", "Switch Store", "switch@gametrade.com"),
        Listing("4", "seller4", "DualSense Controller", "PS5 wireless controller", "Controllers", 64.99, "New", listOf(R.drawable.dualsense_controller), null, "Active", "2026-04-13", "Controller Corner", "controller@gametrade.com"),
        Listing("5", "seller5", "Xbox Controller", "Xbox wireless controller", "Controllers", 59.99, "Like New", listOf(R.drawable.xbox_controller), null, "Active", "2026-04-13", "Xbox Hub", "xbox@gametrade.com"),
        Listing("6", "seller6", "Gaming Headset", "Surround sound headset", "Headsets", 89.99, "New", listOf(R.drawable.gaming_headset), null, "Active", "2026-04-13", "Audio Arena", "audio@gametrade.com"),
        Listing("7", "seller7", "Gaming Chair", "Comfortable chair for long sessions", "Gaming chairs", 199.99, "Used", listOf(R.drawable.gaming_chair), null, "Active", "2026-04-13", "Seat Kings", "chairs@gametrade.com"),
        Listing("8", "seller8", "RTX 4070", "High-performance graphics card", "PC components", 599.99, "New", listOf(R.drawable.rtx_4070), null, "Active", "2026-04-13", "PC Parts Pro", "pcparts@gametrade.com"),
        Listing("9", "seller9", "Gaming Keyboard", "Mechanical RGB keyboard", "PC components", 79.99, "Like New", listOf(R.drawable.gaming_keyboard), null, "Active", "2026-04-13", "PC Parts Pro", "pcparts@gametrade.com"),
        Listing("10", "seller10", "Gaming Mouse", "Precision gaming mouse", "PC components", 49.99, "New", listOf(R.drawable.gaming_mouse), null, "Active", "2026-04-13", "PC Parts Pro", "pcparts@gametrade.com"),
        Listing("11", "seller11", "Gaming Monitor", "144Hz gaming monitor", "PC components", 229.99, "Used", listOf(R.drawable.gaming_monitor), null, "Active", "2026-04-13", "Display Depot", "display@gametrade.com"),
        Listing("12", "seller12", "Elden Ring", "Popular action RPG game", "Video games", 39.99, "Like New", listOf(R.drawable.elden_ring), null, "Active", "2026-04-13", "Game Vault", "games@gametrade.com")
    )

    val allListings = (demoListings + listings)
        .filter { it.status.equals("Active", ignoreCase = true) }
        .distinctBy { it.id }

    val filteredListings = allListings
        .filter { (selectedCategory == "All" || it.category == selectedCategory) && (keyword.isBlank() || it.title.contains(keyword, ignoreCase = true)) }
        .let { matchedListings ->
            when (selectedSort) {
                "Price: Low to High" -> matchedListings.sortedBy { it.price }
                "Price: High to Low" -> matchedListings.sortedByDescending { it.price }
                else -> matchedListings.sortedByDescending { it.createdAt }
            }
        }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    BrandBackground(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Search Listings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = keyword,
                onValueChange = { keyword = it },
                label = { Text("Keyword") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = selectedCategory,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
                trailingIcon = {
                    IconButton(onClick = { categoryExpanded = !categoryExpanded }) {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select category")
                    }
                }
            )

            DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category) },
                        onClick = {
                            selectedCategory = category
                            categoryExpanded = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = selectedSort,
                onValueChange = {},
                readOnly = true,
                label = { Text("Sort By") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
                trailingIcon = {
                    IconButton(onClick = { sortExpanded = !sortExpanded }) {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select sort option")
                    }
                }
            )

            DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                sortOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedSort = option
                            sortExpanded = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { searchTriggered = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Search")
                }

                Spacer(modifier = Modifier.width(8.dp))

                TextButton(onClick = onBack) {
                    Text("Back", color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (searchTriggered && filteredListings.isEmpty()) {
                Text(
                    text = "No listings found",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    filteredListings.forEach { listing ->
                        Card(
                            modifier = Modifier
                                .width(160.dp)
                                .clickable { onOpenListing(listing) },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                when {
                                    !listing.sellerPhotoUri.isNullOrBlank() -> {
                                        AsyncImage(
                                            model = listing.sellerPhotoUri,
                                            contentDescription = listing.title,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(110.dp),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    listing.photos.isNotEmpty() -> {
                                        Image(
                                            painter = painterResource(id = listing.photos.first()),
                                            contentDescription = listing.title,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(110.dp),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    else -> {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(110.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "No Image",
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = listing.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = listing.category,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = listing.sellerName,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "$${"%.2f".format(listing.price)}",
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = listing.condition,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
