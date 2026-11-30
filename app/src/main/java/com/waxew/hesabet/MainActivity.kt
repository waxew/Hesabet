package com.waxew.hesabet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider
import com.waxew.hesabet.ui.accounts.AccountManagementViewModel
import com.waxew.hesabet.ui.home.HomeScreen
import com.waxew.hesabet.ui.home.HomeViewModel
import com.waxew.hesabet.ui.ledger.LedgerViewModel
import com.waxew.hesabet.ui.obligations.ObligationViewModel
import com.waxew.hesabet.ui.parties.PartyViewModel
import com.waxew.hesabet.ui.reports.FinancialReportsViewModel
import com.waxew.hesabet.ui.theme.HesabetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as HesabetApplication
        val bookViewModel = ViewModelProvider(
            this,
            HomeViewModel.Factory(app.bookRepository)
        )[HomeViewModel::class.java]
        val ledgerViewModel = ViewModelProvider(
            this,
            LedgerViewModel.Factory(app.ledgerRepository)
        )[LedgerViewModel::class.java]
        val partyViewModel = ViewModelProvider(
            this,
            PartyViewModel.Factory(app.partyRepository)
        )[PartyViewModel::class.java]
        val obligationViewModel = ViewModelProvider(
            this,
            ObligationViewModel.Factory(app.obligationRepository)
        )[ObligationViewModel::class.java]
        val financialReportsViewModel = ViewModelProvider(
            this,
            FinancialReportsViewModel.Factory(app.financialReportRepository)
        )[FinancialReportsViewModel::class.java]
        val accountManagementViewModel = ViewModelProvider(
            this,
            AccountManagementViewModel.Factory(app.accountManagementRepository)
        )[AccountManagementViewModel::class.java]

        setContent {
            HesabetTheme {
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    HomeScreen(
                        bookViewModel = bookViewModel,
                        ledgerViewModel = ledgerViewModel,
                        partyViewModel = partyViewModel,
                        obligationViewModel = obligationViewModel,
                        financialReportsViewModel = financialReportsViewModel,
                        accountManagementViewModel = accountManagementViewModel
                    )
                }
            }
        }
    }
}
