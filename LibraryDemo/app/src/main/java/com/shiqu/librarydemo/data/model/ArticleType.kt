package com.shiqu.librarydemo.data.model

import com.google.gson.annotations.SerializedName

/**
 * 文章分类数据模型
 * 用于左侧分类列表展示
 */
data class ArticleTypeResponse(
    @SerializedName("code")
    val code: Int = 0,
    
    @SerializedName("data")
    val data: List<ArticleType>? = null,
    
    @SerializedName("msg")
    val msg: String? = null
)

data class ArticleType(
    @SerializedName("id")
    val id: Int = 0,
    
    @SerializedName("typeName")
    val typeName: String = "",
    
    @SerializedName("icon")
    val icon: String? = null,
    
    // 用于UI选中状态
    var isSelected: Boolean = false
)
