package com.example.remedialucp2_124.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.remedialucp2_124.data.entity.Book
import com.example.remedialucp2_124.data.entity.BookCopy
import com.example.remedialucp2_124.data.entity.Author
import com.example.remedialucp2_124.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for Book operations
 */
data class BookUiState(
    val books: List<Book> = emptyList(),
    val selectedBook: Book? = null,
    val bookCopies: List<BookCopy> = emptyList(),
    val authors: List<Author> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

/**
 * ViewModel for Book management
 */
@HiltViewModel
class BookViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(BookUiState())
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    
    init {
        loadBooks()
    }
    
    private fun loadBooks() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        bookRepository.getAllBooks()
                    } else {
                        bookRepository.searchBooks(query)
                    }
                }
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { books ->
                    _uiState.update { it.copy(books = books, isLoading = false) }
                }
        }
    }
    
    fun searchBooks(query: String) {
        _searchQuery.value = query
        _uiState.update { it.copy(searchQuery = query, isLoading = true) }
    }
    
    fun selectBook(bookId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val book = bookRepository.getBookById(bookId)
            
            // Load book copies
            bookRepository.getCopiesForBook(bookId).collect { copies ->
                _uiState.update { state ->
                    state.copy(
                        selectedBook = book,
                        bookCopies = copies,
                        isLoading = false
                    )
                }
            }
            
            // Load authors
            bookRepository.getAuthorsForBook(bookId).collect { authors ->
                _uiState.update { it.copy(authors = authors) }
            }
        }
    }
    
    fun insertBook(book: Book, authorIds: List<Long>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val result = bookRepository.insertBook(book, authorIds)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Buku berhasil ditambahkan",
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
    
    fun updateBook(book: Book) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val result = bookRepository.updateBook(book)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Buku berhasil diperbarui",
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
    
    fun deleteBook(bookId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val result = bookRepository.softDeleteBook(bookId)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Buku berhasil dihapus",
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
    
    fun addBookCopy(bookCopy: BookCopy) {
        viewModelScope.launch {
            val result = bookRepository.insertBookCopy(bookCopy)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(successMessage = "Salinan buku berhasil ditambahkan")
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
            )
        }
    }
    
    fun updateBookCopy(bookCopy: BookCopy) {
        viewModelScope.launch {
            val result = bookRepository.updateBookCopy(bookCopy)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(successMessage = "Salinan buku berhasil diperbarui")
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
            )
        }
    }
    
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
