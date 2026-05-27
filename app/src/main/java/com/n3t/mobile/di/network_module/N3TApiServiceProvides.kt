package com.n3t.mobile.di.network_module

import com.n3t.mobile.data.datasources.remote.GoongApiService
import com.n3t.mobile.data.datasources.remote.N3TApiService
import com.n3t.mobile.data.datasources.remote.StationApiService
import com.n3t.mobile.di.network_module.interceptor.AuthenInterceptor
import com.n3t.mobile.di.network_module.interceptor.GoogleAndroidAppHeaderInterceptor
import com.n3t.mobile.di.network_module.interceptor.LoggerInterceptor
import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Xu ly nghiep vu cua ham providesN3TApiService. */
fun providesN3TApiService(
    factory: Gson,
    client: OkHttpClient,
): N3TApiService {
    return Retrofit.Builder()
        .baseUrl("http://192.168.2.12:8080/")
        .addConverterFactory(GsonConverterFactory.create(factory))
        .client(client)
        .build()
        .create(N3TApiService::class.java)
}

/** Xu ly nghiep vu cua ham providesBuildApiServiceHttpClient. */
fun providesBuildApiServiceHttpClient(
    authenInterceptor: AuthenInterceptor,
    loggerInterceptor: LoggerInterceptor,
): OkHttpClient {
    val builder = OkHttpClient.Builder()
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .callTimeout(10, TimeUnit.SECONDS)
    builder.addInterceptor(authenInterceptor)
    builder.addInterceptor(loggerInterceptor)
    return builder.build()
}

/** Xu ly nghiep vu cua ham providesBuildGoogleHttpClient. */
fun providesBuildGoogleHttpClient(
    googleAndroidAppHeaderInterceptor: GoogleAndroidAppHeaderInterceptor,
    loggerInterceptor: LoggerInterceptor,
): OkHttpClient {
    return OkHttpClient.Builder()
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .callTimeout(10, TimeUnit.SECONDS)
        .addInterceptor(googleAndroidAppHeaderInterceptor)
        .addInterceptor(loggerInterceptor)
        .build()
}

/** Xu ly nghiep vu cua ham providesGoongRetrofit. */
fun providesGoongRetrofit(
    factory: Gson,
    client: OkHttpClient,
): Retrofit {
    return Retrofit.Builder()
        .baseUrl("https://rsapi.goong.io/")
        .addConverterFactory(GsonConverterFactory.create(factory))
        .client(client)
        .build()
}

/** Xu ly nghiep vu cua ham providesGoongApiService. */
fun providesGoongApiService(retrofit: Retrofit): GoongApiService {
    return retrofit.create(GoongApiService::class.java)
}

/** Xu ly nghiep vu cua ham providesStationApiService. */
fun providesStationApiService(
    factory: Gson,
    client: OkHttpClient,
): StationApiService {
    return Retrofit.Builder()
        .baseUrl("http://127.0.0.1:8000/")
        .addConverterFactory(GsonConverterFactory.create(factory))
        .client(client)
        .build()
        .create(StationApiService::class.java)
}
