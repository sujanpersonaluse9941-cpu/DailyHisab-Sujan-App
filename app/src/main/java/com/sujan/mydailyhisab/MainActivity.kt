
package com.sujan.mydailyhisab

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF102544)
private val Gold = Color(0xFFE0B44C)
private val Green = Color(0xFF16865B)
private val Red = Color(0xFFC74747)

data class HisabItem(
    val type: String,
    val amount: Double,
    val category: String,
    val payment: String,
    val date: String,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HisabApp()
        }
    }
}

private fun loadItems(context: Context): List<HisabItem> {
    val result = mutableListOf<HisabItem>()
    try {
        val data = context.getSharedPreferences("hisab", Context.MODE_PRIVATE)
            .getString("items", "[]") ?: "[]"
        val array = JSONArray(data)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                HisabItem(
                    obj.getString("type"),
                    obj.getDouble("amount"),
                    obj.getString("category"),
                    obj.getString("payment"),
                    obj.getString("date"),
                    obj.getString("description")
                )
            )
        }
    } catch (_: Exception) {
    }
    return result
}

private fun saveItems(context: Context, items: List<HisabItem>) {
    val array = JSONArray()
    items.forEach {
        val obj = JSONObject()
        obj.put("type", it.type)
        obj.put("amount", it.amount)
        obj.put("category", it.category)
        obj.put("payment", it.payment)
        obj.put("date", it.date)
        obj.put("description", it.description)
        array.put(obj)
    }
    context.getSharedPreferences("hisab", Context.MODE_PRIVATE)
        .edit().putString("items", array.toString()).apply()
}

@Composable
fun HisabApp() {
    val context = LocalContext.current
    val transactions = remember {
        mutableStateListOf<HisabItem>().apply {
            addAll(loadItems(context))
        }
    }

    var showDialog by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf("Income") }
    var bengali by remember { mutableStateOf(true) }

    val income = transactions.filter { it.type == "Income" }.sumOf { it.amount }
    val expense = transactions.filter { it.type == "Expense" }.sumOf { it.amount }
    val balance = income - expense

    val title = if (bengali) "আমার দৈনিক হিসাব" else "My Daily Hisab"

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Navy,
            secondary = Gold,
            background = Color(0xFFF4F6FA)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F6FA))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (bengali) "স্বাগতম, Sujan Sarker" else "Welcome, Sujan Sarker",
                        color = Gold,
                        fontSize = 14.sp
                    )
                }
                TextButton(onClick = { bengali = !bengali }) {
                    Text(if (bengali) "English" else "বাংলা", color = Color.White)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    if (bengali) "আপনার মোট ব্যালেন্স" else "Your Total Balance",
                    color = Navy,
                    fontSize = 16.sp
                )
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Navy),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Text("₹ ${"%.2f".format(balance)}", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (bengali) "বর্তমান ব্যালেন্স" else "Current Balance",
                            color = Gold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryCard(
                        if (bengali) "মোট আয়" else "Income",
                        income,
                        Green,
                        Modifier.weight(1f)
                    )
                    SummaryCard(
                        if (bengali) "মোট খরচ" else "Expense",
                        expense,
                        Red,
                        Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    if (bengali) "নতুন হিসাব যোগ করুন" else "Add New Transaction",
                    color = Navy,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            selectedType = "Income"
                            showDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Green)
                    ) {
                        Text(if (bengali) "+ আয় যোগ" else "+ Add Income")
                    }
                    Button(
                        onClick = {
                            selectedType = "Expense"
                            showDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Red)
                    ) {
                        Text(if (bengali) "- খরচ যোগ" else "- Add Expense")
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    if (bengali) "লেনদেনের তালিকা" else "Transaction History",
                    color = Navy,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                if (transactions.isEmpty()) {
                    Text(
                        if (bengali) "এখনও কোনো হিসাব যোগ করা হয়নি" else "No transactions yet",
                        modifier = Modifier.padding(vertical = 20.dp),
                        color = Color.Gray
                    )
                } else {
                    transactions.reversed().forEach { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.category, color = Navy, fontWeight = FontWeight.Bold)
                                    Text(item.description, color = Color.DarkGray, fontSize = 13.sp)
                                    Text("${item.date} • ${item.payment}", color = Color.Gray, fontSize = 11.sp)
                                }
                                Text(
                                    (if (item.type == "Income") "+" else "-") +
                                        " ₹${"%.2f".format(item.amount)}",
                                    color = if (item.type == "Income") Green else Red,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    if (bengali) "My Daily Hisab • Sujan Sarker" else "My Daily Hisab • Sujan Sarker",
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }

        if (showDialog) {
            TransactionDialog(
                type = selectedType,
                bengali = bengali,
                onDismiss = { showDialog = false },
                onSave = { item ->
                    transactions.add(item)
                    saveItems(context, transactions)
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun SummaryCard(
    label: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, color = color, fontWeight = FontWeight.Bold)
            Text(
                "₹ ${"%.2f".format(amount)}",
                color = Navy,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TransactionDialog(
    type: String,
    bengali: Boolean,
    onDismiss: () -> Unit,
    onSave: (HisabItem) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("Cash") }
    var date by remember {
        mutableStateOf(SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date()))
    }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (type == "Income") {
                    if (bengali) "আয়ের হিসাব" else "Add Income"
                } else {
                    if (bengali) "খরচের হিসাব" else "Add Expense"
                },
                color = Navy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(if (bengali) "টাকার পরিমাণ (₹)" else "Amount (₹)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(if (bengali) "ক্যাটাগরি" else "Category") },
                    singleLine = true,
                    placeholder = { Text(if (type == "Expense") "Food, Rent, Transport..." else "Salary, Business...") }
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text(if (bengali) "তারিখ" else "Date") },
                    singleLine = true
                )
                Text(
                    if (bengali) "পেমেন্ট পদ্ধতি" else "Payment Method",
                    color = Navy
                )
                var expanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick = { expanded = true }) {
                        Text(payment)
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        listOf("Cash", "UPI", "Google Pay", "PhonePe", "Paytm", "Bank Transfer", "Other").forEach {
                            DropdownMenuItem(
                                text = { Text(it) },
                                onClick = {
                                    payment = it
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (bengali) "বিবরণ / কারণ (আবশ্যক)" else "Description / Reason (Required)") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = amount.toDoubleOrNull()
                    if (value != null && value > 0 && category.isNotBlank() &&
                        date.isNotBlank() && description.isNotBlank()
                    ) {
                        onSave(
                            HisabItem(
                                type,
                                value,
                                category.trim(),
                                payment,
                                date.trim(),
                                description.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) {
                Text(if (bengali) "সেভ করুন" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (bengali) "বাতিল" else "Cancel")
            }
        }
    )
}
