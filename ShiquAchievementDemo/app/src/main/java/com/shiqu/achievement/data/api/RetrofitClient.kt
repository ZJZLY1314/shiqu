package com.shiqu.achievement.data.api

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit客户端管理类
 * 负责创建和配置Retrofit实例，添加必要的拦截器
 */
object RetrofitClient {
    
    private const val BASE_URL = "https://shiqu.zhilehuo.com/"
    private const val COOKIE_VALUE = "sid=8KkTk2PVpjCGeohbsWzy+3nbS14+A0302jlbFhzW4eY"
    
    /**
     * Cookie拦截器
     * 为所有请求添加必需的Cookie认证信息
     */
    private val cookieInterceptor = Interceptor { chain ->
        val original = chain.request()
        val request = original.newBuilder()
            .header("Cookie", COOKIE_VALUE)
            .method(original.method, original.body)
            .build()
        chain.proceed(request)
    }
    
    /**
     * 日志拦截器
     * 用于调试，打印网络请求和响应信息
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    /**
     * OkHttpClient实例
     * 配置超时时间和拦截器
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
     * 配置基础URL和转换器
     */
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    /**
     * API服务实例
     */
    val apiService: ApiService = retrofit.create(ApiService::class.java)
}
