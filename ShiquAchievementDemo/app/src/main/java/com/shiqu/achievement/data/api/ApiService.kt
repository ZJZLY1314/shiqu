package com.shiqu.achievement.data.api

import com.shiqu.achievement.data.model.GrowthRecordResponse
import com.shiqu.achievement.data.model.ThinkingAbilityResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API服务接口
 * 定义所有网络请求方法
 */
interface ApiService {
    
    /**
     * 获取成长记录数据
     * @param type 1=近一个月，0=全部
     * @return 成长记录响应数据
     */
    @GET("math/growth/getAllInfo")
    suspend fun getGrowthRecord(@Query("type") type: Int = 0): GrowthRecordResponse
    
    /**
     * 获取思维能力分析数据
     * @return 思维能力分析响应数据
     */
    @GET("math/achieve/getLevelAchieve")
    suspend fun getThinkingAbility(): ThinkingAbilityResponse
}
