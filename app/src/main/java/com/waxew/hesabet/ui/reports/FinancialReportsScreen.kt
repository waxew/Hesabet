package com.waxew.hesabet.ui.reports

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waxew.hesabet.data.local.AccountBalanceRow
import com.waxew.hesabet.data.local.AccountStatementRow
import com.waxew.hesabet.data.local.BookEntity
import com.waxew.hesabet.data.local.IncomeExpenseRow
import com.waxew.hesabet.data.local.PartySummaryRow
import com.waxew.hesabet.data.local.TrialBalanceRow
import com.waxew.hesabet.domain.model.AccountStatementCalculator
import com.waxew.hesabet.ui.theme.HesabetGreen
import com.waxew.hesabet.ui.theme.HesabetGreenDark
import com.waxew.hesabet.ui.theme.HesabetMint
import com.waxew.hesabet.ui.theme.HesabetOrange
import com.waxew.hesabet.ui.theme.HesabetRed
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun FinancialReportsScreen(
    book: BookEntity?,
    accounts: List<AccountBalanceRow>,
    parties: List<PartySummaryRow>,
    viewModel: FinancialReportsViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }

    LaunchedEffect(book?.bookId, accounts.firstOrNull()?.accountId) {
        book?.let {
            val defaultAccount = accounts.firstOrNull { account ->
                account.code in setOf("1001", "1002", "1003")
            }?.accountId ?: accounts.firstOrNull()?.accountId
            viewModel.selectBook(it.bookId, defaultAccount)
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                "گزارش‌های مالی",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = HesabetGreenDark
            )
            Text(
                book?.name ?: "دفتر انتخاب نشده",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            FinancialReportTab.entries.forEach { tab ->
                FilterChip(
                    selected = state.activeTab == tab,
                    onClick = { viewModel.selectTab(tab) },
                    label = { Text(tab.title) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateFilterButton(
                label = "از تاریخ",
                dateMillis = state.fromDateUtcMillis,
                modifier = Modifier.weight(1f),
                onClick = { showFromPicker = true }
            )
            DateFilterButton(
                label = "تا تاریخ",
                dateMillis = state.toDateUtcMillis,
                modifier = Modifier.weight(1f),
                onClick = { showToPicker = true }
            )
        }

        PartyFilter(
            parties = parties,
            selectedPartyId = state.selectedPartyId,
            onSelect = viewModel::selectParty
        )

        if (state.activeTab == FinancialReportTab.ACCOUNT_STATEMENT) {
            AccountFilter(
                accounts = accounts,
                selectedAccountId = state.selectedAccountId,
                onSelect = viewModel::selectAccount
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val payload = buildExportPayload(state, book, accounts, parties)
                    scope.launch {
                        runCatching {
                            FinancialReportExporter.exportAndShare(
                                context,
                                payload,
                                ReportExportFormat.CSV
                            )
                        }
                    }
                },
                enabled = book != null && !state.isLoading
            ) { Text("خروجی CSV / Excel") }
            OutlinedButton(
                onClick = {
                    val payload = buildExportPayload(state, book, accounts, parties)
                    scope.launch {
                        runCatching {
                            FinancialReportExporter.exportAndShare(
                                context,
                                payload,
                                ReportExportFormat.PDF
                            )
                        }
                    }
                },
                enabled = book != null && !state.isLoading
            ) { Text("خروجی PDF") }
        }

        when {
            book == null -> ReportEmptyState("ابتدا یک دفتر انتخاب کن", "گزارش‌ها برای دفتر فعال محاسبه می‌شوند.")
            state.isLoading -> Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = HesabetGreen)
            }
            else -> when (state.activeTab) {
                FinancialReportTab.TRIAL_BALANCE -> TrialBalanceContent(
                    rows = state.trialBalance,
                    moneyUnit = book.baseMoneyUnit,
                    modifier = Modifier.weight(1f)
                )
                FinancialReportTab.INCOME_EXPENSE -> IncomeExpenseContent(
                    rows = state.incomeExpense,
                    moneyUnit = book.baseMoneyUnit,
                    modifier = Modifier.weight(1f)
                )
                FinancialReportTab.ACCOUNT_STATEMENT -> AccountStatementContent(
                    accounts = accounts,
                    selectedAccountId = state.selectedAccountId,
                    openingBalanceDebitMinusCredit = state.openingBalanceDebitMinusCredit,
                    entries = state.statement,
                    moneyUnit = book.baseMoneyUnit,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showFromPicker) {
        ReportDatePickerDialog(
            initialDateMillis = state.fromDateUtcMillis,
            onDismiss = { showFromPicker = false },
            onConfirm = { selected ->
                viewModel.setDateRange(selected, state.toDateUtcMillis)
                showFromPicker = false
            }
        )
    }
    if (showToPicker) {
        ReportDatePickerDialog(
            initialDateMillis = state.toDateUtcMillis,
            onDismiss = { showToPicker = false },
            onConfirm = { selected ->
                viewModel.setDateRange(state.fromDateUtcMillis, selected)
                showToPicker = false
            }
        )
    }
}

@Composable
private fun DateFilterButton(
    label: String,
    dateMillis: Long,
    modifier: Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(formatPersianDate(dateMillis), fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportDatePickerDialog(
    initialDateMillis: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { pickerState.selectedDateMillis?.let(onConfirm) },
                enabled = pickerState.selectedDateMillis != null
            ) { Text("تأیید") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    ) {
        DatePicker(state = pickerState)
    }
}

@Composable
private fun PartyFilter(
    parties: List<PartySummaryRow>,
    selectedPartyId: String?,
    onSelect: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = parties.firstOrNull { it.party.partyId == selectedPartyId }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("فیلتر طرف‌حساب", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    selected?.party?.displayName ?: "همه طرف‌حساب‌ها",
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("⌄")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("همه طرف‌حساب‌ها") },
                    onClick = {
                        onSelect(null)
                        expanded = false
                    }
                )
                parties.forEach { party ->
                    DropdownMenuItem(
                        text = { Text(party.party.displayName) },
                        onClick = {
                            onSelect(party.party.partyId)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountFilter(
    accounts: List<AccountBalanceRow>,
    selectedAccountId: String?,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = accounts.firstOrNull { it.accountId == selectedAccountId }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("حساب مورد گزارش", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = accounts.isNotEmpty()
            ) {
                Text(
                    selected?.name ?: "انتخاب حساب",
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("⌄")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                accounts.forEach { account ->
                    DropdownMenuItem(
                        text = { Text(account.code + " - " + account.name) },
                        onClick = {
                            onSelect(account.accountId)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrialBalanceContent(
    rows: List<TrialBalanceRow>,
    moneyUnit: String,
    modifier: Modifier
) {
    val totalDebit = rows.sumOf { it.debitBalance }
    val totalCredit = rows.sumOf { it.creditBalance }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportMetric("جمع بدهکار", totalDebit, moneyUnit, HesabetGreen, Modifier.weight(1f))
            ReportMetric("جمع بستانکار", totalCredit, moneyUnit, HesabetOrange, Modifier.weight(1f))
        }
        Surface(
            color = if (totalDebit == totalCredit) HesabetMint else Color(0xFFFFF0DC),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                if (totalDebit == totalCredit) "تراز برقرار است" else "اختلاف تراز: " + formatMoney(kotlin.math.abs(totalDebit - totalCredit), moneyUnit),
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                fontWeight = FontWeight.SemiBold,
                color = if (totalDebit == totalCredit) HesabetGreenDark else HesabetRed
            )
        }
        if (rows.isEmpty()) {
            ReportEmptyState("اطلاعاتی برای نمایش وجود ندارد", "با ثبت رویدادهای مالی، تراز آزمایشی شکل می‌گیرد.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(rows, key = { it.accountId }) { row ->
                    TrialBalanceCard(row, moneyUnit)
                }
            }
        }
    }
}

@Composable
private fun TrialBalanceCard(row: TrialBalanceRow, moneyUnit: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(row.code, color = HesabetGreenDark, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text(row.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text(accountTypeTitle(row.typeCode), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("بدهکار: " + formatMoney(row.debitBalance, moneyUnit), color = HesabetGreen, style = MaterialTheme.typography.bodySmall)
                Text("بستانکار: " + formatMoney(row.creditBalance, moneyUnit), color = HesabetOrange, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun IncomeExpenseContent(
    rows: List<IncomeExpenseRow>,
    moneyUnit: String,
    modifier: Modifier
) {
    val income = rows.filter { it.typeCode == "INCOME" }.sumOf { it.amount }
    val expense = rows.filter { it.typeCode == "EXPENSE" }.sumOf { it.amount }
    val net = income - expense
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportMetric("درآمد", income, moneyUnit, HesabetGreen, Modifier.weight(1f))
            ReportMetric("هزینه", expense, moneyUnit, HesabetRed, Modifier.weight(1f))
        }
        ReportMetric(
            if (net >= 0L) "مازاد دوره" else "کسری دوره",
            kotlin.math.abs(net),
            moneyUnit,
            if (net >= 0L) HesabetGreen else HesabetRed,
            Modifier.fillMaxWidth()
        )
        if (rows.isEmpty()) {
            ReportEmptyState("درآمد یا هزینه‌ای ثبت نشده", "برای بازه انتخاب‌شده اطلاعاتی وجود ندارد.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(rows, key = { it.accountId }) { row ->
                    IncomeExpenseCard(row, moneyUnit)
                }
            }
        }
    }
}

@Composable
private fun IncomeExpenseCard(row: IncomeExpenseRow, moneyUnit: String) {
    val isIncome = row.typeCode == "INCOME"
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(row.name, fontWeight = FontWeight.SemiBold)
                Text(
                    row.code + " • " + if (isIncome) "درآمد" else "هزینه",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                formatMoney(row.amount, moneyUnit),
                color = if (isIncome) HesabetGreen else HesabetRed,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AccountStatementContent(
    accounts: List<AccountBalanceRow>,
    selectedAccountId: String?,
    openingBalanceDebitMinusCredit: Long,
    entries: List<AccountStatementRow>,
    moneyUnit: String,
    modifier: Modifier
) {
    val account = accounts.firstOrNull { it.accountId == selectedAccountId }
    if (account == null) {
        ReportEmptyState("حسابی انتخاب نشده", "برای مشاهده گردش، یک حساب انتخاب کن.")
        return
    }
    val openingBalance = if (account.normalBalance == "CREDIT") {
        -openingBalanceDebitMinusCredit
    } else {
        openingBalanceDebitMinusCredit
    }
    val statementRows = AccountStatementCalculator.calculate(
        openingDebitMinusCredit = openingBalanceDebitMinusCredit,
        normalBalance = account.normalBalance,
        entries = entries
    )
    val closingBalance = statementRows.lastOrNull()?.runningBalance ?: openingBalance

    Column(modifier, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportMetric("مانده ابتدای دوره", openingBalance, moneyUnit, HesabetOrange, Modifier.weight(1f))
            ReportMetric("مانده پایان دوره", closingBalance, moneyUnit, HesabetGreen, Modifier.weight(1f))
        }
        if (entries.isEmpty()) {
            ReportEmptyState("گردشی در این بازه وجود ندارد", "مانده ابتدای دوره همچنان قابل مشاهده است.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(statementRows, key = { it.entry.entryId }) { row ->
                    Card(
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(row.entry.title, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        formatPersianDate(row.entry.occurredAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    formatMoney(row.runningBalance, moneyUnit),
                                    fontWeight = FontWeight.Bold,
                                    color = if (row.runningBalance >= 0L) HesabetGreen else HesabetRed
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("بدهکار: " + formatMoney(row.entry.debitAmount, moneyUnit), style = MaterialTheme.typography.labelSmall)
                                Text("بستانکار: " + formatMoney(row.entry.creditAmount, moneyUnit), style = MaterialTheme.typography.labelSmall)
                            }
                            if (row.entry.description.isNotBlank()) {
                                Text(row.entry.description, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMetric(
    title: String,
    amount: Long,
    moneyUnit: String,
    accent: Color,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f))
    ) {
        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatMoney(amount, moneyUnit), color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ReportEmptyState(title: String, subtitle: String) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 140.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("▤", fontSize = 30.sp, color = HesabetGreen)
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun buildExportPayload(
    state: FinancialReportsUiState,
    book: BookEntity?,
    accounts: List<AccountBalanceRow>,
    parties: List<PartySummaryRow>
): ReportExportPayload {
    val unit = if (book?.baseMoneyUnit == "RIAL") "ریال" else "تومان"
    val partyName = parties.firstOrNull { it.party.partyId == state.selectedPartyId }?.party?.displayName
        ?: "همه طرف‌حساب‌ها"
    val title = "حسابِت | " + (book?.name ?: "گزارش مالی") + " | " + state.activeTab.title
    return when (state.activeTab) {
        FinancialReportTab.TRIAL_BALANCE -> ReportExportPayload(
            title = title + " | " + partyName,
            headers = listOf("کد حساب", "عنوان حساب", "نوع حساب", "بدهکار (" + unit + ")", "بستانکار (" + unit + ")"),
            rows = state.trialBalance.map {
                listOf(it.code, it.name, accountTypeTitle(it.typeCode), it.debitBalance.toString(), it.creditBalance.toString())
            }
        )
        FinancialReportTab.INCOME_EXPENSE -> ReportExportPayload(
            title = title + " | " + partyName,
            headers = listOf("کد حساب", "عنوان حساب", "نوع", "مبلغ (" + unit + ")"),
            rows = state.incomeExpense.map {
                listOf(it.code, it.name, if (it.typeCode == "INCOME") "درآمد" else "هزینه", it.amount.toString())
            }
        )
        FinancialReportTab.ACCOUNT_STATEMENT -> {
            val account = accounts.firstOrNull { it.accountId == state.selectedAccountId }
            val opening = if (account?.normalBalance == "CREDIT") {
                -state.openingBalanceDebitMinusCredit
            } else {
                state.openingBalanceDebitMinusCredit
            }
            val calculated = AccountStatementCalculator.calculate(
                state.openingBalanceDebitMinusCredit,
                account?.normalBalance ?: "DEBIT",
                state.statement
            )
            val rows = mutableListOf(
                listOf("مانده ابتدای دوره", "", "", "", opening.toString())
            )
            calculated.forEach {
                rows += listOf(
                    formatPersianDate(it.entry.occurredAt),
                    it.entry.title,
                    it.entry.debitAmount.toString(),
                    it.entry.creditAmount.toString(),
                    it.runningBalance.toString()
                )
            }
            ReportExportPayload(
                title = title + " | " + (account?.name ?: "") + " | " + partyName,
                headers = listOf("تاریخ", "شرح", "بدهکار (" + unit + ")", "بستانکار (" + unit + ")", "مانده (" + unit + ")"),
                rows = rows
            )
        }
    }
}

private fun formatMoney(amount: Long, moneyUnit: String): String =
    NumberFormat.getIntegerInstance(Locale("fa", "IR")).format(amount) +
        " " + if (moneyUnit == "RIAL") "ریال" else "تومان"

private fun formatPersianDate(timestamp: Long): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM, Locale("fa", "IR")).format(Date(timestamp))

private fun accountTypeTitle(typeCode: String): String = when (typeCode) {
    "ASSET" -> "دارایی"
    "LIABILITY" -> "بدهی"
    "EQUITY" -> "سرمایه"
    "INCOME" -> "درآمد"
    "EXPENSE" -> "هزینه"
    else -> "سایر"
}
