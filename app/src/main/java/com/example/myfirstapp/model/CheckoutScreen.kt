package com.example.myfirstapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myfirstapp.model.CartItem
import com.example.myfirstapp.model.ShippingInfo

@Composable
fun CheckoutScreen(
    cartItems: List<CartItem>,
    onPlaceOrder: (ShippingInfo, String) -> Unit,
    onBack: () -> Unit = {}
) {
    var fullName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var zipCode by remember { mutableStateOf("") }
    val paymentMethods = listOf("Credit Card", "PayPal", "Apple Pay")
    var selectedPaymentMethod by remember { mutableStateOf("Credit Card") }
    var paymentMenuExpanded by remember { mutableStateOf(false) }
    var cardholderName by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        cursorColor = MaterialTheme.colorScheme.primary
    )
    val total = cartItems.sumOf { it.listing.price * it.quantity }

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
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Checkout", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Shipping Information", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(fullName, { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(address, { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(city, { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(state, { state = it }, label = { Text("State") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(zipCode, { zipCode = it }, label = { Text("ZIP Code") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)

            Spacer(modifier = Modifier.height(18.dp))
            Text("Payment Method", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedPaymentMethod,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Payment Method") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    trailingIcon = {
                        IconButton(onClick = { paymentMenuExpanded = !paymentMenuExpanded }) {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select payment method")
                        }
                    }
                )
                DropdownMenu(expanded = paymentMenuExpanded, onDismissRequest = { paymentMenuExpanded = false }) {
                    paymentMethods.forEach { method ->
                        DropdownMenuItem(text = { Text(method) }, onClick = {
                            selectedPaymentMethod = method
                            paymentMenuExpanded = false
                        })
                    }
                }
            }

            if (selectedPaymentMethod == "Credit Card") {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Card Details", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(cardholderName, { cardholderName = it }, label = { Text("Cardholder Name") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(cardNumber, { cardNumber = it }, label = { Text("Card Number") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors, visualTransformation = PasswordVisualTransformation())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(expiryDate, { expiryDate = it }, label = { Text("Expiry Date (MM/YY)") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(cvv, { cvv = it }, label = { Text("CVV") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors, visualTransformation = PasswordVisualTransformation())
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text("Order Summary", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    cartItems.forEach { item ->
                        Text("${item.listing.title} x${item.quantity} - $${"%.2f".format(item.listing.price * item.quantity)}", color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Total: $${"%.2f".format(total)}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                }
            }

            if (errorMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(errorMessage, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    if (fullName.isBlank() || address.isBlank() || city.isBlank() || state.isBlank() || zipCode.isBlank()) {
                        errorMessage = "Please fill in all shipping information."
                        return@Button
                    }
                    if (selectedPaymentMethod == "Credit Card" && (cardholderName.isBlank() || cardNumber.isBlank() || expiryDate.isBlank() || cvv.isBlank())) {
                        errorMessage = "Please fill in all credit card details."
                        return@Button
                    }
                    errorMessage = ""
                    onPlaceOrder(ShippingInfo(fullName, address, city, state, zipCode), selectedPaymentMethod)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) {
                Text("Place Order")
            }

            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
