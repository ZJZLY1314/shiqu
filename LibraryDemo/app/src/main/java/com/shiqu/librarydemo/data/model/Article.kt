package com.shiqu.librarydemo.data.model

import com.google.gson.annotations.SerializedName

/**
 * 文章列表数据模型
 * 用于右侧文章列表展示
 */
data class ArticleListResponse(
    @SerializedName("code")
    val code: Int = 0,
    
    @SerializedName("data")
    val data: ArticleData? = null,
    
    @SerializedName("msg")
    val msg: String? = null
)

data class ArticleData(
    @SerializedName("records")
    val records: List<Article>? = null,
    
    @SerializedName("total")
    val total: Int = 0,
    
    @SerializedName("size")
    val size: Int = 10,
    
    @SerializedName("current")
    val current: Int = 1,
    
    @SerializedName("pages")
    val pages: Int = 0
)

data class Article(
    @SerializedName("id")
    val id: Int = 0,
    
    @SerializedName("title")
    val title: String = "",
    
    @SerializedName("cover")
    val cover: String? = null,
    
    @SerializedName("lexile")
    val lexile: Lexile? = null,
    
    @SerializedName("wordCount")
    val wordCount: Int = 0,
    
    @SerializedName("readTime")
    val readTime: Int = 0,
    
    @SerializedName("categoryName")
    val categoryName: String? = null,
    
    @SerializedName("status")
    val status: Int? = null,
    
    @SerializedName("statusText")
    val statusText: String? = null
)

data class Lexile(
    @SerializedName("lexile")
    val lexile: Int = 0
)
