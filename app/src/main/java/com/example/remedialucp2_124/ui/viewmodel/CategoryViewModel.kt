package com.example.remedialucp2_124.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.remedialucp2_124.data.entity.Category
import com.example.remedialucp2_124.data.repository.CategoryRepository
import com.example.remedialucp2_124.data.repository.CategoryDeletionResult
import com.example.remedialucp2_124.data.repository.CategoryDeletionOption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for Category operations
 */
data class CategoryUiState(
    val categories: List<Category> = emptyList(),
    val rootCategories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val subCategories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showDeletionDialog: Boolean = false,
    val deletionEligibility: CategoryDeletionResult? = null
)

/**
 * ViewModel for Category management with hierarchical support
 */
@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()
    
    init {
        loadCategories()
    }
    
    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getAllCategories()
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { categories ->
                    _uiState.update { it.copy(categories = categories, isLoading = false) }
                }
        }
        
        viewModelScope.launch {
            categoryRepository.getRootCategories()
                .collect { rootCategories ->
                    _uiState.update { it.copy(rootCategories = rootCategories) }
                }
        }
    }
    
    fun loadAllCategories() {
        loadCategories()
    }
    
    fun selectCategory(categoryId: Long) {
        viewModelScope.launch {
            val category = categoryRepository.getCategoryById(categoryId)
            _uiState.update { it.copy(selectedCategory = category) }
            
            if (category != null) {
                loadSubCategories(categoryId)
            }
        }
    }
    
    private fun loadSubCategories(parentId: Long) {
        viewModelScope.launch {
            categoryRepository.getSubCategories(parentId)
                .collect { subCategories ->
                    _uiState.update { it.copy(subCategories = subCategories) }
                }
        }
    }
    
    fun insertCategory(category: Category) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val result = categoryRepository.insertCategory(category)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Kategori berhasil ditambahkan",
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message,
                            successMessage = null
                        )
                    }
                }
            )
        }
    }
    
    fun updateCategory(category: Category) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val result = categoryRepository.updateCategory(category)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Kategori berhasil diperbarui",
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message,
                            successMessage = null
                        )
                    }
                }
            )
        }
    }
    
    fun checkDeletionEligibility(categoryId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val eligibility = categoryRepository.checkCategoryDeletionEligibility(categoryId)
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    deletionEligibility = eligibility,
                    showDeletionDialog = true
                )
            }
        }
    }
    
    fun deleteCategory(categoryId: Long, option: CategoryDeletionOption) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, showDeletionDialog = false) }
            
            val result = categoryRepository.deleteCategory(categoryId, option)
            
            when (result) {
                is CategoryDeletionResult.Success -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Kategori berhasil dihapus",
                            errorMessage = null,
                            deletionEligibility = null
                        )
                    }
                }
                is CategoryDeletionResult.HasBorrowedBooks -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = "Tidak dapat menghapus: ${result.borrowedCount} buku sedang dipinjam",
                            successMessage = null,
                            deletionEligibility = null
                        )
                    }
                }
                is CategoryDeletionResult.Error -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            successMessage = null,
                            deletionEligibility = null
                        )
                    }
                }
            }
        }
    }
    
    fun dismissDeletionDialog() {
        _uiState.update { it.copy(showDeletionDialog = false, deletionEligibility = null) }
    }
    
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
