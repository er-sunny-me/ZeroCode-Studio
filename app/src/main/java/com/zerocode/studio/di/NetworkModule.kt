package com.zerocode.studio.di

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.zerocode.studio.data.api.EasApiService
import com.zerocode.studio.data.api.OpenAiCompatibleApiService
import com.zerocode.studio.data.api.PistonApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(90, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS) // 5 minutes for large AI generation
            .writeTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named("llm")
    fun provideLlmRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit = Retrofit.Builder()
        .baseUrl("https://api.openai.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    @Provides
    @Singleton
    @Named("eas")
    fun provideEasRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit = Retrofit.Builder()
        .baseUrl("https://api.expo.dev/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    @Provides
    @Singleton
    @Named("piston")
    fun providePistonRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit = Retrofit.Builder()
        .baseUrl("https://emkc.org/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    @Provides
    @Singleton
    fun provideOpenAiApiService(
        @Named("llm") retrofit: Retrofit
    ): OpenAiCompatibleApiService = retrofit.create(OpenAiCompatibleApiService::class.java)

    @Provides
    @Singleton
    fun provideEasApiService(
        @Named("eas") retrofit: Retrofit
    ): EasApiService = retrofit.create(EasApiService::class.java)

    @Provides
    @Singleton
    fun providePistonApiService(
        @Named("piston") retrofit: Retrofit
    ): PistonApiService = retrofit.create(PistonApiService::class.java)

    @Provides
    @Singleton
    fun provideSearchApiService(
        @Named("llm") retrofit: Retrofit
    ): com.zerocode.studio.data.api.SearchApiService = retrofit.create(com.zerocode.studio.data.api.SearchApiService::class.java)
}
