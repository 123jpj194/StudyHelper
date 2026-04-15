package com.qg.studuyhelper.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 网络请求客户端
 */
object RetrofitClient {
    
    private const val WEATHER_BASE_URL = "https://api.open-meteo.com/"
    //原先API我用不了，这是ai推荐的另一个天气API
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }// 日志拦截器，用于打印请求和响应体
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    // okHttpClient 配置，设置超时时间和日志拦截器

    private val retrofit = Retrofit.Builder()
        .baseUrl(WEATHER_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    // Retrofit 配置，设置基础URL和转换工厂
        val weatherApi: WeatherApiService = retrofit.create(WeatherApiService::class.java)
}
// 网络请求客户端，用于创建 Retrofit 实例
