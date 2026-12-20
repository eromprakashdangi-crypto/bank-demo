package com.dev.bankdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dev.bankdemo.ui.BalanceCard
import com.dev.bankdemo.ui.theme.BankDemoTheme
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BankDemoTheme {
                var showDashboard by remember { mutableStateOf(false) }
                // Simulates the Room cache persisting across screens
                var cachedBalance by remember { mutableStateOf("₹1,24,500.00") }
                var lastUpdated by remember { mutableStateOf("Loaded from cache") }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (!showDashboard) {
                        WelcomeScreen(
                            modifier = Modifier.padding(innerPadding),
                            onOpenDashboard = { showDashboard = true }
                        )
                    } else {
                        DashboardScreen(
                            modifier = Modifier.padding(innerPadding),
                            initialBalance = cachedBalance,
                            initialLastUpdated = lastUpdated,
                            onBalanceUpdated = { balance, timestamp ->
                                cachedBalance = balance
                                lastUpdated = timestamp
                            },
                            onBack = { showDashboard = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    onOpenDashboard: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to BankDemo",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onOpenDashboard) {
            Text("Go to Dashboard")
        }
    }
}

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    initialBalance: String,
    initialLastUpdated: String,
    onBalanceUpdated: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var balanceText by remember { mutableStateOf(initialBalance) }
    var lastUpdated by remember { mutableStateOf(initialLastUpdated) }
    var isRefreshing by remember { mutableStateOf(true) }

    // Shows cached balance immediately, then refreshes in the background
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            delay(1500L)
            val amount = Random.nextDouble(50000.0, 250000.0)
            val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            val freshBalance = formatter.format(amount)
            val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())
            val updatedLabel = "Last updated at: ${timeFormatter.format(Date())}"
            balanceText = freshBalance
            lastUpdated = updatedLabel
            onBalanceUpdated(freshBalance, updatedLabel)
            isRefreshing = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Back")
            }
        }

        BalanceCard(
            title = "Savings Account",
            balanceText = balanceText,
            lastUpdated = lastUpdated,
            isRefreshing = isRefreshing,
            onRefresh = { isRefreshing = true }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    BankDemoTheme {
        BalanceCard(
            title = "Savings Account",
            balanceText = "₹1,24,500.00",
            lastUpdated = "Last updated at: 4:45 AM",
            isRefreshing = false
        )
    }
}