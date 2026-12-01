package com.example.animalcaremalawi.di

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.animalcaremalawi.data.api.TumaSendApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import com.example.animalcaremalawi.data.repository.AuthRepositoryImpl
import com.example.animalcaremalawi.data.repository.BookingRepositoryImpl
import com.example.animalcaremalawi.data.repository.PaymentRepositoryImpl
import com.example.animalcaremalawi.data.repository.ServiceRepositoryImpl
import com.example.animalcaremalawi.data.repository.UserRepositoryImpl
import com.example.animalcaremalawi.data.repository.SmsRepositoryImpl
import com.example.animalcaremalawi.domain.repository.AuthRepository
import com.example.animalcaremalawi.domain.repository.BookingRepository
import com.example.animalcaremalawi.domain.repository.PaymentRepository
import com.example.animalcaremalawi.domain.repository.ServiceRepository
import com.example.animalcaremalawi.domain.repository.UserRepository
import com.example.animalcaremalawi.domain.repository.SmsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideEncryptedSharedPreferences(@ApplicationContext context: Context): EncryptedSharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            "animal_care_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        @ApplicationContext context: Context,
        encryptedPrefs: EncryptedSharedPreferences
    ): AuthRepository {
        return AuthRepositoryImpl(context, encryptedPrefs)
    }

    @Provides
    @Singleton
    fun provideBookingRepository(
        @ApplicationContext context: Context
    ): BookingRepository {
        return BookingRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideServiceRepository(
        @ApplicationContext context: Context
    ): ServiceRepository {
        return ServiceRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        @ApplicationContext context: Context
    ): UserRepository {
        return UserRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun providePaymentRepository(
        @ApplicationContext context: Context
    ): PaymentRepository {
        return PaymentRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideNotificationManager(
        @ApplicationContext context: Context
    ): com.example.animalcaremalawi.notification.NotificationManager {
        return com.example.animalcaremalawi.notification.NotificationManager(context)
    }

    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideTumaSendRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://gateway.tumasend.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideTumaSendApiService(retrofit: Retrofit): TumaSendApiService {
        return retrofit.create(TumaSendApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSmsRepository(
        tumaSendApiService: TumaSendApiService
    ): SmsRepository {
        return SmsRepositoryImpl(tumaSendApiService)
    }
}
