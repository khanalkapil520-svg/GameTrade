package com.example.myfirstapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myfirstapp.model.Listing

@Composable
fun MyListingsScreen(
    listings: List<Listing>,
    onAddListing: () -> Unit,
    onEditListing: (Listing) -> Unit,
    onDeleteListing: (Listing) -> Unit,
    onBack: () -> Unit
) {
    BrandBackground(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("My Listings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))

            if (listings.isEmpty()) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No listings yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    ListingActionButton("Add First Listing", onAddListing)
                }
            } else {
                ListingActionButton("Add New Listing", onAddListing)
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listings) { listing ->
                        SellerListingCard(listing = listing, onEdit = { onEditListing(listing) }, onDelete = { onDeleteListing(listing) })
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun SellerListingCard(
    listing: Listing,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            when {
                !listing.sellerPhotoUri.isNullOrBlank() -> {
                    AsyncImage(model = listing.sellerPhotoUri, contentDescription = listing.title, modifier = Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Crop)
                    Spacer(modifier = Modifier.height(10.dp))
                }
                listing.photos.isNotEmpty() -> {
                    Image(painter = painterResource(id = listing.photos.first()), contentDescription = listing.title, modifier = Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Crop)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Text(listing.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Category: ${listing.category}", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Text("Price: $${listing.price}", color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            Text("Condition: ${listing.condition}", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Text("Status: ${listing.status}", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(12.dp))
            ListingActionButton("Edit", onEdit)
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
            ) {
                Text("Delete")
            }
        }
    }
}

@Composable
private fun ListingActionButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
    ) {
        Text(text)
    }
}