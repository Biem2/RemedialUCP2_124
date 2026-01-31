package com.example.remedialucp2_124.di

import android.content.Context
import androidx.room.Room
import com.example.remedialucp2_124.data.LibraryDatabase
import com.example.remedialucp2_124.data.dao.*
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for dependency injection
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideLibraryDatabase(
        @ApplicationContext context: Context
    ): LibraryDatabase {
        return Room.databaseBuilder(
            context,
            LibraryDatabase::class.java,
            "library_database"
        )
            .fallbackToDestructiveMigration() // For development, use proper migrations in production
            .build()
    }
    
    @Provides
    @Singleton
    fun provideBookDao(database: LibraryDatabase): BookDao {
        return database.bookDao()
    }
    
    @Provides
    @Singleton
    fun provideBookCopyDao(database: LibraryDatabase): BookCopyDao {
        return database.bookCopyDao()
    }
    
    @Provides
    @Singleton
    fun provideAuthorDao(database: LibraryDatabase): AuthorDao {
        return database.authorDao()
    }
    
    @Provides
    @Singleton
    fun provideCategoryDao(database: LibraryDatabase): CategoryDao {
        return database.categoryDao()
    }
    
    @Provides
    @Singleton
    fun provideAuditLogDao(database: LibraryDatabase): AuditLogDao {
        return database.auditLogDao()
    }
    
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setPrettyPrinting()
            .create()
    }
}
