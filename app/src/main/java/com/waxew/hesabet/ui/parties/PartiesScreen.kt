package com.waxew.hesabet.ui.parties

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.waxew.hesabet.data.local.JournalEntryEntity
import com.waxew.hesabet.data.local.PartySummaryRow
import com.waxew.hesabet.domain.model.FinancialEntryType
import com.waxew.hesabet.domain.model.PartyDraft
import com.waxew.hesabet.domain.model.PartyKind
import com.waxew.hesabet.domain.model.PartyRole
import com.waxew.hesabet.ui.theme.HesabetGreen
import com.waxew.hesabet.ui.theme.HesabetGreenDark
import com.waxew.hesabet.ui.theme.HesabetMint
import com.waxew.hesabet.ui.theme.HesabetOrange
import com.waxew.hesabet.ui.theme.HesabetRed
import com.waxew.hesabet.ui.obligations.ObligationViewModel
import com.waxew.hesabet.ui.obligations.ObligationsScreen
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

@Composable
fun PartiesScreen(
    book: BookEntity?,
    viewModel: PartyViewModel,
    obligationViewModel: ObligationViewModel,
    cashAccounts: List<AccountBalanceRow>,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var showObligations by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editingParty by remember { mutableStateOf<PartySummaryRow?>(null) }

    if (showObligations) {
        ObligationsScreen(
            book = book,
            parties = state.parties,
            accounts = cashAccounts,
            viewModel = obligationViewModel,
            onBack = { showObligations = false },
            modifier = modifier
        )
        return
    }

    val selectedParty = state.parties.firstOrNull {
        it.party.partyId == state.selectedPartyId
    }
    val query = state.searchQuery.trim()
    val filteredParties = state.parties.filter { item ->
        query.isEmpty() ||
            item.party.displayName.contains(query, ignoreCase = true) ||
            item.party.phone.contains(query, ignoreCase = true) ||
            item.party.nationalId.contains(query, ignoreCase = true)
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "طرف‌حساب‌ها",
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { showObligations = true },
                    enabled = book != null
                ) {
                    Text("بدهی و طلب")
                }
                Button(
                    onClick = {
                        editingParty = null
                        showEditor = true
                    },
                    enabled = book != null
                ) {
                    Text("شخص جدید +")
                }
            }
        }

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::setSearchQuery,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("جستجوی نام، شماره تماس یا شناسه") }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryPill("تعداد", state.parties.size.toString())
            SummaryPill("مشتری", state.parties.count { "CUSTOMER" in it.roles() }.toString())
            SummaryPill("تأمین‌کننده", state.parties.count { "SUPPLIER" in it.roles() }.toString())
        }

        when {
            book == null -> EmptyPartiesState(
                title = "ابتدا یک دفتر انتخاب کن",
                subtitle = "طرف‌حساب‌ها در هر دفتر به‌صورت مستقل نگهداری می‌شوند.",
                onCreate = null
            )
            state.isLoading -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = HesabetGreen)
            }
            filteredParties.isEmpty() -> EmptyPartiesState(
                title = if (query.isBlank()) "هنوز طرف‌حسابی ثبت نشده" else "نتیجه‌ای پیدا نشد",
                subtitle = if (query.isBlank()) {
                    "مشتری‌ها، فروشندگان و اشخاص مرتبط با این دفتر را ثبت کن."
                } else {
                    "عبارت جستجو را تغییر بده یا شخص جدیدی اضافه کن."
                },
                onCreate = {
                    editingParty = null
                    showEditor = true
                }
            )
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredParties, key = { it.party.partyId }) { item ->
                    PartyCard(item) { viewModel.selectParty(item.party.partyId) }
                }
            }
        }
    }

    if (showEditor && book != null) {
        PartyEditorDialog(
            existing = editingParty,
            onDismiss = { showEditor = false },
            onSave = { draft, id ->
                viewModel.saveParty(id, draft)
                showEditor = false
            }
        )
    }

    if (selectedParty != null) {
        PartyDetailsDialog(
            summary = selectedParty,
            entries = state.selectedPartyEntries,
            moneyUnit = book?.baseMoneyUnit ?: "TOMAN",
            onDismiss = viewModel::closePartyDetails,
            onEdit = {
                editingParty = selectedParty
                viewModel.closePartyDetails()
                showEditor = true
            },
            onArchive = { viewModel.archiveParty(selectedParty.party.partyId) }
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
            Text(
                value,
                style = MaterialTheme.typography.labelLarge,
                color = HesabetGreenDark,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PartyCard(summary: PartySummaryRow, onClick: () -> Unit) {
    val party = summary.party
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(46.dp).clip(CircleShape).background(HesabetMint),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (party.kindCode == PartyKind.COMPANY.code) "▦" else "●",
                    color = HesabetGreenDark,
                    fontSize = 19.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    party.displayName,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    partyRolesTitle(summary.roles()).ifBlank { PartyKind.fromCode(party.kindCode).title },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (party.phone.isNotBlank()) {
                    Text(
                        party.phone,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(summary.transactionCount.toString(), color = HesabetGreen, fontWeight = FontWeight.Bold)
                Text(
                    "تراکنش",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyPartiesState(title: String, subtitle: String, onCreate: (() -> Unit)?) {
    Box(Modifier.fillMaxWidth().heightIn(min = 180.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("♙", color = HesabetGreen, fontSize = 34.sp)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            onCreate?.let { action ->
                Button(onClick = action) { Text("افزودن طرف‌حساب") }
            }
        }
    }
}

@Composable
private fun PartyDetailsDialog(
    summary: PartySummaryRow,
    entries: List<JournalEntryEntity>,
    moneyUnit: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit
) {
    val party = summary.party
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(party.displayName, fontWeight = FontWeight.Bold)
                Text(
                    PartyKind.fromCode(party.kindCode).title + " • " + partyRolesTitle(summary.roles()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailMetric("دریافت‌ها", summary.totalReceived, moneyUnit, Modifier.weight(1f), HesabetGreen)
                    DetailMetric("پرداخت‌ها", summary.totalPaid, moneyUnit, Modifier.weight(1f), HesabetRed)
                }
                if (party.phone.isNotBlank()) DetailLine("تلفن", party.phone)
                if (party.alternatePhone.isNotBlank()) DetailLine("تلفن دوم", party.alternatePhone)
                if (party.email.isNotBlank()) DetailLine("ایمیل", party.email)
                if (party.nationalId.isNotBlank()) DetailLine("کد ملی / شناسه", party.nationalId)
                if (party.companyRegistrationNumber.isNotBlank()) DetailLine("شماره ثبت", party.companyRegistrationNumber)
                if (party.address.isNotBlank()) DetailLine("نشانی", party.address)
                if (party.notes.isNotBlank()) DetailLine("یادداشت", party.notes)

                Text("آخرین گردش‌های مرتبط", fontWeight = FontWeight.Bold)
                if (entries.isEmpty()) {
                    Text(
                        "هنوز تراکنشی به این طرف‌حساب متصل نشده است.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    entries.take(20).forEach { entry ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(entry.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    DateFormat.getDateInstance(DateFormat.MEDIUM, Locale("fa", "IR"))
                                        .format(Date(entry.occurredAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                formatMoney(entry.amount, moneyUnit),
                                fontWeight = FontWeight.Bold,
                                color = when (FinancialEntryType.fromCode(entry.kindCode)) {
                                    FinancialEntryType.INCOME,
                                    FinancialEntryType.RECEIVABLE_SETTLEMENT -> HesabetGreen
                                    FinancialEntryType.EXPENSE,
                                    FinancialEntryType.PAYABLE_SETTLEMENT,
                                    FinancialEntryType.PAYABLE -> HesabetRed
                                    else -> HesabetOrange
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onEdit) { Text("ویرایش") } },
        dismissButton = {
            Row {
                TextButton(onClick = onArchive) { Text("بایگانی") }
                TextButton(onClick = onDismiss) { Text("بستن") }
            }
        }
    )
}

@Composable
private fun DetailMetric(
    title: String,
    amount: Long,
    moneyUnit: String,
    modifier: Modifier,
    accent: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall)
            Text(formatMoney(amount, moneyUnit), color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PartyEditorDialog(
    existing: PartySummaryRow?,
    onDismiss: () -> Unit,
    onSave: (PartyDraft, String?) -> Unit
) {
    val party = existing?.party
    var displayName by remember(party?.partyId) { mutableStateOf(party?.displayName.orEmpty()) }
    var kindCode by remember(party?.partyId) { mutableStateOf(party?.kindCode ?: PartyKind.PERSON.code) }
    var phone by remember(party?.partyId) { mutableStateOf(party?.phone.orEmpty()) }
    var alternatePhone by remember(party?.partyId) { mutableStateOf(party?.alternatePhone.orEmpty()) }
    var email by remember(party?.partyId) { mutableStateOf(party?.email.orEmpty()) }
    var address by remember(party?.partyId) { mutableStateOf(party?.address.orEmpty()) }
    var nationalId by remember(party?.partyId) { mutableStateOf(party?.nationalId.orEmpty()) }
    var registration by remember(party?.partyId) { mutableStateOf(party?.companyRegistrationNumber.orEmpty()) }
    var notes by remember(party?.partyId) { mutableStateOf(party?.notes.orEmpty()) }
    var selectedRoles by remember(party?.partyId) {
        mutableStateOf(existing?.roles()?.toSet() ?: emptySet())
    }
    var kindExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (party == null) "افزودن طرف‌حساب" else "ویرایش طرف‌حساب", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("نام شخص یا مجموعه *") },
                    singleLine = true
                )
                Box {
                    OutlinedButton(onClick = { kindExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(PartyKind.fromCode(kindCode).title)
                    }
                    DropdownMenu(expanded = kindExpanded, onDismissRequest = { kindExpanded = false }) {
                        PartyKind.entries.forEach { kind ->
                            DropdownMenuItem(
                                text = { Text(kind.title) },
                                onClick = {
                                    kindCode = kind.code
                                    kindExpanded = false
                                }
                            )
                        }
                    }
                }
                Text("نقش‌ها", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                PartyRole.entries.chunked(2).forEach { roleRow ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        roleRow.forEach { role ->
                            FilterChip(
                                selected = role.code in selectedRoles,
                                onClick = {
                                    selectedRoles = if (role.code in selectedRoles) {
                                        selectedRoles - role.code
                                    } else {
                                        selectedRoles + role.code
                                    }
                                },
                                label = { Text(role.title) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("شماره تماس") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                OutlinedTextField(
                    value = alternatePhone, onValueChange = { alternatePhone = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("شماره دوم") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("ایمیل") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                OutlinedTextField(
                    value = nationalId, onValueChange = { nationalId = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("کد ملی / شناسه ملی") }, singleLine = true
                )
                OutlinedTextField(
                    value = registration, onValueChange = { registration = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("شماره ثبت / شناسه شرکت") }, singleLine = true
                )
                OutlinedTextField(
                    value = address, onValueChange = { address = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("نشانی") }, minLines = 2, maxLines = 3
                )
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("یادداشت") }, minLines = 2, maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        PartyDraft(
                            displayName = displayName,
                            kindCode = kindCode,
                            phone = phone,
                            alternatePhone = alternatePhone,
                            email = email,
                            address = address,
                            nationalId = nationalId,
                            companyRegistrationNumber = registration,
                            notes = notes,
                            roles = PartyRole.entries.filter { it.code in selectedRoles }
                        ),
                        party?.partyId
                    )
                },
                enabled = displayName.isNotBlank()
            ) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

private fun partyRolesTitle(roleCodes: List<String>): String =
    roleCodes.mapNotNull { PartyRole.fromCode(it)?.title }.joinToString("، ")

private fun formatMoney(amount: Long, moneyUnit: String): String =
    NumberFormat.getIntegerInstance(Locale("fa", "IR")).format(amount) +
        " " + if (moneyUnit == "RIAL") "ریال" else "تومان"
