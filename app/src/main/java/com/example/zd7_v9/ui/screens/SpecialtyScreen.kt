package com.example.zd7_v9.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zd7_v9.ui.viewmodel.ManagementViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecialtyScreen(
    universityId: Long,
    onBack: () -> Unit,
    viewModel: ManagementViewModel = viewModel()
) {
    val allSpecialties by viewModel.specialties.collectAsState()
    val budgetCounts by viewModel.budgetCounts.collectAsState()

    // Фильтруем специальности по ID университета
    val specialties = allSpecialties.filter { it.universityId == universityId }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Специальности ВУЗа",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (specialties.isEmpty()) {
            Text("Специальностей пока нет. (ID вуза: $universityId)", color = MaterialTheme.colorScheme.secondary)
        } else {
            LazyColumn {
                items(specialties) { spec ->
                    val currentBudget = budgetCounts[spec.id] ?: 0
                    val maxBudget = spec.budgetPlaces

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(spec.name, fontWeight = FontWeight.Bold)
                                Text("Мест на бюджете: $currentBudget / $maxBudget")
                            }
                            if (currentBudget >= maxBudget) {
                                Text("МЕСТ НЕТ", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад")
        }
    }
}