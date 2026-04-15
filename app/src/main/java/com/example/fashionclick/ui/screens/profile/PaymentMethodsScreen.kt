package com.example.fashionclick.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionclick.model.PaymentMethod
import com.example.fashionclick.ui.theme.PrimaryPink
import com.example.fashionclick.ui.theme.SurfaceLight
import com.example.fashionclick.ui.theme.TextPrimaryLight
import com.example.fashionclick.ui.theme.TextSecondaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodsScreen(
    paymentMethods: List<PaymentMethod>,
    onBack: () -> Unit,
    onAddPaymentMethod: (PaymentMethod) -> Unit,
    onDeletePaymentMethod: (String) -> Unit
) {
    var showAddSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Saved Payments", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Add Card", fontWeight = FontWeight.Bold) },
                containerColor = PrimaryPink,
                contentColor = Color.White
            )
        }
    ) { padding ->
        if (paymentMethods.isEmpty()) {
            Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CreditCard, null, modifier = Modifier.size(80.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No saved payment methods", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Add a card for faster checkout", fontSize = 14.sp, color = TextSecondaryLight)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize().background(SurfaceLight),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(paymentMethods, key = { it.id }) { method ->
                    PaymentMethodCard(method = method, onDelete = { onDeletePaymentMethod(method.id) })
                }
            }
        }

        if (showAddSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddSheet = false },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                AddPaymentMethodForm(
                    onSave = { newMethod ->
                        onAddPaymentMethod(newMethod)
                        showAddSheet = false
                    }
                )
            }
        }
    }
}

@Composable
fun PaymentMethodCard(method: PaymentMethod, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(Color(0xFFF3F8FF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CreditCard, null, tint = PrimaryPink, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(method.cardType, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                    Text("xxxx xxxx xxxx ${method.cardNumberMasked}", fontSize = 13.sp, color = TextSecondaryLight)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFF44336))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF0F0F0))
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Name: ${method.cardHolderName}", fontSize = 12.sp, color = TextPrimaryLight)
                Text("Exp: ${method.expiryDate}", fontSize = 12.sp, color = TextPrimaryLight)
            }
        }
    }
}

@Composable
fun AddPaymentMethodForm(onSave: (PaymentMethod) -> Unit) {
    var cardHolderName by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 50.dp)
    ) {
        Text("Add New Card", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimaryLight)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = cardNumber, onValueChange = { if (it.length <= 16) cardNumber = it },
            label = { Text("Card Number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )
        OutlinedTextField(
            value = cardHolderName, onValueChange = { cardHolderName = it },
            label = { Text("Cardholder Name") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = expiryDate, onValueChange = { if (it.length <= 5) expiryDate = it },
                label = { Text("MM/YY") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.weight(1f).padding(bottom = 10.dp)
            )
            OutlinedTextField(
                value = cvv, onValueChange = { if (it.length <= 4) cvv = it },
                label = { Text("CVV") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).padding(bottom = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (cardNumber.length >= 12 && cardHolderName.isNotBlank() && expiryDate.isNotBlank()) {
                    val masked = cardNumber.takeLast(4)
                    val type = if (cardNumber.startsWith("4")) "Visa" else if (cardNumber.startsWith("5")) "MasterCard" else "RuPay"
                    onSave(PaymentMethod(cardHolderName = cardHolderName, cardNumberMasked = masked, expiryDate = expiryDate, cardType = type))
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Save Card", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}
