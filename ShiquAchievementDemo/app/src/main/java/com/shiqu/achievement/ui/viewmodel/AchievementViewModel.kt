package com.shiqu.achievement.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shiqu.achievement.data.model.GrowthRecordData
import com.shiqu.achievement.data.model.ThinkingAbilityData
import com.shiqu.achievement.data.repository.AchievementRepository
import kotlinx.coroutines.launch

/**
 * 成就页面ViewModel
 * 负责管理UI数据和业务逻辑，处理数据的加载和状态管理
 */
class AchievementViewModel : ViewModel() {
    
    private val repository = AchievementRepository()
    
    // 成长记录数据
    private val _growthRecordData = MutableLiveData<GrowthRecordData?>()
    val growthRecordData: LiveData<GrowthRecordData?> = _growthRecordData
    
    // 思维能力分析数据
    private val _thinkingAbilityData = MutableLiveData<ThinkingAbilityData?>()
    val thinkingAbilityData: LiveData<ThinkingAbilityData?> = _thinkingAbilityData
    
    // 加载状态
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // 错误信息
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage
    
    /**
     * 加载所有数据
     * 同时请求成长记录和思维能力分析数据
     */
    fun loadAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                // 并发请求两个接口
                val growthResponse = repository.getGrowthRecord()
                val abilityResponse = repository.getThinkingAbility()
                
                if (growthResponse?.code == 200) {
                    _growthRecordData.value = growthResponse.data
                } else {
                    _errorMessage.value = "获取成长记录失败: ${growthResponse?.msg ?: "未知错误"}"
                }
                
                if (abilityResponse?.code == 200) {
                    _thinkingAbilityData.value = abilityResponse.data
                } else {
                    _errorMessage.value = "获取思维能力数据失败: ${abilityResponse?.msg ?: "未知错误"}"
                }
                
            } catch (e: Exception) {
                _errorMessage.value = "网络请求失败: ${e.message}"
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
