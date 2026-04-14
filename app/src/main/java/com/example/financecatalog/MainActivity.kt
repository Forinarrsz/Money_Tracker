package com.example.financecatalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FinanceTrackerApp()
                }
            }
        }
    }
}

data class Transaction(
    val amount: String,
    val category: String,
    val isIncome: Boolean
)

@Composable
fun FinanceTrackerApp() {

    val transactions = remember { mutableStateListOf<Transaction>() }

    var amountInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("") }

    var isError by remember { mutableStateOf(false) }

    val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
    val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
    val balance = totalIncome - totalExpense

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Мой Кошелек",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = amountInput,
            onValueChange = {
                amountInput = it
                isError = false
            },
            label = { Text("Сумма") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            isError = isError,
            supportingText = {
                if (isError) {
                    Text(text = "Введите корректное число", color = MaterialTheme.colorScheme.error)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = categoryInput,
            onValueChange = { categoryInput = it },
            label = { Text("Категория (напр. Еда)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val amount = amountInput.toDoubleOrNull()
                    if (amount != null && amount > 0) {
                        transactions.add(0, Transaction(amountInput, categoryInput, true))
                        amountInput = ""; categoryInput = ""; isError = false
                    } else {
                        isError = true
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Text("Доход")
            }

            Button(
                onClick = {
                    val amount = amountInput.toDoubleOrNull()
                    if (amount != null && amount > 0) {
                        transactions.add(0, Transaction(amountInput, categoryInput, false))
                        amountInput = ""; categoryInput = ""; isError = false
                    } else {
                        isError = true
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
            ) {
                Text("Расход")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "История операций",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(transactions) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = item.category.ifEmpty { "Без категории" },
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = if (item.isIncome) "Пополнение" else "Трата",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        Text(
                            text = "${if (item.isIncome) "+" else "-"} ${item.amount} ₽",
                            color = if (item.isIncome) Color(0xFF388E3C) else Color(0xFFD32F2F),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatItem("Доходы", "$totalIncome", Color(0xFF388E3C))
                StatItem("Расходы", "$totalExpense", Color(0xFFD32F2F))
                StatItem("Итого", "$balance", if (balance >= 0) Color.Black else Color(0xFFD32F2F))
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = "$value ₽",
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
    }
}
//complete