package com.shiqu.librarydemo.data.model

import com.google.gson.annotations.SerializedName

/**
 * 难度值数据模型
 * 用于顶部难度值选择展示
 */
data class LexileResponse(
    @SerializedName("code")
    val code: Int = 0,
    
    @SerializedName("data")
    val data: List<Int>? = null,
    
    @SerializedName("msg")
    val msg: String? = null
)
