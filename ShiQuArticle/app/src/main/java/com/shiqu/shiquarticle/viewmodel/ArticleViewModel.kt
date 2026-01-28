package com.shiqu.shiquarticle.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import android.os.Handler
import android.os.Looper

/**
 * 文章ViewModel
 */
class ArticleViewModel : ViewModel() {
    // 状态管理
    val currentPage = mutableStateOf(1)
    val totalPages = mutableStateOf(5)
    val isLoading = mutableStateOf(false)
    val error = mutableStateOf<String?>(null)
    val isPlaying = mutableStateOf(false)
    val currentWordIndex = mutableStateOf(0)

    // 页面内容
    data class PageData(
        val content: String,
        val imageUrl: String,
        val audioUrl: String,
        val words: List<String>
    )

    val pageContents = listOf(
        PageData(
            content = "在很久很久以前的天空上，住着十个太阳兄弟。他们每天都很开心地轮流出来照耀大地，给大地带来温暖和光明。但是有一天，他们觉得一起出来玩会更有趣，于是，十个太阳兄弟就一起升上了天空。",
            imageUrl = "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=sun%20brothers%20in%20sky%2C%20cartoon%20style%2C%20colorful%2C%20happy%20expression&image_size=square",
            audioUrl = "",
            words = listOf("在", "很久很久以前", "的天空上", "，", "住着", "十个", "太阳兄弟", "。", "他们", "每天", "都", "很开心地", "轮流", "出来", "照耀", "大地", "，", "给", "大地", "带来", "温暖", "和", "光明", "。", "但是", "有一天", "，", "他们", "觉得", "一起", "出来", "玩", "会", "更", "有趣", "，", "于是", "，", "十个", "太阳兄弟", "就", "一起", "升上了", "天空", "。")
        ),
        PageData(
            content = "十个太阳一起出来，大地变得非常炎热。江河湖海都干涸了，草木都枯萎了，人们热得喘不过气来，连动物也都躲了起来。",
            imageUrl = "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=land%20dried%20up%2C%20plants%20withered%2C%20people%20suffering%2C%20cartoon%20style&image_size=square",
            audioUrl = "",
            words = listOf("十个", "太阳", "一起", "出来", "，", "大地", "变得", "非常", "炎热", "。", "江河湖海", "都", "干涸了", "，", "草木", "都", "枯萎了", "，", "人们", "热得", "喘不过气来", "，", "连", "动物", "也", "都", "躲了起来", "。")
        ),
        PageData(
            content = "这时，一个名叫后羿的英雄站了出来。他力大无穷，擅长射箭。他决定射下多余的太阳，拯救苍生。",
            imageUrl = "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=hero%20Houyi%20with%20bow%2C%20ready%20to%20shoot%2C%20cartoon%20style%2C%20brave%20expression&image_size=square",
            audioUrl = "",
            words = listOf("这时", "，", "一个", "名叫", "后羿", "的", "英雄", "站了出来", "。", "他", "力大无穷", "，", "擅长", "射箭", "。", "他", "决定", "射下", "多余的", "太阳", "，", "拯救", "苍生", "。")
        ),
        PageData(
            content = "后羿登上了一座高山，拉开了万斤重的弓，搭上了千斤重的箭，瞄准了天空中的太阳。他一口气射下了九个太阳，只留下了一个。",
            imageUrl = "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Houyi%20shooting%20suns%2C%20one%20by%20one%2C%20cartoon%20style%2C%20dynamic%20scene&image_size=square",
            audioUrl = "",
            words = listOf("后羿", "登上了", "一座", "高山", "，", "拉开了", "万斤重的", "弓", "，", "搭上了", "千斤重的", "箭", "，", "瞄准了", "天空中", "的", "太阳", "。", "他", "一口气", "射下了", "九个", "太阳", "，", "只", "留下了", "一个", "。")
        ),
        PageData(
            content = "天空中只剩下一个太阳，大地恢复了正常。江河湖海又有了水，草木重新发芽，人们又过上了幸福的生活。后羿因此成为了人们心中的英雄。",
            imageUrl = "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=people%20celebrating%2C%20happy%20expression%2C%20green%20plants%2C%20blue%20sky%2C%20cartoon%20style&image_size=square",
            audioUrl = "",
            words = listOf("天空中", "只", "剩下", "一个", "太阳", "，", "大地", "恢复了", "正常", "。", "江河湖海", "又", "有了", "水", "，", "草木", "重新", "发芽", "，", "人们", "又", "过上了", "幸福的", "生活", "。", "后羿", "因此", "成为了", "人们", "心中的", "英雄", "。")
        )
    )

    /**
     * 加载文章详情
     */
    fun loadArticleDetail() {
        isLoading.value = true
        error.value = null
        // 模拟加载延迟
        Thread {
            Thread.sleep(500)
            isLoading.value = false
        }.start()
    }

    /**
     * 下一页
     */
    fun nextPage() {
        if (currentPage.value < totalPages.value) {
            currentPage.value++
            currentWordIndex.value = 0
        }
    }

    /**
     * 上一页
     */
    fun previousPage() {
        if (currentPage.value > 1) {
            currentPage.value--
            currentWordIndex.value = 0
        }
    }

    /**
     * 开始播放并文字跟随
     */
    fun startPlayback() {
        isPlaying.value = true
        
        Thread {
            val mainHandler = Handler(Looper.getMainLooper())
            
            // 从当前页开始播放
            var pageIndex = currentPage.value - 1
            
            while (pageIndex < pageContents.size && isPlaying.value) {
                val currentPageData = pageContents[pageIndex]
                val content = currentPageData.content
                
                // 播放当前页的文字（逐字）
                for (i in content.indices) {
                    if (!isPlaying.value) break
                    
                    Thread.sleep(200) // 调整速度，更接近参考效果
                    mainHandler.post {
                        currentPage.value = pageIndex + 1
                        currentWordIndex.value = i
                    }
                }
                
                // 自动翻到下一页
                if (pageIndex < pageContents.size - 1 && isPlaying.value) {
                    pageIndex++
                    mainHandler.post {
                        currentPage.value = pageIndex + 1
                        currentWordIndex.value = 0
                    }
                } else {
                    break
                }
            }
            
            // 播放结束
            mainHandler.post {
                isPlaying.value = false
            }
        }.start()
    }
    
    /**
     * 暂停播放
     */
    fun pausePlayback() {
        isPlaying.value = false
    }
}

