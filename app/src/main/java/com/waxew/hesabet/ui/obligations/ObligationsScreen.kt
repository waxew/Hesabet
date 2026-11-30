package com.waxew.hesabet.ui.obligations

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waxew.hesabet.data.local.AccountBalanceRow
import com.waxew.hesabet.data.local.BookEntity
import com.waxew.hesabet.data.local.ObligationSummaryRow
import com.waxew.hesabet.data.local.PartySummaryRow
import com.waxew.hesabet.data.local.SettlementEntity
import com.waxew.hesabet.domain.model.ObligationDraft
import com.waxew.hesabet.domain.model.ObligationProgress
import com.waxew.hesabet.domain.model.ObligationType
import com.waxew.hesabet.domain.model.SettlementDraft
import com.waxew.hesabet.ui.theme.HesabetGreen
import com.waxew.hesabet.ui.theme.HesabetGreenDark
import com.waxew.hesabet.ui.theme.HesabetMint
import com.waxew.hesabet.ui.theme.HesabetOrange
import com.waxew.hesabet.ui.theme.HesabetRed
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

@Composable
fun ObligationsScreen(
    book: BookEntity?,
    parties: List<PartySummaryRow>,
    accounts: List<AccountBalanceRow>,
    viewModel: ObligationViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var filter by remember { mutableStateOf("ALL") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showSettlementDialog by remember { mutableStateOf(false) }
    var settlingObligationId by remember { mutableStateOf<String?>(null) }
    val selected = state.obligations.firstOrNull {
        it.obligation.obligationId == state.selectedObligationId
    }

    val settlingItem = state.obligations.firstOrNull {
        it.obligation.obligationId == settlingObligationId
    }
    val filtered = state.obligations.filter { item ->
        filter == "ALL" || item.obligation.typeCode == filter
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "دفتر بدهی و طلب",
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
            TextButton(onClick = onBack) { Text("بازگشت به اشخاص") }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filter == "ALL",
                onClick = { filter = "ALL" },
                label = { Text("همه") }
            )
            FilterChip(
                selected = filter == ObligationType.RECEIVABLE.code,
                onClick = { filter = ObligationType.RECEIVABLE.code },
                label = { Text("طلب‌ها") }
            )
            FilterChip(
                selected = filter == ObligationType.PAYABLE.code,
                onClick = { filter = ObligationType.PAYABLE.code },
                label = { Text("بدهی‌ها") }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryPill(
                "طلب باز",
                state.obligations
                    .filter { it.obligation.typeCode == ObligationType.RECEIVABLE.code }
                    .sumOf { it.remainingAmount }
                    .toMoney(book?.baseMoneyUnit ?: "TOMAN")
            )
            SummaryPill(
                "بدهی باز",
                state.obligations
                    .filter { it.obligation.typeCode == ObligationType.PAYABLE.code }
                    .sumOf { it.remainingAmount }
                    .toMoney(book?.baseMoneyUnit ?: "TOMAN")
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Button(
                onClick = { showCreateDialog = true },
                enabled = book != null && parties.isNotEmpty()
            ) {
                Text("ثبت مورد جدید +")
            }
            if (parties.isEmpty()) {
                Text(
                    "برای ثبت طلب یا بدهی، ابتدا طرف‌حساب بساز.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }

        when {
            book == null -> EmptyObligationsState(
                "ابتدا یک دفتر انتخاب کن",
                "اطلاعات بدهی و طلب هر دفتر مستقل نگهداری می‌شود."
            )
            state.isLoading -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator(color = HesabetGreen)
            }
            filtered.isEmpty() -> EmptyObligationsState(
                if (filter == "ALL") "هنوز طلب یا بدهی ثبت نشده" else "موردی در این دسته وجود ندارد",
                "طلب یا بدهی را به طرف‌حساب مربوط متصل کن تا تسویه و مانده آن قابل پیگیری باشد."
            )
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.obligation.obligationId }) { item ->
                    val partyName = parties.firstOrNull {
                        it.party.partyId == item.obligation.partyId
                    }?.party?.displayName ?: "طرف‌حساب بایگانی‌شده"
                    ObligationCard(
                        item = item,
                        partyName = partyName,
                        moneyUnit = book.baseMoneyUnit,
                        onClick = { viewModel.selectObligation(item.obligation.obligationId) }
                    )
                }
            }
        }
    }

    if (showCreateDialog && book != null) {
        ObligationEditorDialog(
            parties = parties,
            isSaving = state.isSaving,
            moneyUnit = book.baseMoneyUnit,
            onDismiss = { showCreateDialog = false },
            onSave = { draft ->
                viewModel.createObligation(draft)
                showCreateDialog = false
            }
        )
    }

    if (selected != null) {
        ObligationDetailsDialog(
            item = selected,
            settlements = state.settlements,
            moneyUnit = book?.baseMoneyUnit ?: "TOMAN",
            onDismiss = viewModel::closeDetails,
            onSettle = {
                settlingObligationId = selected.obligation.obligationId
                viewModel.closeDetails()
                showSettlementDialog = true
            },
            onArchive = { viewModel.archiveObligation(selected.obligation.obligationId) }
        )
    }

    if (showSettlementDialog && settlingItem != null) {
        SettlementDialog(
            item = settlingItem,
            accounts = accounts,
            moneyUnit = book?.baseMoneyUnit ?: "TOMAN",
            isSaving = state.isSaving,
            onDismiss = { showSettlementDialog = false },
            onSave = { draft ->
                viewModel.settleObligation(draft)
                showSettlementDialog = false
                settlingObligationId = null
            }
        )
    }
}

@Composable
private fun SummaryPill(title: String, value: String) {
    Surface(color = HesabetMint, shape = RoundedCornerShape(50)) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = HesabetGreenDark)
            Spacer(Modifier.width(6.dp))
            Text(value, style = MaterialTheme.typography.labelSmall, color = HesabetGreenDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ObligationCard(
    item: ObligationSummaryRow,
    partyName: String,
    moneyUnit: String,
    onClick: () -> Unit
) {
    val type = ObligationType.fromCode(item.obligation.typeCode) ?: ObligationType.RECEIVABLE
    val accent = if (type == ObligationType.RECEIVABLE) HesabetGreen else HesabetRed
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.obligation.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        partyName + " • " + type.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    item.progress.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = when (item.progress) {
                        ObligationProgress.SETTLED -> HesabetGreen
                        ObligationProgress.PARTIALLY_SETTLED -> HesabetOrange
                        ObligationProgress.OPEN -> HesabetRed
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("مانده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        item.remainingAmount.toMoney(moneyUnit),
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("اصل مبلغ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.obligation.originalAmount.toMoney(moneyUnit), fontWeight = FontWeight.SemiBold)
                }
            }
            if (item.obligation.dueAt != null) {
                Text(
                    "سررسید: " + item.obligation.dueAt.toPersianDate(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyObligationsState(title: String, subtitle: String) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 180.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("↔", fontSize = 32.sp, color = HesabetGreen)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ObligationDetailsDialog(
    item: ObligationSummaryRow,
    settlements: List<SettlementEntity>,
    moneyUnit: String,
    onDismiss: () -> Unit,
    onSettle: () -> Unit,
    onArchive: () -> Unit
) {
    val type = ObligationType.fromCode(item.obligation.typeCode) ?: ObligationType.RECEIVABLE
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(item.obligation.title, fontWeight = FontWeight.Bold)
                Text(type.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                DetailLine("مبلغ اولیه", item.obligation.originalAmount.toMoney(moneyUnit))
                DetailLine("تسویه‌شده", item.totalSettled.toMoney(moneyUnit))
                DetailLine("مانده", item.remainingAmount.toMoney(moneyUnit))
                DetailLine("وضعیت", item.progress.title)
                item.obligation.dueAt?.let { DetailLine("سررسید", it.toPersianDate()) }
                if (item.obligation.description.isNotBlank()) {
                    DetailLine("توضیحات", item.obligation.description)
                }
                Text("سوابق تسویه", fontWeight = FontWeight.Bold)
                if (settlements.isEmpty()) {
                    Text("هنوز تسویه‌ای ثبت نشده است.", style = MaterialTheme.typography.bodySmall)
                } else {
                    settlements.forEach { settlement ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(settlement.occurredAt.toPersianDate(), style = MaterialTheme.typography.labelSmall)
                                if (settlement.notes.isNotBlank()) {
                                    Text(settlement.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(settlement.amount.toMoney(moneyUnit), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (item.remainingAmount > 0L) {
                Button(onClick = onSettle) { Text("ثبت تسویه") }
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onArchive) { Text("بایگانی") }
                TextButton(onClick = onDismiss) { Text("بستن") }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObligationEditorDialog(
    parties: List<PartySummaryRow>,
    isSaving: Boolean,
    moneyUnit: String,
    onDismiss: () -> Unit,
    onSave: (ObligationDraft) -> Unit
) {
    var type by remember { mutableStateOf(ObligationType.RECEIVABLE) }
    var partyId by remember { mutableStateOf(parties.firstOrNull()?.party?.partyId.orEmpty()) }
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueAt by remember { mutableStateOf<Long?>(null) }
    var partyExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val amount = parseAmount(amountText)
    val selectedParty = parties.firstOrNull { it.party.partyId == partyId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت طلب یا بدهی", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == ObligationType.RECEIVABLE,
                        onClick = { type = ObligationType.RECEIVABLE },
                        label = { Text("طلب از دیگران") }
                    )
                    FilterChip(
                        selected = type == ObligationType.PAYABLE,
                        onClick = { type = ObligationType.PAYABLE },
                        label = { Text("بدهی به دیگران") }
                    )
                }
                Text("طرف‌حساب", style = MaterialTheme.typography.labelLarge)
                Box {
                    OutlinedButton(onClick = { partyExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            selectedParty?.party?.displayName ?: "انتخاب طرف‌حساب",
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text("⌄")
                    }
                    DropdownMenu(expanded = partyExpanded, onDismissRequest = { partyExpanded = false }) {
                        parties.forEach { party ->
                            DropdownMenuItem(
                                text = { Text(party.party.displayName) },
                                onClick = {
                                    partyId = party.party.partyId
                                    partyExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("عنوان *") },
                    placeholder = { Text(if (type == ObligationType.RECEIVABLE) "مثلاً طلب بابت فروش" else "مثلاً بدهی بابت خرید") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("مبلغ (" + moneyUnit + ")") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(dueAt?.toPersianDate() ?: "تعیین سررسید (اختیاری)")
                }
                if (dueAt != null) {
                    TextButton(onClick = { dueAt = null }) { Text("حذف سررسید") }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("توضیحات (اختیاری)") },
                    minLines = 2,
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ObligationDraft(
                            partyId = partyId,
                            type = type,
                            title = title,
                            amount = amount ?: 0L,
                            dueAt = dueAt,
                            description = description
                        )
                    )
                },
                enabled = partyId.isNotBlank() && title.isNotBlank() && amount != null && amount > 0L && !isSaving
            ) { Text(if (isSaving) "در حال ثبت..." else "ثبت") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text("انصراف") } }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dueAt = datePickerState.selectedDateMillis
                        showDatePicker = false
                    }
                ) { Text("تأیید") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("انصراف") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun SettlementDialog(
    item: ObligationSummaryRow,
    accounts: List<AccountBalanceRow>,
    moneyUnit: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (SettlementDraft) -> Unit
) {
    var amountText by remember(item.obligation.obligationId) { mutableStateOf("") }
    var accountId by remember(item.obligation.obligationId) {
        mutableStateOf(accounts.firstOrNull()?.accountId.orEmpty())
    }
    var notes by remember(item.obligation.obligationId) { mutableStateOf("") }
    var accountExpanded by remember { mutableStateOf(false) }
    val amount = parseAmount(amountText)
    val selectedAccount = accounts.firstOrNull { it.accountId == accountId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت تسویه", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailLine("مانده فعلی", item.remainingAmount.toMoney(moneyUnit))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("مبلغ تسویه (" + moneyUnit + ")") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Text("حساب دریافت / پرداخت", style = MaterialTheme.typography.labelLarge)
                Box {
                    OutlinedButton(
                        onClick = { accountExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = accounts.isNotEmpty()
                    ) {
                        Text(
                            selectedAccount?.name ?: "حساب نقدی انتخاب کن",
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text("⌄")
                    }
                    DropdownMenu(expanded = accountExpanded, onDismissRequest = { accountExpanded = false }) {
                        accounts.forEach { account ->
                            DropdownMenuItem(
                                text = { Text(account.name) },
                                onClick = {
                                    accountId = account.accountId
                                    accountExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("توضیحات (اختیاری)") },
                    minLines = 2,
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        SettlementDraft(
                            obligationId = item.obligation.obligationId,
                            accountId = accountId,
                            amount = amount ?: 0L,
                            notes = notes
                        )
                    )
                },
                enabled = amount != null && amount > 0L &&
                    amount <= item.remainingAmount && accountId.isNotBlank() && !isSaving
            ) { Text("ثبت تسویه") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text("انصراف") } }
    )
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun Long.toMoney(moneyUnit: String): String =
    NumberFormat.getIntegerInstance(Locale("fa", "IR")).format(this) +
        " " + if (moneyUnit == "RIAL") "ریال" else "تومان"

private fun Long.toPersianDate(): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM, Locale("fa", "IR")).format(Date(this))

private fun parseAmount(value: String): Long? {
    val normalized = buildString {
        value.forEach { char ->
            when (char) {
                in '۰'..'۹' -> append(('0'.code + (char.code - '۰'.code)).toChar())
                in '٠'..'٩' -> append(('0'.code + (char.code - '٠'.code)).toChar())
                '٬', ',', ' ' -> Unit
                else -> append(char)
            }
        }
    }
    return normalized.toLongOrNull()
}
