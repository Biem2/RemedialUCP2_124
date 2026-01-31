@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.remedialucp2_124.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.remedialucp2_124.data.entity.Category
import com.example.remedialucp2_124.data.repository.CategoryDeletionOption
import com.example.remedialucp2_124.data.repository.CategoryDeletionResult
import com.example.remedialucp2_124.ui.viewmodel.CategoryViewModel

/**
 * Screen for managing hierarchical categories
 */
@Composable
fun CategoryManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: CategoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Kategori") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Error/Success messages
            uiState.errorMessage?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Error, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(error)
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.clearMessages() }) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup")
                        }
                    }
                }
            }
            
            uiState.successMessage?.let { success ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(success)
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.clearMessages() }) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup")
                        }
                    }
                }
            }
            
            // Category list
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = "Kategori Utama",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    
                    items(uiState.rootCategories) { category ->
                        CategoryItem(
                            category = category,
                            onEdit = {
                                editingCategory = category
                                showEditDialog = true
                            },
                            onDelete = {
                                viewModel.checkDeletionEligibility(category.categoryId)
                            },
                            level = 0
                        )
                        
                        // Show sub-categories if this is the selected category
                        if (uiState.selectedCategory?.categoryId == category.categoryId) {
                            SubCategoriesList(
                                subCategories = uiState.subCategories,
                                onEdit = {
                                    editingCategory = it
                                    showEditDialog = true
                                },
                                onDelete = {
                                    viewModel.checkDeletionEligibility(it.categoryId)
                                },
                                level = 1
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Add Category Dialog
    if (showAddDialog) {
        AddCategoryDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, description, parentId ->
                viewModel.insertCategory(
                    Category(
                        name = name,
                        description = description,
                        parentCategoryId = parentId
                    )
                )
                showAddDialog = false
            },
            availableParents = uiState.categories
        )
    }
    
    // Edit Category Dialog
    if (showEditDialog && editingCategory != null) {
        EditCategoryDialog(
            category = editingCategory!!,
            onDismiss = {
                showEditDialog = false
                editingCategory = null
            },
            onConfirm = { updatedCategory ->
                viewModel.updateCategory(updatedCategory)
                showEditDialog = false
                editingCategory = null
            },
            availableParents = uiState.categories.filter { it.categoryId != editingCategory!!.categoryId }
        )
    }
    
    // Deletion Confirmation Dialog
    if (uiState.showDeletionDialog) {
        CategoryDeletionDialog(
            eligibility = uiState.deletionEligibility,
            onDismiss = { viewModel.dismissDeletionDialog() },
            onConfirm = { option ->
                uiState.selectedCategory?.let { category ->
                    viewModel.deleteCategory(category.categoryId, option)
                }
            }
        )
    }
}

@Composable
fun SubCategoriesList(
    subCategories: List<Category>,
    onEdit: (Category) -> Unit,
    onDelete: (Category) -> Unit,
    level: Int
) {
    subCategories.forEach { category ->
        CategoryItem(
            category = category,
            onEdit = { onEdit(category) },
            onDelete = { onDelete(category) },
            level = level
        )
    }
}

@Composable
fun CategoryItem(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    level: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (level * 24).dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (level == 0) Icons.Default.Folder else Icons.Default.SubdirectoryArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium
                )
                if (category.description.isNotBlank()) {
                    Text(
                        text = category.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long?) -> Unit,
    availableParents: List<Category>
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedParentId by remember { mutableStateOf<Long?>(null) }
    var expanded by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Kategori") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Kategori") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = availableParents.find { it.categoryId == selectedParentId }?.name ?: "Kategori Utama",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Parent Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Kategori Utama") },
                            onClick = {
                                selectedParentId = null
                                expanded = false
                            }
                        )
                        availableParents.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    selectedParentId = category.categoryId
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, description, selectedParentId) },
                enabled = name.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun EditCategoryDialog(
    category: Category,
    onDismiss: () -> Unit,
    onConfirm: (Category) -> Unit,
    availableParents: List<Category>
) {
    var name by remember { mutableStateOf(category.name) }
    var description by remember { mutableStateOf(category.description) }
    var selectedParentId by remember { mutableStateOf(category.parentCategoryId) }
    var expanded by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Kategori") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Kategori") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = availableParents.find { it.categoryId == selectedParentId }?.name ?: "Kategori Utama",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Parent Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Kategori Utama") },
                            onClick = {
                                selectedParentId = null
                                expanded = false
                            }
                        )
                        availableParents.forEach { parent ->
                            DropdownMenuItem(
                                text = { Text(parent.name) },
                                onClick = {
                                    selectedParentId = parent.categoryId
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        category.copy(
                            name = name,
                            description = description,
                            parentCategoryId = selectedParentId
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun CategoryDeletionDialog(
    eligibility: CategoryDeletionResult?,
    onDismiss: () -> Unit,
    onConfirm: (CategoryDeletionOption) -> Unit
) {
    when (eligibility) {
        is CategoryDeletionResult.Success -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Hapus Kategori") },
                text = {
                    Column {
                        Text("Pilih tindakan untuk buku dalam kategori ini:")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onConfirm(CategoryDeletionOption.SOFT_DELETE_BOOKS) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Hapus Semua Buku")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onConfirm(CategoryDeletionOption.MOVE_TO_UNCATEGORIZED) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pindahkan ke Tanpa Kategori")
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                }
            )
        }
        is CategoryDeletionResult.HasBorrowedBooks -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Tidak Dapat Menghapus") },
                text = {
                    Text("Kategori ini memiliki ${eligibility.borrowedCount} buku yang sedang dipinjam. Hapus tidak dapat dilanjutkan.")
                },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text("OK")
                    }
                },
                dismissButton = {}
            )
        }
        is CategoryDeletionResult.Error -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Error") },
                text = { Text(eligibility.message) },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text("OK")
                    }
                },
                dismissButton = {}
            )
        }
        null -> {}
    }
}
