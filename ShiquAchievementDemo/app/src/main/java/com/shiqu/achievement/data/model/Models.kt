package com.shiqu.achievement.data.model

import com.google.gson.annotations.SerializedName

/**
 * 成长记录数据模型
 * 用于展示每日学习时长和累计答题数的统计数据
 */
data class GrowthRecordResponse(
    @SerializedName("code")
    val code: Int,
    @SerializedName("msg")
    val msg: String,
    @SerializedName("data")
    val data: GrowthRecordData?
)

data class GrowthRecordData(
    @SerializedName("studyTimeList")
    val studyTimeList: List<StudyTimeItem>?,
    @SerializedName("questionCountList")
    val questionCountList: List<QuestionCountItem>?,
    @SerializedName("totalStudyTime")
    val totalStudyTime: String?,
    @SerializedName("totalQuestionCount")
    val totalQuestionCount: Int?,
    @SerializedName("accuracy")
    val accuracy: String?
)

data class StudyTimeItem(
    @SerializedName("date")
    val date: String,
    @SerializedName("duration")
    val duration: Float  // 学习时长（分钟）
)

data class QuestionCountItem(
    @SerializedName("date")
    val date: String,
    @SerializedName("count")
    val count: Int  // 答题数量
)

/**
 * 思维能力分析数据模型
 * 用于展示不同维度的思维能力评分
 */
data class ThinkingAbilityResponse(
    @SerializedName("code")
    val code: Int,
    @SerializedName("msg")
    val msg: String,
    @SerializedName("data")
    val data: ThinkingAbilityData?
)

data class ThinkingAbilityData(
    @SerializedName("abilities")
    val abilities: List<AbilityItem>?
)

data class AbilityItem(
    @SerializedName("name")
    val name: String,
    @SerializedName("score")
    val score: Float,
    @SerializedName("maxScore")
    val maxScore: Float = 20f
)
