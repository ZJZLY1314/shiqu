package com.shiqu.achievement.data.repository

import com.shiqu.achievement.data.api.RetrofitClient
import com.shiqu.achievement.data.model.GrowthRecordResponse
import com.shiqu.achievement.data.model.ThinkingAbilityResponse

/**
 * 数据仓库类
 * 负责管理数据获取逻辑，作为ViewModel和数据源之间的中间层
 */
class AchievementRepository {
    
    private val apiService = RetrofitClient.apiService
    
    /**
     * 获取成长记录数据
     * @return 成长记录响应数据，失败时返回null
     */
    suspend fun getGrowthRecord(): GrowthRecordResponse? {
        return try {
            apiService.getGrowthRecord(type = 0)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 获取思维能力分析数据
     * @return 思维能力分析响应数据，失败时返回null
     */
    suspend fun getThinkingAbility(): ThinkingAbilityResponse? {
        return try {
            apiService.getThinkingAbility()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
