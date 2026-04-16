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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionclick.model.Address
import com.example.fashionclick.ui.theme.PrimaryPink
import com.example.fashionclick.ui.theme.SurfaceLight
import com.example.fashionclick.ui.theme.TextPrimaryLight
import com.example.fashionclick.ui.theme.TextSecondaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressScreen(
    addresses: List<Address>,
    onBack: () -> Unit,
    onAddAddress: (Address) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onSetDefault: (String) -> Unit
) {
    var showAddSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Saved Addresses", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                        Text("${addresses.size} saved", fontSize = 12.sp, color = TextSecondaryLight)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Add Address", fontWeight = FontWeight.Bold) },
                containerColor = PrimaryPink,
                contentColor = Color.White
            )
        }
    ) { padding ->
        if (addresses.isEmpty()) {
            Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.LocationOn, null, modifier = Modifier.size(80.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No saved addresses", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Add a delivery address to get started", fontSize = 14.sp, color = TextSecondaryLight)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize().background(SurfaceLight),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(addresses, key = { it.id }) { address ->
                    AddressCard(
                        address = address,
                        onSetDefault = { onSetDefault(address.id) },
                        onDelete = { onDeleteAddress(address.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        // Add Address Bottom Sheet
        if (showAddSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddSheet = false },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                AddAddressForm(
                    onSave = { newAddress ->
                        onAddAddress(newAddress)
                        showAddSheet = false
                    },
                    onCancel = { showAddSheet = false },
                    isFirstAddress = addresses.isEmpty()  // auto-default when no addresses yet
                )
            }
        }
    }
}

@Composable
fun AddressCard(
    address: Address,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit
) {
    val typeIcon = when (address.type) {
        "Work" -> Icons.Outlined.Business
        "Other" -> Icons.Outlined.Place
        else -> Icons.Outlined.Home
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = if (address.isDefault) 4.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (address.isDefault) Modifier.border(1.5.dp, PrimaryPink, RoundedCornerShape(16.dp))
                else Modifier
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(PrimaryPink.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(typeIcon, null, tint = PrimaryPink, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(address.fullName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                        if (address.isDefault) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(PrimaryPink, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) { Text("Default", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Text(address.type, fontSize = 11.sp, color = TextSecondaryLight)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF0F0F0))
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                buildString {
                    append(address.addressLine1)
                    if (address.addressLine2.isNotBlank()) append(", ${address.addressLine2}")
                    append("\n${address.city}, ${address.state} - ${address.pincode}")
                },
                fontSize = 13.sp, color = TextPrimaryLight, lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("📞 ${address.phone}", fontSize = 12.sp, color = TextSecondaryLight)

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!address.isDefault) {
                    OutlinedButton(
                        onClick = onSetDefault,
                        modifier = Modifier.weight(1f).height(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(PrimaryPink)
                        )
                    ) { Text("Set Default", fontSize = 12.sp, color = PrimaryPink) }
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFF44336))
                    )
                ) {
                    Icon(Icons.Default.Delete, null, tint = Color(0xFFF44336), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", fontSize = 12.sp, color = Color(0xFFF44336))
                }
            }
        }
    }
}

@Composable
fun AddAddressForm(
    onSave: (Address) -> Unit,
    onCancel: () -> Unit,
    isFirstAddress: Boolean = false  // auto-default when no addresses exist
) {
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var line1 by remember { mutableStateOf("") }
    var line2 by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Home") }
    // Auto-default if this is the first address
    var isDefault by remember { mutableStateOf(isFirstAddress) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 40.dp)
    ) {
        Text("Add New Address", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimaryLight)
        Spacer(modifier = Modifier.height(16.dp))

        // Type selector
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Home", "Work", "Other").forEach { t ->
                FilterChip(
                    selected = type == t,
                    onClick = { type = t },
                    label = { Text(t) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryPink,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        AddressTextField("Full Name", fullName) { fullName = it }
        AddressTextField("Phone Number", phone, KeyboardType.Phone) { phone = it }
        AddressTextField("Address Line 1", line1) { line1 = it }
        AddressTextField("Address Line 2 (Optional)", line2) { line2 = it }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) { AddressTextField("City", city) { city = it } }
            Box(modifier = Modifier.weight(1f)) { AddressTextField("State", state) { state = it } }
        }
        AddressTextField("Pincode", pincode, KeyboardType.Number) { pincode = it }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(enabled = !isFirstAddress) { isDefault = !isDefault }
        ) {
            Checkbox(
                checked = isDefault,
                onCheckedChange = { if (!isFirstAddress) isDefault = it },
                colors = CheckboxDefaults.colors(checkedColor = PrimaryPink),
                enabled = !isFirstAddress
            )
            Column {
                Text("Set as default address", fontSize = 14.sp, color = TextPrimaryLight)
                if (isFirstAddress) {
                    Text("(Auto-set as default — first address)", fontSize = 11.sp, color = TextSecondaryLight)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (fullName.isNotBlank() && line1.isNotBlank() && city.isNotBlank() && pincode.isNotBlank()) {
                    onSave(Address(fullName = fullName, phone = phone, addressLine1 = line1,
                        addressLine2 = line2, city = city, state = state,
                        pincode = pincode, type = type, isDefault = isDefault))
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Save Address", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}

@Composable
fun AddressTextField(label: String, value: String, keyboardType: KeyboardType = KeyboardType.Text, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPink, unfocusedBorderColor = Color.LightGray.copy(0.5f))
    )
}
