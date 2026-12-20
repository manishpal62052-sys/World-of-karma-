package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ProFeature
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProFeatureScreen(viewModel: GameViewModel) {
    val walletRupees by viewModel.walletRupees.collectAsState()
    val proFeatures by viewModel.proFeatures.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var selectedFeatureForCheckout by remember { mutableStateOf<ProFeature?>(null) }
    var upiIdInput by remember { mutableStateOf("user@oksbi") }
    var isProcessingPayment by remember { mutableStateOf(false) }
    var paymentSuccessMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2E1065), Color(0xFF1E1B4B), Color(0xFF0F172A))
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "💎 VIP PRO FEATURE STORE (UPI/RAZORPAY) 💎",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFDE047)
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Wallet: ₹${String.format("%.2f", walletRupees)}",
                style = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFF38BDF8))
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (paymentSuccessMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF065F46))
                ) {
                    Text(
                        text = paymentSuccessMessage!!,
                        modifier = Modifier.padding(12.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(proFeatures) { feature ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (feature.isPurchased) Color(0xFF065F46) else Color(0xFF1E293B)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(text = feature.icon, fontSize = 32.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = feature.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                        Text(
                                            text = "Price: ₹${feature.price}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }

                                if (feature.isPurchased) {
                                    Button(
                                        onClick = {},
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Unlocked ✓", fontSize = 12.sp)
                                    }
                                } else {
                                    Button(
                                        onClick = { selectedFeatureForCheckout = feature },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE94560)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Pay ₹${feature.price} (UPI)", fontSize = 12.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = feature.description,
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.returnToOutside() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Return to Lobby", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // UPI / Razorpay Checkout Dialog
    if (selectedFeatureForCheckout != null) {
        val feature = selectedFeatureForCheckout!!
        AlertDialog(
            onDismissRequest = { if (!isProcessingPayment) selectedFeatureForCheckout = null },
            title = { Text("Secure UPI / Razorpay Checkout") },
            text = {
                Column {
                    Text("Item: ${feature.title}")
                    Text("Amount to Pay: ₹${feature.price}", fontWeight = FontWeight.Bold, color = Color(0xFFE94560))
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = upiIdInput,
                        onValueChange = { upiIdInput = it },
                        label = { Text("Enter UPI ID (e.g. user@oksbi)") },
                        singleLine = true
                    )
                    if (isProcessingPayment) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Processing secure payment with bank...", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isProcessingPayment = true
                        coroutineScope.launch {
                            delay(2000)
                            viewModel.purchaseProFeature(feature.id)
                            isProcessingPayment = false
                            selectedFeatureForCheckout = null
                            paymentSuccessMessage = "🎉 Payment Successful via UPI! Unlocked: ${feature.title}"
                        }
                    },
                    enabled = !isProcessingPayment
                ) {
                    Text(if (isProcessingPayment) "Processing..." else "Pay ₹${feature.price} Now")
                }
            },
            dismissButton = {
                if (!isProcessingPayment) {
                    TextButton(onClick = { selectedFeatureForCheckout = null }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }
}
