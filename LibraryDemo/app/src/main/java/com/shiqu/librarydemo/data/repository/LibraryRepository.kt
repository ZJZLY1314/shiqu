package com.shiqu.librarydemo.data.repository

import com.shiqu.librarydemo.data.model.Article
import com.shiqu.librarydemo.data.model.ArticleData
import com.shiqu.librarydemo.data.model.ArticleListResponse
import com.shiqu.librarydemo.data.model.ArticleType
import com.shiqu.librarydemo.data.model.ArticleTypeResponse
import com.shiqu.librarydemo.data.model.Lexile
import com.shiqu.librarydemo.data.model.LexileResponse
import com.shiqu.librarydemo.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 数据仓库类
 * 负责处理数据的获取和缓存逻辑
 */
class LibraryRepository {

    private val apiService = RetrofitClient.apiService
    private val useMockData = true // 使用模拟数据

    /**
     * 获取文章分类列表
     * @return Result包装的ArticleTypeResponse
     */
    suspend fun getArticleTypeList(): Result<ArticleTypeResponse> = withContext(Dispatchers.IO) {
        if (useMockData) {
            // 返回模拟数据
            Result.success(getMockArticleTypeResponse())
        } else {
            try {
                val response = apiService.getArticleTypeList()
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取分类列表失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * 获取难度值列表
     * @return Result包装的LexileResponse
     */
    suspend fun getLexileList(): Result<LexileResponse> = withContext(Dispatchers.IO) {
        if (useMockData) {
            // 返回模拟数据
            Result.success(getMockLexileResponse())
        } else {
            try {
                val response = apiService.getLexileList()
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取难度值列表失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * 获取文章列表
     * @param lexile 难度值
     * @param typeId 分类id
     * @param page 页码
     * @param size 每页数量
     * @return Result包装的ArticleListResponse
     */
    suspend fun getArticleList(
        lexile: Int? = null,
        typeId: Int? = null,
        page: Int = 1,
        size: Int = 10
    ): Result<ArticleListResponse> = withContext(Dispatchers.IO) {
        if (useMockData) {
            // 返回模拟数据
            Result.success(getMockArticleListResponse(typeId, lexile))
        } else {
            try {
                val response = apiService.getArticleList(lexile, typeId, page, size)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取文章列表失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * 模拟文章分类响应数据
     */
    private fun getMockArticleTypeResponse(): ArticleTypeResponse {
        return ArticleTypeResponse(
            code = 0,
            data = listOf(
                ArticleType(1, "人工智能", null, true),
                ArticleType(2, "前沿技术", null, false),
                ArticleType(3, "太空宇宙", null, false),
                ArticleType(4, "生物医疗", null, false),
                ArticleType(5, "自然科学", null, false),
                ArticleType(6, "环境生态", null, false),
                ArticleType(7, "历史文化", null, false),
                ArticleType(8, "艺术文学", null, false),
                ArticleType(9, "休闲生活", null, false),
                ArticleType(10, "社会现象", null, false),
                ArticleType(11, "成长教育", null, false),
                ArticleType(12, "心理情感", null, false),
                ArticleType(13, "动物趣闻", null, false),
                ArticleType(14, "传统文化", null, false)
            ),
            msg = "请求成功"
        )
    }

    /**
     * 模拟难度值响应数据
     */
    private fun getMockLexileResponse(): LexileResponse {
        return LexileResponse(
            code = 0,
            data = listOf(5,10,15,20,25,30,35,40,45,50,55,60,65,70,75,80,85,90,95,100,105,110,115,120,125,130,135,140,145,150,155,160,165,170,175,180,185,190,195,200,205,210,215,220,225,230,235,240,245,250,255,260,265,270,275,280,285,290,295,300,305,310,315,320,325,330,335,340,345,350,355,360,365,370,375,380,385,390,395,400,405,410,415,420,425,430,435,440,445,450,455,460,465,470,475,480,485,490,495,500,505,510,515,520,525,530,535,540,545,550,555,560,565,570,575,580,585,590,595,600,605,610,615,620,625,630,635,640,645,650,655,660,665,670,675,680,685,690,695,700,705,710,715,720,725,730,735,740,745,750,755,760,765,770,775,780,785,790,795),
            msg = "请求成功"
        )
    }

    /**
     * 模拟文章列表响应数据
     */
    private fun getMockArticleListResponse(typeId: Int?, lexile: Int?): ArticleListResponse {
        val articles = mutableListOf<Article>()
        
        // 根据分类ID生成不同的模拟文章
        val categoryName = when (typeId) {
            1 -> "人工智能"
            2 -> "前沿技术"
            3 -> "太空宇宙"
            4 -> "生物医疗"
            5 -> "自然科学"
            6 -> "环境生态"
            7 -> "历史文化"
            8 -> "艺术文学"
            9 -> "休闲生活"
            10 -> "社会现象"
            11 -> "成长教育"
            12 -> "心理情感"
            13 -> "动物趣闻"
            14 -> "传统文化"
            else -> "人工智能"
        }
        
        for (i in 1..20) { // 生成更多文章，以便筛选
            val articleLexile = if (lexile != null) {
                lexile // 如果指定了难度值，使用指定的难度值
            } else {
                (5 + i * 10) % 800 + 5 // 否则生成随机难度
            }
            
            articles.add(
                Article(
                    id = i,
                    title = "${categoryName}文章 $i",
                    cover = null,
                    lexile = Lexile(articleLexile),
                    wordCount = 500 + i * 50,
                    readTime = 5 + i,
                    categoryName = categoryName,
                    status = 1,
                    statusText = "已发布"
                )
            )
        }
        
        // 如果指定了难度值，筛选出难度值匹配的文章
        val filteredArticles = if (lexile != null) {
            articles.filter { it.lexile?.lexile == lexile }
        } else {
            articles
        }
        
        // 只返回前10篇文章（模拟分页）
        val paginatedArticles = filteredArticles.take(10)
        
        return ArticleListResponse(
            code = 0,
            data = ArticleData(
                records = paginatedArticles,
                total = filteredArticles.size,
                size = 10,
                current = 1,
                pages = (filteredArticles.size + 9) / 10 // 计算总页数
            ),
            msg = "请求成功"
        )
    }
}