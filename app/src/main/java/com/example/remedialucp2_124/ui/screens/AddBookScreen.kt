@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.remedialucp2_124.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.remedialucp2_124.data.entity.Author
import com.example.remedialucp2_124.data.entity.Book
import com.example.remedialucp2_124.data.entity.Category
import com.example.remedialucp2_124.ui.viewmodel.BookViewModel
import com.example.remedialucp2_124.ui.viewmodel.CategoryViewModel

/**
 * Screen for adding a new book
 */
@Composable
fun AddBookScreen(
    onNavigateBack: () -> Unit,
    bookId: Long? = null,
    bookViewModel: BookViewModel = hiltViewModel(),
    categoryViewModel: CategoryViewModel = hiltViewModel()
) {
    val categoryState by categoryViewModel.uiState.collectAsState()
    val bookState by bookViewModel.uiState.collectAsState()
    
    var title by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var publisher by remember { mutableStateOf("") }
    var publicationYear by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    
    // Load categories when screen opens
    LaunchedEffect(Unit) {
        categoryViewModel.loadAllCategories()
    }

    // Load book data if editing
    LaunchedEffect(bookId) {
        if (bookId != null) {
            bookViewModel.selectBook(bookId)
        }
    }

    // Populate fields when book data is loaded
    LaunchedEffect(bookState.selectedBook) {
        if (bookId != null && bookState.selectedBook != null && bookState.selectedBook!!.bookId == bookId) {
            val book = bookState.selectedBook!!
            title = book.title
            isbn = book.isbn
            publisher = book.publisher
            publicationYear = book.publicationYear.toString()
            description = book.description
            selectedCategoryId = book.categoryId
        }
    }
    
    // Navigate back on success
    LaunchedEffect(bookState.successMessage) {
        if (bookState.successMessage != null) {
            onNavigateBack()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (bookId == null) "Tambah Buku Baru" else "Edit Buku") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ... (rest of the fields remain the same until button) ...
            
            // Error message
            item {
                bookState.errorMessage?.let { error ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                error,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { bookViewModel.clearMessages() }) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup")
                            }
                        }
                    }
                }
            }
            
            // Title field
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Buku *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Book, contentDescription = null) }
                )
            }
            
            // ISBN field
            item {
                OutlinedTextField(
                    value = isbn,
                    onValueChange = { isbn = it },
                    label = { Text("ISBN *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("978-3-16-148410-0") },
                    leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) }
                )
            }
            
            // Publisher field
            item {
                OutlinedTextField(
                    value = publisher,
                    onValueChange = { publisher = it },
                    label = { Text("Penerbit *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) }
                )
            }
            
            // Publication Year field
            item {
                OutlinedTextField(
                    value = publicationYear,
                    onValueChange = { 
                        if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                            publicationYear = it
                        }
                    },
                    label = { Text("Tahun Terbit *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("2024") },
                    leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) }
                )
            }
            
            // Category dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = showCategoryDropdown,
                    onExpandedChange = { showCategoryDropdown = !showCategoryDropdown }
                ) {
                    OutlinedTextField(
                        value = categoryState.categories.find { it.categoryId == selectedCategoryId }?.name ?: "Tanpa Kategori",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryDropdown) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) }
                    )
                    ExposedDropdownMenu(
                        expanded = showCategoryDropdown,
                        onDismissRequest = { showCategoryDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Tanpa Kategori") },
                            onClick = {
                                selectedCategoryId = null
                                showCategoryDropdown = false
                            }
                        )
                        categoryState.categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    selectedCategoryId = category.categoryId
                                    showCategoryDropdown = false
                                }
                            )
                        }
                    }
                }
            }
            
            // Description field
            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    leadingIcon = { 
                        Icon(
                            Icons.Default.Description, 
                            contentDescription = null
                        ) 
                    }
                )
            }
            
            // Save button
            item {
                Button(
                    onClick = {
                        val year = publicationYear.toIntOrNull() ?: 0
                        val book = Book(
                            bookId = bookId ?: 0,
                            title = title,
                            isbn = isbn,
                            publisher = publisher,
                            publicationYear = year,
                            description = description,
                            categoryId = selectedCategoryId
                        )
                        
                        if (bookId == null) {
                            bookViewModel.insertBook(book, emptyList())
                        } else {
                            bookViewModel.updateBook(book)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = title.isNotBlank() && 
                             isbn.isNotBlank() && 
                             publisher.isNotBlank() && 
                             publicationYear.isNotBlank() &&
                             !bookState.isLoading
                ) {
                    if (bookState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Icon(if (bookId == null) Icons.Default.Save else Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (bookId == null) "Simpan Buku" else "Update Buku")
                }
            }
            
            // Helper text
            item {
                Text(
                    text = "* Wajib diisi",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
