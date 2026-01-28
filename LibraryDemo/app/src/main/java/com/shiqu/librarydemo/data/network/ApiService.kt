package com.shiqu.librarydemo.data.network

import com.shiqu.librarydemo.data.model.ArticleListResponse
import com.shiqu.librarydemo.data.model.ArticleTypeResponse
import com.shiqu.librarydemo.data.model.LexileResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API接口定义
 * 定义所有网络请求接口
 */
interface ApiService {
    
    /**
     * 获取文章分类列表（左侧列表）
     */
    @GET("englishgpt/library/articleTypeList")
    suspend fun getArticleTypeList(): Response<ArticleTypeResponse>
    
    /**
     * 获取难度值列表（顶部难度选择）
     */
    @GET("englishgpt/appArticle/selectList")
    suspend fun getLexileList(): Response<LexileResponse>
    
    /**
     * 获取文章列表（右侧主列表）
     * @param lexile 难度值
     * @param typeId 分类id（推荐阅读时传0或null，其余情况传左边列表接口的id）
     * @param page 当前请求的页数，默认1
     * @param size 每页数量，默认10
     */
    @GET("englishgpt/library/articleList")
    suspend fun getArticleList(
        @Query("lexile") lexile: Int? = null,
        @Query("typeId") typeId: Int? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): Response<ArticleListResponse>
}
