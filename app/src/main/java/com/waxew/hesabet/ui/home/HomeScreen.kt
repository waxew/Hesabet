package com.waxew.hesabet.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.waxew.hesabet.domain.model.AccountDraft
import com.waxew.hesabet.domain.model.BookType
import com.waxew.hesabet.domain.model.FinancialEntryType
import com.waxew.hesabet.ui.accounts.AccountManagementViewModel
import com.waxew.hesabet.ui.ledger.LedgerViewModel
import com.waxew.hesabet.ui.obligations.ObligationViewModel
import com.waxew.hesabet.ui.parties.PartiesScreen
import com.waxew.hesabet.ui.parties.PartyViewModel
import com.waxew.hesabet.ui.reports.FinancialReportsScreen
import com.waxew.hesabet.ui.reports.FinancialReportsViewModel
import com.waxew.hesabet.ui.theme.HesabetGreen
import com.waxew.hesabet.ui.theme.HesabetGreenDark
import com.waxew.hesabet.ui.theme.HesabetMint
import com.waxew.hesabet.ui.theme.HesabetOrange
import com.waxew.hesabet.ui.theme.HesabetRed
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

private enum class MainTab(val title: String, val glyph: String) {
    HOME("خانه", "⌂"),
    ACCOUNTS("حساب‌ها", "▤"),
    TRANSACTIONS("تراکنش‌ها", "↔"),
    PARTIES("اشخاص", "♙"),
    REPORTS("گزارش‌ها", "▥"),
    BOOKS("دفترها", "▦")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    bookViewModel: HomeViewModel,
    ledgerViewModel: LedgerViewModel,
    partyViewModel: PartyViewModel,
    obligationViewModel: ObligationViewModel,
    financialReportsViewModel: FinancialReportsViewModel,
    accountManagementViewModel: AccountManagementViewModel
) {
    val bookState by bookViewModel.uiState.collectAsState()
    val ledgerState by ledgerViewModel.uiState.collectAsState()
    val partyState by partyViewModel.uiState.collectAsState()
    val obligationState by obligationViewModel.uiState.collectAsState()
    val reportState by financialReportsViewModel.uiState.collectAsState()
    val accountManagementState by accountManagementViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var entryType by remember { mutableStateOf<FinancialEntryType?>(null) }
    var showCreateBook by remember { mutableStateOf(false) }

    val selectedBook = bookState.books.firstOrNull { it.bookId == bookState.selectedBookId }

    LaunchedEffect(selectedBook?.bookId) {
        selectedBook?.let {
            ledgerViewModel.selectBook(it.bookId)
            partyViewModel.selectBook(it.bookId)
            obligationViewModel.selectBook(it.bookId)
            accountManagementViewModel.selectBook(it.bookId)
        }
    }

    LaunchedEffect(ledgerState.message) {
        ledgerState.message?.let {
            snackbarHostState.showSnackbar(it)
            ledgerViewModel.clearMessage()
        }
    }

    LaunchedEffect(bookState.message) {
        bookState.message?.let {
            snackbarHostState.showSnackbar(it)
            bookViewModel.clearMessage()
        }
    }

    LaunchedEffect(partyState.message) {
        partyState.message?.let {
            snackbarHostState.showSnackbar(it)
            partyViewModel.clearMessage()
        }
    }

    LaunchedEffect(obligationState.message) {
        obligationState.message?.let {
            snackbarHostState.showSnackbar(it)
            obligationViewModel.clearMessage()
        }
    }

    LaunchedEffect(reportState.message) {
        reportState.message?.let {
            snackbarHostState.showSnackbar(it)
            financialReportsViewModel.clearMessage()
        }
    }

    LaunchedEffect(accountManagementState.message) {
        accountManagementState.message?.let {
            snackbarHostState.showSnackbar(it)
            accountManagementViewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Text(
                                text = tab.glyph,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        label = { Text(tab.title) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == MainTab.HOME || selectedTab == MainTab.TRANSACTIONS) {
                FloatingActionButton(
                    onClick = { entryType = FinancialEntryType.INCOME },
                    containerColor = HesabetGreen,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("+", fontSize = 28.sp, fontWeight = FontWeight.Light)
                }
            }
        }
    ) { contentPadding ->
        when (selectedTab) {
            MainTab.HOME -> DashboardScreen(
                books = bookState.books,
                selectedBook = selectedBook,
                ledgerState = ledgerState,
                onSelectBook = bookViewModel::selectBook,
                onCreateBook = { showCreateBook = true },
                onQuickAction = { entryType = it },
                modifier = Modifier.padding(contentPadding)
            )

            MainTab.ACCOUNTS -> AccountsScreen(
                book = selectedBook,
                accounts = ledgerState.accounts,
                isLoading = ledgerState.isLoading,
                accountViewModel = accountManagementViewModel,
                isSaving = accountManagementState.isSaving,
                onCreateOpening = { entryType = FinancialEntryType.OPENING },
                modifier = Modifier.padding(contentPadding)
            )

            MainTab.TRANSACTIONS -> TransactionsScreen(
                book = selectedBook,
                entries = ledgerState.entries,
                modifier = Modifier.padding(contentPadding)
            )

            MainTab.PARTIES -> PartiesScreen(
                book = selectedBook,
                viewModel = partyViewModel,
                obligationViewModel = obligationViewModel,
                cashAccounts = ledgerState.accounts.filter { it.isCashAccount },
                modifier = Modifier.padding(contentPadding)
            )

            MainTab.REPORTS -> FinancialReportsScreen(
                book = selectedBook,
                accounts = ledgerState.accounts,
                parties = partyState.parties,
                viewModel = financialReportsViewModel,
                modifier = Modifier.padding(contentPadding)
            )

            MainTab.BOOKS -> BooksScreen(
                books = bookState.books,
                selectedBookId = bookState.selectedBookId,
                onSelectBook = bookViewModel::selectBook,
                onCreateBook = { showCreateBook = true },
                modifier = Modifier.padding(contentPadding)
            )
        }
    }

    if (entryType != null && selectedBook != null) {
        TransactionDialog(
            initialType = entryType ?: FinancialEntryType.INCOME,
            accounts = ledgerState.accounts.filter { it.isCashAccount },
            moneyUnit = selectedBook.baseMoneyUnit,
            parties = partyState.parties,
            isSaving = ledgerState.isSaving,
            onDismiss = { entryType = null },
            onSave = { type, title, amount, primaryId, secondaryId, description, partyId ->
                ledgerViewModel.createEntry(
                    type = type,
                    title = title,
                    amount = amount,
                    primaryAccountId = primaryId,
                    secondaryAccountId = secondaryId,
                    description = description,
                    partyId = partyId
                )
                entryType = null
            }
        )
    }

    if (showCreateBook) {
        CreateBookDialog(
            onDismiss = { showCreateBook = false },
            onCreate = { name, type, unit ->
                bookViewModel.createBook(name, type, unit)
                showCreateBook = false
            }
        )
    }
}

@Composable
private fun DashboardScreen(
    books: List<BookEntity>,
    selectedBook: BookEntity?,
    ledgerState: com.waxew.hesabet.ui.ledger.LedgerUiState,
    onSelectBook: (String) -> Unit,
    onCreateBook: () -> Unit,
    onQuickAction: (FinancialEntryType) -> Unit,
    modifier: Modifier = Modifier
) {
    if (selectedBook == null) {
        EmptyWorkspaceScreen(onCreateBook, modifier)
        return
    }

    val assetTotal = ledgerState.accounts
        .filter { it.isCashAccount }
        .sumOf { it.balance }
    val cashReceivedTotal = ledgerState.cashFlowSummary.totalReceived
    val cashPaidTotal = ledgerState.cashFlowSummary.totalPaid

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp, top = 16.dp, end = 18.dp, bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            DashboardHeader(
                books = books,
                selectedBook = selectedBook,
                onSelectBook = onSelectBook
            )
        }
        item {
            BalanceHero(
                balance = assetTotal,
                moneyUnit = selectedBook.baseMoneyUnit,
                bookType = BookType.fromCode(selectedBook.typeCode).title
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "دریافت نقدی",
                    amount = cashReceivedTotal,
                    moneyUnit = selectedBook.baseMoneyUnit,
                    accent = HesabetGreen,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "پرداخت نقدی",
                    amount = cashPaidTotal,
                    moneyUnit = selectedBook.baseMoneyUnit,
                    accent = HesabetRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            SectionHeading("عملیات سریع", "ثبت رویداد مالی")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionCard(
                    glyph = "＋",
                    title = "دریافت",
                    subtitle = "درآمد و واریز",
                    tint = HesabetMint,
                    modifier = Modifier.weight(1f),
                    onClick = { onQuickAction(FinancialEntryType.INCOME) }
                )
                QuickActionCard(
                    glyph = "−",
                    title = "پرداخت",
                    subtitle = "هزینه و برداشت",
                    tint = Color(0xFFFBE9E7),
                    modifier = Modifier.weight(1f),
                    onClick = { onQuickAction(FinancialEntryType.EXPENSE) }
                )
                QuickActionCard(
                    glyph = "⇄",
                    title = "انتقال",
                    subtitle = "بین حساب‌ها",
                    tint = Color(0xFFFFF0DC),
                    modifier = Modifier.weight(1f),
                    onClick = { onQuickAction(FinancialEntryType.TRANSFER) }
                )
            }
        }
        item {
            SectionHeading("آخرین تراکنش‌ها", "آخرین ۱۰۰ رویداد دفتر")
        }
        if (ledgerState.isLoading) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = HesabetGreen)
                }
            }
        } else if (ledgerState.entries.isEmpty()) {
            item {
                EmptyCard(
                    title = "هنوز تراکنشی ثبت نشده",
                    subtitle = "با ثبت موجودی اولیه یا اولین دریافت، گردش مالی این دفتر شکل می‌گیرد."
                )
            }
        } else {
            items(ledgerState.entries.take(5), key = { it.entryId }) { entry ->
                TransactionRow(entry, selectedBook.baseMoneyUnit)
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    books: List<BookEntity>,
    selectedBook: BookEntity,
    onSelectBook: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "حسابِت",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = HesabetGreenDark
            )
            Text(
                "مدیریت مالی، ساده و دقیق",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = HesabetMint
        ) {
            Text(
                "آفلاین و خصوصی",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                color = HesabetGreenDark,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.width(8.dp))
        Box {
            TextButton(onClick = { expanded = true }) {
                Text("دفتر", color = HesabetGreen)
                Text("⌄", color = HesabetGreen, fontSize = 17.sp)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                books.forEach { book ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(book.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    BookType.fromCode(book.typeCode).title,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        },
                        onClick = {
                            onSelectBook(book.bookId)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceHero(
    balance: Long,
    moneyUnit: String,
    bookType: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = HesabetGreenDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0B4B42),
                            Color(0xFF116B5B),
                            Color(0xFF218675)
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "موجودی حساب‌های نقدی",
                        color = Color.White.copy(alpha = 0.86f),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            bookType,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    formatMoney(balance, moneyUnit),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "بر اساس تراکنش‌های ثبت‌شده در این دفتر",
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("●", color = Color(0xFF9DE1C6), fontSize = 10.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "اطلاعات فقط روی دستگاه شما ذخیره می‌شود",
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    amount: Long,
    moneyUnit: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(9.dp).clip(CircleShape).background(accent)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                formatCompactMoney(amount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Text(
                moneyUnitLabel(moneyUnit),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    glyph: String,
    title: String,
    subtitle: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(tint),
                contentAlignment = Alignment.Center
            ) {
                Text(glyph, fontSize = 23.sp, color = HesabetGreenDark, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AccountsScreen(
    book: BookEntity?,
    accounts: List<AccountBalanceRow>,
    isLoading: Boolean,
    accountViewModel: AccountManagementViewModel,
    isSaving: Boolean,
    onCreateOpening: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditor by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<AccountBalanceRow?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp, 18.dp, 18.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("کدینگ حساب‌ها", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        book?.name ?: "یک دفتر انتخاب کن",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingAccount = null
                        showEditor = true
                    },
                    enabled = book != null
                ) {
                    Text("سرفصل جدید +")
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = HesabetMint)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("شروع موجودی", fontWeight = FontWeight.Bold, color = HesabetGreenDark)
                        Text(
                            "برای هر حساب نقدی، موجودی اولیه را ثبت کن.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HesabetGreenDark
                        )
                    }
                    Button(onClick = onCreateOpening, enabled = book != null) {
                        Text("ثبت")
                    }
                }
            }
        }
        if (isLoading) {
            item { LoadingCard() }
        } else {
            item { SectionHeading("حساب‌های نقدی", "صندوق، بانک و کیف پول") }
            items(accounts.filter { it.isCashAccount }, key = { it.accountId }) { account ->
                AccountCard(account, book?.baseMoneyUnit ?: "TOMAN")
            }
            item { SectionHeading("سرفصل‌های مالی", "مطالبات، بدهی، درآمد، هزینه، سرمایه و زیرمجموعه‌ها") }
            val otherAccounts = accounts.filter { !it.isCashAccount }
            val orderedAccounts = buildList {
                val roots = otherAccounts.filter { it.parentAccountId == null }
                roots.forEach { root ->
                    add(root)
                    addAll(otherAccounts.filter { it.parentAccountId == root.accountId })
                }
            }
            items(orderedAccounts, key = { it.accountId }) { account ->
                val childBalance = if (account.allowPosting) {
                    account.balance
                } else {
                    otherAccounts.filter { it.parentAccountId == account.accountId }.sumOf { it.balance }
                }
                AccountCard(
                    account = account,
                    moneyUnit = book?.baseMoneyUnit ?: "TOMAN",
                    balanceOverride = childBalance,
                    onClick = if (account.isSystem) null else {
                        {
                            editingAccount = account
                            showEditor = true
                        }
                    }
                )
            }
        }
    }

    if (showEditor && book != null) {
        AccountEditorDialog(
            existing = editingAccount,
            accounts = accounts,
            isSaving = isSaving,
            onDismiss = { showEditor = false },
            onSave = { draft, accountId ->
                accountViewModel.saveAccount(accountId, draft)
                showEditor = false
            },
            onArchive = { accountId ->
                accountViewModel.archiveAccount(accountId)
                showEditor = false
            }
        )
    }
}

@Composable
private fun AccountCard(
    account: AccountBalanceRow,
    moneyUnit: String,
    balanceOverride: Long = account.balance,
    onClick: (() -> Unit)? = null
) {
    val icon = when (account.typeCode) {
        "ASSET" -> "▣"
        "INCOME" -> "↗"
        "EXPENSE" -> "↘"
        "EQUITY" -> "◇"
        else -> "•"
    }
    Card(
        modifier = Modifier.fillMaxWidth().then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(HesabetMint),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, color = HesabetGreenDark, fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(account.name, fontWeight = FontWeight.SemiBold)
                Text(
                    account.code + "  •  " + accountTypeTitle(account.typeCode) +
                        if (account.parentAccountId != null) "  •  زیرمجموعه" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!account.allowPosting) {
                    Text(
                        "حساب گروهی • ثبت مستقیم سند غیرفعال",
                        style = MaterialTheme.typography.labelSmall,
                        color = HesabetOrange
                    )
                } else if (!account.isSystem) {
                    Text(
                        "حساب قابل ثبت",
                        style = MaterialTheme.typography.labelSmall,
                        color = HesabetGreen
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatCompactMoney(balanceOverride),
                    fontWeight = FontWeight.Bold,
                    color = if (balanceOverride < 0) HesabetRed else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    moneyUnitLabel(moneyUnit),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AccountEditorDialog(
    existing: AccountBalanceRow?,
    accounts: List<AccountBalanceRow>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (AccountDraft, String?) -> Unit,
    onArchive: (String) -> Unit
) {
    var code by remember(existing?.accountId) { mutableStateOf(existing?.code.orEmpty()) }
    var name by remember(existing?.accountId) { mutableStateOf(existing?.name.orEmpty()) }
    var typeCode by remember(existing?.accountId) { mutableStateOf(existing?.typeCode ?: "ASSET") }
    var normalBalance by remember(existing?.accountId) { mutableStateOf(existing?.normalBalance ?: "DEBIT") }
    var parentAccountId by remember(existing?.accountId) { mutableStateOf(existing?.parentAccountId) }
    var allowPosting by remember(existing?.accountId) { mutableStateOf(existing?.allowPosting ?: true) }
    var isCashAccount by remember(existing?.accountId) { mutableStateOf(existing?.isCashAccount ?: false) }
    var typeExpanded by remember { mutableStateOf(false) }
    var balanceExpanded by remember { mutableStateOf(false) }
    var parentExpanded by remember { mutableStateOf(false) }

    val hasChildren = existing?.let { current ->
        accounts.any { it.parentAccountId == current.accountId }
    } ?: false
    val parentOptions = accounts.filter {
        it.parentAccountId == null &&
            !it.allowPosting &&
            it.accountId != existing?.accountId
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existing == null) "افزودن سرفصل حساب" else "ویرایش سرفصل حساب",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 570.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("کد حساب *") },
                    placeholder = { Text("مثلاً 1102") },
                    singleLine = true,
                    enabled = existing == null || existing.isSystem.not()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("عنوان حساب *") },
                    singleLine = true
                )

                Text("نوع حساب", style = MaterialTheme.typography.labelSmall)
                Box {
                    OutlinedButton(
                        onClick = { typeExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = existing == null || existing.isSystem.not()
                    ) {
                        Text(accountTypeTitle(typeCode), modifier = Modifier.weight(1f))
                        Text("⌄")
                    }
                    DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        listOf(
                            "ASSET" to "دارایی",
                            "LIABILITY" to "بدهی",
                            "EQUITY" to "سرمایه",
                            "INCOME" to "درآمد",
                            "EXPENSE" to "هزینه"
                        ).forEach { (codeValue, titleValue) ->
                            DropdownMenuItem(
                                text = { Text(titleValue) },
                                onClick = {
                                    typeCode = codeValue
                                    normalBalance = if (codeValue in setOf("ASSET", "EXPENSE")) "DEBIT" else "CREDIT"
                                    if (codeValue != "ASSET") isCashAccount = false
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("ماهیت حساب", style = MaterialTheme.typography.labelSmall)
                Box {
                    OutlinedButton(
                        onClick = { balanceExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = existing == null || existing.isSystem.not()
                    ) {
                        Text(if (normalBalance == "DEBIT") "بدهکار" else "بستانکار", modifier = Modifier.weight(1f))
                        Text("⌄")
                    }
                    DropdownMenu(expanded = balanceExpanded, onDismissRequest = { balanceExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("بدهکار") },
                            onClick = { normalBalance = "DEBIT"; balanceExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("بستانکار") },
                            onClick = { normalBalance = "CREDIT"; balanceExpanded = false }
                        )
                    }
                }

                Text("حساب مادر (اختیاری)", style = MaterialTheme.typography.labelSmall)
                Box {
                    OutlinedButton(
                        onClick = { parentExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !hasChildren && (existing == null || existing.isSystem.not())
                    ) {
                        val parentName = accounts.firstOrNull { it.accountId == parentAccountId }?.name
                        Text(parentName ?: "بدون حساب مادر", modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("⌄")
                    }
                    DropdownMenu(expanded = parentExpanded, onDismissRequest = { parentExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("بدون حساب مادر") },
                            onClick = { parentAccountId = null; parentExpanded = false }
                        )
                        parentOptions.forEach { parent ->
                            DropdownMenuItem(
                                text = { Text(parent.code + " - " + parent.name) },
                                onClick = {
                                    parentAccountId = parent.accountId
                                    typeCode = parent.typeCode
                                    normalBalance = parent.normalBalance
                                    if (parent.typeCode != "ASSET") isCashAccount = false
                                    parentExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isCashAccount,
                        onCheckedChange = { isCashAccount = it },
                        enabled = typeCode == "ASSET" && allowPosting && (existing == null || existing.isSystem.not())
                    )
                    Column(Modifier.weight(1f)) {
                        Text("حساب نقدی / بانکی")
                        Text(
                            "برای صندوق، بانک و کیف پول فعال کن.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = allowPosting,
                        onCheckedChange = {
                            allowPosting = it
                            if (!it) isCashAccount = false
                        },
                        enabled = !hasChildren && (existing == null || existing.isSystem.not())
                    )
                    Column(Modifier.weight(1f)) {
                        Text("امکان ثبت سند مستقیم")
                        Text(
                            "برای حساب‌های گروهی این گزینه را غیرفعال کن.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (existing?.isSystem == true) {
                    Text(
                        "حساب سیستمی است و قابل ویرایش یا بایگانی نیست.",
                        color = HesabetOrange,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (existing != null && hasChildren) {
                    Text(
                        "این حساب زیرمجموعه دارد؛ ساختار گروهی آن حفظ می‌شود.",
                        color = HesabetOrange,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AccountDraft(
                            code = code,
                            name = name,
                            typeCode = typeCode,
                            normalBalance = normalBalance,
                            parentAccountId = parentAccountId,
                            allowPosting = allowPosting,
                            isCashAccount = isCashAccount
                        ),
                        existing?.accountId
                    )
                },
                enabled = code.isNotBlank() && name.isNotBlank() && !isSaving && existing?.isSystem != true
            ) {
                Text(if (isSaving) "در حال ذخیره..." else "ذخیره")
            }
        },
        dismissButton = {
            Row {
                if (existing != null && !existing.isSystem) {
                    TextButton(onClick = { onArchive(existing.accountId) }, enabled = !isSaving) {
                        Text("بایگانی")
                    }
                }
                TextButton(onClick = onDismiss, enabled = !isSaving) { Text("بستن") }
            }
        }
    )
}

@Composable
private fun TransactionsScreen(
    book: BookEntity?,
    entries: List<JournalEntryEntity>,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf("ALL") }
    val obligationKinds = setOf(
        FinancialEntryType.RECEIVABLE.code,
        FinancialEntryType.PAYABLE.code,
        FinancialEntryType.RECEIVABLE_SETTLEMENT.code,
        FinancialEntryType.PAYABLE_SETTLEMENT.code
    )
    val filtered = entries.filter {
        filter == "ALL" ||
            (filter == "OBLIGATIONS" && it.kindCode in obligationKinds) ||
            it.kindCode == filter
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp, 18.dp, 18.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PageTitle(
                "تراکنش‌ها",
                book?.name ?: "دفتر انتخاب نشده"
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "همه",
                    "INCOME" to "دریافت",
                    "EXPENSE" to "پرداخت",
                    "TRANSFER" to "انتقال",
                    "OPENING" to "موجودی اولیه",
                    "OBLIGATIONS" to "طلب و بدهی"
                ).forEach { (code, title) ->
                    FilterChip(
                        selected = filter == code,
                        onClick = { filter = code },
                        label = { Text(title) }
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyCard(
                    title = "تراکنشی در این فهرست نیست",
                    subtitle = "با ثبت دریافت، پرداخت یا انتقال، گردش مالی اینجا نمایش داده می‌شود."
                )
            }
        } else {
            items(filtered, key = { it.entryId }) { entry ->
                TransactionRow(entry, book?.baseMoneyUnit ?: "TOMAN")
            }
        }
    }
}

@Composable
private fun BooksScreen(
    books: List<BookEntity>,
    selectedBookId: String?,
    onSelectBook: (String) -> Unit,
    onCreateBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp, 18.dp, 18.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("دفترهای مالی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "هر دفتر، فضای مالی مستقل خودش را دارد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = onCreateBook) { Text("دفتر جدید +") }
            }
        }
        if (books.isEmpty()) {
            item {
                EmptyCard("هنوز دفتری نساخته‌ای", "اولین دفتر مالی خودت را ایجاد کن.")
            }
        } else {
            items(books, key = { it.bookId }) { book ->
                val selected = book.bookId == selectedBookId
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectBook(book.bookId) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) HesabetMint else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(
                                if (selected) Color.White else HesabetMint
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(bookGlyph(book.typeCode), color = HesabetGreenDark, fontSize = 22.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(book.name, fontWeight = FontWeight.Bold)
                            Text(
                                BookType.fromCode(book.typeCode).title + "  •  " + moneyUnitLabel(book.baseMoneyUnit),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Text("فعال", color = HesabetGreen, fontWeight = FontWeight.Bold)
                        } else {
                            Text("‹", color = HesabetGreen, fontSize = 26.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeaderSpacer() {
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = HesabetGreenDark
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TransactionRow(entry: JournalEntryEntity, moneyUnit: String) {
    val type = FinancialEntryType.fromCode(entry.kindCode)
    val tint = when (type) {
        FinancialEntryType.INCOME, FinancialEntryType.OPENING,
        FinancialEntryType.RECEIVABLE_SETTLEMENT -> HesabetGreen
        FinancialEntryType.EXPENSE, FinancialEntryType.PAYABLE_SETTLEMENT -> HesabetRed
        FinancialEntryType.TRANSFER, FinancialEntryType.RECEIVABLE,
        FinancialEntryType.PAYABLE -> HesabetOrange
    }
    val glyph = when (type) {
        FinancialEntryType.INCOME -> "↙"
        FinancialEntryType.EXPENSE -> "↗"
        FinancialEntryType.TRANSFER -> "⇄"
        FinancialEntryType.OPENING -> "＋"
        FinancialEntryType.RECEIVABLE -> "↗"
        FinancialEntryType.PAYABLE -> "↙"
        FinancialEntryType.RECEIVABLE_SETTLEMENT -> "✓"
        FinancialEntryType.PAYABLE_SETTLEMENT -> "✓"
    }
    val prefix = when (type) {
        FinancialEntryType.INCOME, FinancialEntryType.OPENING,
        FinancialEntryType.RECEIVABLE_SETTLEMENT -> "+"
        FinancialEntryType.EXPENSE, FinancialEntryType.PAYABLE_SETTLEMENT -> "−"
        FinancialEntryType.TRANSFER, FinancialEntryType.RECEIVABLE,
        FinancialEntryType.PAYABLE -> ""
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(42.dp).clip(CircleShape).background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(glyph, color = tint, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entry.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    type.title + "  •  " + formatDate(entry.occurredAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    prefix + formatCompactMoney(entry.amount),
                    color = tint,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    moneyUnitLabel(moneyUnit),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyWorkspaceScreen(
    onCreateBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize().padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(HesabetMint),
                    contentAlignment = Alignment.Center
                ) {
                    Text("ح", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = HesabetGreenDark)
                }
                Text("به حسابِت خوش آمدی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "برای شروع، یک دفتر مالی بساز. اطلاعات این برنامه خصوصی و روی دستگاه خودت نگهداری می‌شود.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onCreateBook, modifier = Modifier.fillMaxWidth()) {
                    Text("ساخت اولین دفتر")
                }
            }
        }
    }
}

@Composable
private fun EmptyCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("○", fontSize = 28.sp, color = HesabetGreen)
            Text(title, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LoadingCard() {
    Box(Modifier.fillMaxWidth().padding(30.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = HesabetGreen)
    }
}

@Composable
private fun CreateBookDialog(
    onDismiss: () -> Unit,
    onCreate: (String, BookType, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(BookType.PERSONAL) }
    var selectedUnit by remember { mutableStateOf("TOMAN") }
    var typeExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ساخت دفتر جدید", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("نام دفتر") },
                    placeholder = { Text("مثلاً دفتر شخصی من") },
                    singleLine = true
                )
                Text("نوع دفتر", style = MaterialTheme.typography.labelLarge)
                Box {
                    OutlinedButton(
                        onClick = { typeExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedType.title)
                    }
                    DropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        BookType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.title) },
                                onClick = {
                                    selectedType = type
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }
                Text("واحد پول پایه", style = MaterialTheme.typography.labelLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedUnit == "TOMAN", onClick = { selectedUnit = "TOMAN" })
                    Text("تومان")
                    Spacer(Modifier.width(14.dp))
                    RadioButton(selected = selectedUnit == "RIAL", onClick = { selectedUnit = "RIAL" })
                    Text("ریال")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, selectedType, selectedUnit) },
                enabled = name.isNotBlank()
            ) { Text("ایجاد دفتر") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

@Composable
private fun TransactionDialog(
    initialType: FinancialEntryType,
    accounts: List<AccountBalanceRow>,
    moneyUnit: String,
    parties: List<PartySummaryRow>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        FinancialEntryType,
        String,
        Long,
        String,
        String?,
        String,
        String?
    ) -> Unit
) {
    var type by remember { mutableStateOf(initialType) }
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var primaryAccountId by remember { mutableStateOf(accounts.firstOrNull()?.accountId.orEmpty()) }
    var secondaryAccountId by remember {
        mutableStateOf(accounts.getOrNull(1)?.accountId ?: accounts.firstOrNull()?.accountId.orEmpty())
    }
    var selectedPartyId by remember { mutableStateOf<String?>(null) }

    val parsedAmount = parseAmount(amountText)
    val needsTwoAccounts = type == FinancialEntryType.TRANSFER
    val canSave = title.isNotBlank() &&
        parsedAmount != null &&
        parsedAmount > 0L &&
        primaryAccountId.isNotBlank() &&
        (!needsTwoAccounts || secondaryAccountId.isNotBlank() && secondaryAccountId != primaryAccountId)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("ثبت تراکنش", fontWeight = FontWeight.Bold)
                Text(
                    "ثبت مستقیم و آفلاین در دفتر انتخاب‌شده",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    listOf(
                        FinancialEntryType.INCOME,
                        FinancialEntryType.EXPENSE,
                        FinancialEntryType.TRANSFER,
                        FinancialEntryType.OPENING
                    ).forEach { item ->
                        FilterChip(
                            selected = type == item,
                            onClick = { type = item },
                            label = {
                                Text(
                                    when (item) {
                                        FinancialEntryType.INCOME -> "دریافت"
                                        FinancialEntryType.EXPENSE -> "پرداخت"
                                        FinancialEntryType.TRANSFER -> "انتقال"
                                        FinancialEntryType.OPENING -> "موجودی اولیه"
                                        else -> item.title
                                    }
                                )
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("عنوان") },
                    placeholder = {
                        Text(
                            when (type) {
                                FinancialEntryType.INCOME -> "مثلاً دریافت وجه از مشتری"
                                FinancialEntryType.EXPENSE -> "مثلاً خرید لوازم"
                                FinancialEntryType.TRANSFER -> "مثلاً انتقال به بانک"
                                FinancialEntryType.OPENING -> "مثلاً موجودی ابتدای کار"
                                else -> "عنوان طلب یا بدهی"
                            }
                        )
                    },
                    singleLine = true
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("مبلغ (" + moneyUnitLabel(moneyUnit) + ")") },
                    placeholder = { Text("۰") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { Text("مبلغ را بدون اعشار وارد کن.") }
                )
                AccountSelector(
                    label = if (type == FinancialEntryType.EXPENSE) "برداشت از حساب" else if (type == FinancialEntryType.TRANSFER) "از حساب مبدأ" else "حساب مقصد",
                    accounts = accounts,
                    selectedId = primaryAccountId,
                    onSelect = { primaryAccountId = it }
                )
                if (needsTwoAccounts) {
                    AccountSelector(
                        label = "به حساب مقصد",
                        accounts = accounts,
                        selectedId = secondaryAccountId,
                        onSelect = { secondaryAccountId = it }
                    )
                }
                if (type == FinancialEntryType.INCOME || type == FinancialEntryType.EXPENSE) {
                    PartySelector(
                        parties = parties,
                        selectedPartyId = selectedPartyId,
                        onSelect = { selectedPartyId = it }
                    )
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
                        type,
                        title,
                        parsedAmount ?: 0L,
                        primaryAccountId,
                        if (needsTwoAccounts) secondaryAccountId else null,
                        description,
                        if (type == FinancialEntryType.INCOME || type == FinancialEntryType.EXPENSE) selectedPartyId else null
                    )
                },
                enabled = canSave && !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("ثبت تراکنش")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("انصراف") }
        }
    )
}

@Composable
private fun AccountSelector(
    label: String,
    accounts: List<AccountBalanceRow>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = accounts.firstOrNull { it.accountId == selectedId }

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = accounts.isNotEmpty()
            ) {
                Text(
                    selected?.name ?: "حسابی وجود ندارد",
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("⌄")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                accounts.forEach { account ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(account.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    formatCompactMoney(account.balance),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        },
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

private fun formatMoney(amount: Long, moneyUnit: String): String =
    formatCompactMoney(amount) + " " + moneyUnitLabel(moneyUnit)

private fun formatCompactMoney(amount: Long): String =
    NumberFormat.getIntegerInstance(Locale("fa", "IR")).format(amount)

private fun moneyUnitLabel(moneyUnit: String): String =
    if (moneyUnit == "RIAL") "ریال" else "تومان"

private fun formatDate(timestamp: Long): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM, Locale("fa", "IR")).format(Date(timestamp))

private fun accountTypeTitle(typeCode: String): String =
    when (typeCode) {
        "ASSET" -> "دارایی"
        "LIABILITY" -> "بدهی"
        "EQUITY" -> "سرمایه"
        "INCOME" -> "درآمد"
        "EXPENSE" -> "هزینه"
        else -> "سایر"
    }

private fun bookGlyph(typeCode: String): String =
    when (typeCode) {
        "PERSONAL" -> "◈"
        "FAMILY" -> "⌂"
        "STORE" -> "▣"
        "BUSINESS" -> "▤"
        else -> "▦"
    }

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


@Composable
private fun PartySelector(
    parties: List<PartySummaryRow>,
    selectedPartyId: String?,
    onSelect: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedParty = parties.firstOrNull { it.party.partyId == selectedPartyId }

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("طرف‌حساب (اختیاری)", style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    selectedParty?.party?.displayName ?: "بدون طرف‌حساب",
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("⌄")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("بدون طرف‌حساب") },
                    onClick = {
                        onSelect(null)
                        expanded = false
                    }
                )
                parties.forEach { party ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(party.party.displayName, fontWeight = FontWeight.SemiBold)
                                Text(
                                    party.party.phone.ifBlank { "بدون شماره تماس" },
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        },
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
