package com.example.finalap2.di

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.room.Room
import com.example.finalap2.data.local.Dao.SolicitudDao
import com.example.finalap2.data.local.database.AppDatabase
import com.example.finalap2.data.repository.AuthRepositoryImpl
import com.example.finalap2.data.repository.SolicitudClienteRepositoryImpl
import com.example.finalap2.domain.repository.AuthRepository
import com.example.finalap2.domain.repository.SolicitudRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = Firebase.auth

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance()
    @Provides
    @Singleton
    fun provideCredentialManager(@ApplicationContext context: Context): CredentialManager =
        CredentialManager.create(context)

    @Provides
    @Singleton
    fun provideAuthRepository(
        auth: FirebaseAuth,
        credentialManager: CredentialManager,
        db: FirebaseFirestore
    ): AuthRepository = AuthRepositoryImpl(
        auth, credentialManager,db
    )

}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_database"
        ).build()

    @Provides
    @Singleton
    fun provideSolicitudDao(database: AppDatabase): SolicitudDao =
        database.solicitudDao()
}


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSolicitudRepository(
        impl: SolicitudClienteRepositoryImpl
    ): SolicitudRepository
}