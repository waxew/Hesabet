package com.waxew.hesabet.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waxew.hesabet.data.local.BookEntity
import com.waxew.hesabet.domain.model.BookType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        state.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    val selectedBook = state.books.firstOrNull { it.bookId == state.selectedBookId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("حسابِت", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("دفتر مالی خصوصی شما", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Text("+", fontSize = 28.sp)
            }
        }
    ) { contentPadding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(contentPadding).padding(16.dp)
        ) {
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (maxWidth >= 720.dp) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(0.95f).fillMaxHeight()) {
                        SummaryCard()
                        Spacer(Modifier.height(20.dp))
                        Text("دفترهای من", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        BookList(state.books, state.selectedBookId, viewModel::selectBook, Modifier.weight(1f))
                    }
                    SelectedBookPanel(selectedBook, Modifier.weight(1.05f).fillMaxHeight())
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    SummaryCard()
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("دفترهای من", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text(state.books.size.toString(), color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(10.dp))
                    BookList(state.books, state.selectedBookId, viewModel::selectBook, Modifier.weight(1f))
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateBookDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, type, unit ->
                viewModel.createBook(name, type, unit)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun SummaryCard() {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("فضای مالی شما", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("دفترهای مالی‌ات را جداگانه بساز و مدیریت کن.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Text("اطلاعات این برنامه فقط در اختیار صاحب همین نصب است.", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun BookList(
    books: List<BookEntity>,
    selectedBookId: String?,
    onBookSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (books.isEmpty()) {
        EmptyBooksState(modifier)
    } else {
        LazyColumn(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(books, key = { it.bookId }) { book ->
                BookCard(book, book.bookId == selectedBookId) { onBookSelected(book.bookId) }
            }
        }
    }
}

@Composable
private fun BookCard(book: BookEntity, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(book.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(BookType.fromCode(book.typeCode).title, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(if (book.baseMoneyUnit == "TOMAN") "تومان" else "ریال",
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun SelectedBookPanel(book: BookEntity?, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxSize(), shape = RoundedCornerShape(24.dp)) {
        if (book == null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("هنوز دفتری ساخته نشده است.\nبرای شروع، دفتر جدید بساز.",
                    textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Column(Modifier.padding(24.dp)) {
                Text("دفتر انتخاب‌شده", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                Text(book.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(BookType.fromCode(book.typeCode).description)
                Spacer(Modifier.height(16.dp))
                Text("واحد پایه: " + if (book.baseMoneyUnit == "TOMAN") "تومان" else "ریال")
                Spacer(Modifier.height(24.dp))
                Text("زیرساخت دفتر آماده است. حساب‌ها و عملیات مالی در نسخه‌های بعدی اضافه می‌شوند.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EmptyBooksState(modifier: Modifier = Modifier) {
    Box(Modifier.fillMaxWidth().heightIn(min = 180.dp).then(modifier), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("هنوز دفتری نداری", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("با ساخت اولین دفتر، حساب‌وکتابت را شروع کن.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center)
        }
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
    var typeMenuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ساخت دفتر جدید", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("نام دفتر") }, placeholder = { Text("مثلاً دفتر شخصی") },
                    singleLine = true
                )
                Text("نوع دفتر", style = MaterialTheme.typography.labelLarge)
                Box {
                    OutlinedButton(onClick = { typeMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(selectedType.title)
                    }
                    DropdownMenu(expanded = typeMenuExpanded, onDismissRequest = { typeMenuExpanded = false }) {
                        BookType.entries.forEach { type ->
                            DropdownMenuItem(text = { Text(type.title) }, onClick = {
                                selectedType = type
                                typeMenuExpanded = false
                            })
                        }
                    }
                }
                Text("واحد پول پایه", style = MaterialTheme.typography.labelLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedUnit == "TOMAN", onClick = { selectedUnit = "TOMAN" })
                    Text("تومان")
                    Spacer(Modifier.size(16.dp))
                    RadioButton(selected = selectedUnit == "RIAL", onClick = { selectedUnit = "RIAL" })
                    Text("ریال")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(name, selectedType, selectedUnit) }, enabled = name.isNotBlank()) {
                Text("ایجاد دفتر")
            }
        },
        dismissButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
