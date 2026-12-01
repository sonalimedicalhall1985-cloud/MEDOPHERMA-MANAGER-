package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.OperationsRepository
import com.example.data.PharmacyRepository
import com.example.data.local.PharmacyDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.security.KeystoreCryptoManager
import com.example.ui.billing.BillingScreen
import com.example.ui.billing.BillingViewModel
import com.example.ui.operations.OperationsViewModel
import com.example.ui.theme.SonaliMedicalTheme

class MainActivity : ComponentActivity() {
    private val pendingShortcutAction = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingShortcutAction.value = intent?.action

        val database = PharmacyDatabase.getInstance(applicationContext)
        val cryptoManager = KeystoreCryptoManager()
        val pharmacyRepository = PharmacyRepository(database.pharmacyDao(), cryptoManager)
        val operationsRepository = OperationsRepository(database.operationsDao())
        val preferencesRepository = AppPreferencesRepository(applicationContext)

        enableEdgeToEdge()

        setContent {
            val viewModel: BillingViewModel = viewModel(
                factory = BillingViewModel.Factory(pharmacyRepository, preferencesRepository),
            )
            val operationsViewModel: OperationsViewModel = viewModel(
                factory = OperationsViewModel.Factory(
                    operationsRepository = operationsRepository,
                    pharmacyRepository = pharmacyRepository,
                    preferencesRepository = preferencesRepository,
                ),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (uiState.isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = if (uiState.isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                )
            }

            SonaliMedicalTheme(
                darkTheme = uiState.isDarkTheme,
                layoutTheme = uiState.layoutTheme,
            ) {
                BillingScreen(
                    viewModel = viewModel,
                    operationsViewModel = operationsViewModel,
                    shortcutAction = pendingShortcutAction.value,
                    onShortcutActionConsumed = { pendingShortcutAction.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingShortcutAction.value = intent.action
    }
}
