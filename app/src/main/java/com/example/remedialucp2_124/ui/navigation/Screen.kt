package com.example.remedialucp2_124.ui.navigation

/**
 * Navigation routes for the app
 */
sealed class Screen(val route: String) {
    object BookList : Screen("book_list")
    object BookDetail : Screen("book_detail/{bookId}") {
        fun createRoute(bookId: Long) = "book_detail/$bookId"
    }
    object AddBook : Screen("add_book")
    object EditBook : Screen("edit_book/{bookId}") {
        fun createRoute(bookId: Long) = "edit_book/$bookId"
    }
    object CategoryManagement : Screen("category_management")
    object CategoryDetail : Screen("category_detail/{categoryId}") {
        fun createRoute(categoryId: Long) = "category_detail/$categoryId"
    }
}
