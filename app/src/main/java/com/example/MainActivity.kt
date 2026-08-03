package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AnesthesiaViewModel
import com.example.ui.screens.AirTrappingSimulatorScreen
import com.example.ui.screens.AuditLogScreen
import com.example.ui.screens.DosingCalculatorScreen
import com.example.ui.screens.KnowledgeRagScreen
import com.example.ui.screens.OrchestratorScreen
import com.example.ui.screens.TivaTciScreen
import com.example.ui.theme.AnesthesiaAssistantTheme

data class NavTabItem(
    val title: String,
    val icon: ImageVector,
    val index: Int
)

class MainActivity : ComponentActivity() {

    private val viewModel: AnesthesiaViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AnesthesiaAssistantTheme(darkTheme = true) {
                val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()

                val navItems = listOf(
                    NavTabItem("Asistent", Icons.Default.AutoAwesome, 0),
                    NavTabItem("Dávkování", Icons.Default.Calculate, 1),
                    NavTabItem("Air Trapping", Icons.Default.Air, 2),
                    NavTabItem("TIVA / TCI", Icons.Default.Vaccines, 3),
                    NavTabItem("RAG Zdroje", Icons.Default.Book, 4),
                    NavTabItem("Audit Log", Icons.Default.History, 5)
                )

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Anesthesia Assistant",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp
                        ) {
                            navItems.forEach { item ->
                                NavigationBarItem(
                                    selected = selectedTab == item.index,
                                    onClick = { viewModel.setSelectedTab(item.index) },
                                    icon = { Icon(item.icon, contentDescription = item.title) },
                                    label = { Text(item.title, fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (selectedTab) {
                            0 -> OrchestratorScreen(viewModel = viewModel)
                            1 -> DosingCalculatorScreen(viewModel = viewModel)
                            2 -> AirTrappingSimulatorScreen(viewModel = viewModel)
                            3 -> TivaTciScreen(viewModel = viewModel)
                            4 -> KnowledgeRagScreen(viewModel = viewModel)
                            5 -> AuditLogScreen(viewModel = viewModel)
                            else -> OrchestratorScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
