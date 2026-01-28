package com.shiqu.librarydemo.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shiqu.librarydemo.data.model.Article
import com.shiqu.librarydemo.data.model.ArticleType
import com.shiqu.librarydemo.data.repository.LibraryRepository
import kotlinx.coroutines.launch

/**
 * 文库页面ViewModel
 * 负责处理UI逻辑和数据管理
 */
class LibraryViewModel : ViewModel() {
    
    private val repository = LibraryRepository()
    
    // 文章分类列表
    private val _articleTypes = MutableLiveData<List<ArticleType>>()
    val articleTypes: LiveData<List<ArticleType>> = _articleTypes
    
    // 难度值列表
    private val _lexileLevels = MutableLiveData<List<Int>>()
    val lexileLevels: LiveData<List<Int>> = _lexileLevels
    
    // 文章列表
    private val _articles = MutableLiveData<List<Article>>()
    val articles: LiveData<List<Article>> = _articles
    
    // 加载状态
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // 错误信息
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    // 当前选中的分类ID
    private var currentTypeId: Int? = null
    
    // 当前选中的难度值
    private var currentLexile: Int? = null
    
    // 当前页码
    private var currentPage = 1
    
    // 是否还有更多数据
    private val _hasMore = MutableLiveData<Boolean>(true)
    val hasMore: LiveData<Boolean> = _hasMore
    
    /**
     * 初始化数据
     * 加载分类列表和难度值列表
     */
    fun initialize() {
        loadArticleTypes()
        loadLexileLevels()
    }
    
    /**
     * 加载文章分类列表
     */
    private fun loadArticleTypes() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getArticleTypeList().fold(
                onSuccess = { response ->
                    if (response.code == 0 && response.data != null) {
                        val types = response.data.toMutableList()
                        // 第一个默认选中
                        if (types.isNotEmpty()) {
                            types[0].isSelected = true
                            currentTypeId = types[0].id
                            loadArticles(isRefresh = true)
                        }
                        _articleTypes.value = types
                    } else {
                        _errorMessage.value = response.msg ?: "加载分类失败"
                    }
                    _isLoading.value = false
                },
                onFailure = { error ->
                    _errorMessage.value = "网络错误: ${error.message}"
                    _isLoading.value = false
                }
            )
        }
    }
    
    /**
     * 加载难度值列表
     */
    private fun loadLexileLevels() {
        viewModelScope.launch {
            repository.getLexileList().fold(
                onSuccess = { response ->
                    if (response.code == 0 && response.data != null) {
                        _lexileLevels.value = response.data
                    }
                },
                onFailure = { error ->
                    // 难度值加载失败不阻断主流程
                }
            )
        }
    }
    
    /**
     * 加载文章列表
     * @param isRefresh 是否是刷新操作
     */
    fun loadArticles(isRefresh: Boolean = false) {
        if (isRefresh) {
            currentPage = 1
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            repository.getArticleList(
                lexile = currentLexile,
                typeId = currentTypeId,
                page = currentPage,
                size = 10
            ).fold(
                onSuccess = { response ->
                    if (response.code == 0 && response.data != null) {
                        val newArticles = response.data.records ?: emptyList()
                        
                        if (isRefresh) {
                            _articles.value = newArticles
                        } else {
                            val currentList = _articles.value ?: emptyList()
                            _articles.value = currentList + newArticles
                        }
                        
                        // 判断是否还有更多数据
                        _hasMore.value = response.data.current < response.data.pages
                    } else {
                        _errorMessage.value = response.msg ?: "加载文章失败"
                    }
                    _isLoading.value = false
                },
                onFailure = { error ->
                    _errorMessage.value = "网络错误: ${error.message}"
                    _isLoading.value = false
                }
            )
        }
    }
    
    /**
     * 加载更多文章
     */
    fun loadMoreArticles() {
        if (_hasMore.value == true && _isLoading.value != true) {
            currentPage++
            loadArticles(isRefresh = false)
        }
    }
    
    /**
     * 刷新文章列表
     */
    fun refreshArticles() {
        loadArticles(isRefresh = true)
    }
    
    /**
     * 选择文章分类
     * @param typeId 分类ID
     */
    fun selectArticleType(typeId: Int) {
        currentTypeId = typeId
        
        // 更新选中状态
        val types = _articleTypes.value?.map { it.copy(isSelected = it.id == typeId) }
        _articleTypes.value = types
        
        // 刷新文章列表
        refreshArticles()
    }
    
    /**
     * 选择难度值
     * @param lexile 难度值
     */
    fun selectLexile(lexile: Int?) {
        currentLexile = lexile
        refreshArticles()
    }
}
