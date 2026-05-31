package com.kotlinlearning.bmi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                BmiScreen()
            }
        }
    }
}

@Composable
fun BmiScreen() {
    var heightText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<BmiResult?>(null) }

    fun calculate() {
        val heightCm = heightText.toDoubleOrNull()
        val weightKg = weightText.toDoubleOrNull()
        if (heightCm == null || weightKg == null || heightCm <= 0.0) {
            result = null
            return
        }
        val heightM = heightCm / 100.0
        val bmi = weightKg / (heightM * heightM)
        result = BmiResult(bmi = bmi, category = bmiCategory(bmi))
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("BMI 계산기", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("키 (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("몸무게 (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(onClick = { calculate() }, modifier = Modifier.fillMaxWidth()) {
                Text("계산하기")
            }

            result?.let { bmiResult ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "BMI: %.1f".format(bmiResult.bmi),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text("판정: ${bmiResult.category}")
                    }
                }
            }
        }
    }
}

data class BmiResult(val bmi: Double, val category: String)

fun bmiCategory(bmi: Double): String = when {
    bmi < 18.5 -> "저체중"
    bmi < 23.0 -> "정상"
    bmi < 25.0 -> "과체중"
    else -> "비만"
}
