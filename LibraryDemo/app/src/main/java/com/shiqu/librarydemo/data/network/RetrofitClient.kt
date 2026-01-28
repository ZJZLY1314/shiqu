package com.shiqu.librarydemo.data.network

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit客户端管理类
 * 配置网络请求的基础设置，包括Cookie等
 */
object RetrofitClient {
    
    private const val BASE_URL = "https://shiqu.zhilehuo.com/"
    private const val COOKIE_VALUE = "sid=OFvEbpyl4PyKkc/cSjl2tW3g5Ga/z5DPSQRGQn8mJBs="
    
    /**
     * Cookie拦截器
     * 为所有请求添加必需的Cookie认证信息
     */
    private val cookieInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val requestWithCookie = originalRequest.newBuilder()
            .addHeader("Cookie", COOKIE_VALUE)
            .build()
        chain.proceed(requestWithCookie)
    }
    
    /**
     * 日志拦截器
     * 用于开发调试，打印网络请求详情
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /**
     * OkHttp客户端配置
     * 设置超时时间和拦截器
     */
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(cookieInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()
    
    /**
     * Retrofit实例
     * 使用单例模式，避免重复创建
     */
    private val retrofit: Retrofit by lazy {
        val gson = GsonBuilder()
            .setLenient()
            .create()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
    
    /**
     * API服务实例
     * 提供给Repository使用
     */
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
