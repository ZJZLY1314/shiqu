package com.shiqu.librarydemo.ui.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shiqu.librarydemo.databinding.ActivityLibraryBinding
import com.shiqu.librarydemo.ui.adapter.ArticleAdapter
import com.shiqu.librarydemo.ui.adapter.ArticleTypeAdapter
import com.shiqu.librarydemo.ui.adapter.LexileAdapter
import com.shiqu.librarydemo.ui.viewmodel.LibraryViewModel

/**
 * 文库主页面
 * 实现左侧分类列表、顶部难度选择、右侧文章列表的展示
 * 支持下拉刷新和上拉加载更多功能
 */
class LibraryActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLibraryBinding
    private lateinit var viewModel: LibraryViewModel
    
    private lateinit var typeAdapter: ArticleTypeAdapter
    private lateinit var articleAdapter: ArticleAdapter
    private lateinit var lexileAdapter: LexileAdapter
    
    private var currentLexile: Int? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化ViewBinding
        binding = ActivityLibraryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // 初始化ViewModel
        viewModel = ViewModelProvider(this)[LibraryViewModel::class.java]
        
        // 初始化UI
        setupViews()
        setupObservers()
        
        // 加载数据
        viewModel.initialize()
    }
    
    /**
     * 初始化视图组件
     */
    private fun setupViews() {
        // 设置左侧分类列表
        setupTypeRecyclerView()
        
        // 设置右侧文章列表
        setupArticleRecyclerView()
        
        // 设置下拉刷新
        setupSwipeRefresh()
        
        // 设置难度值选择
        setupLexileRecyclerView()
    }
    
    /**
     * 设置分类列表RecyclerView
     */
    private fun setupTypeRecyclerView() {
        typeAdapter = ArticleTypeAdapter { articleType ->
            // 点击分类项
            viewModel.selectArticleType(articleType.id)
        }
        
        binding.rvTypes.apply {
            layoutManager = LinearLayoutManager(this@LibraryActivity)
            adapter = typeAdapter
        }
    }
    
    /**
     * 设置文章列表RecyclerView
     */
    private fun setupArticleRecyclerView() {
        articleAdapter = ArticleAdapter { article ->
            // 点击文章项
            Toast.makeText(this, "点击了: ${article.title}", Toast.LENGTH_SHORT).show()
        }
        
        binding.rvArticles.apply {
            layoutManager = LinearLayoutManager(this@LibraryActivity)
            adapter = articleAdapter
            
            // 添加滚动监听，实现上拉加载更多
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    
                    if (dy > 0) { // 向下滚动
                        val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                        val visibleItemCount = layoutManager.childCount
                        val totalItemCount = layoutManager.itemCount
                        val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                        
                        // 当滚动到倒数第3个item时，触发加载更多
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 3
                            && firstVisibleItemPosition >= 0
                        ) {
                            viewModel.loadMoreArticles()
                        }
                    }
                }
            })
        }
    }
    
    /**
     * 设置下拉刷新
     */
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshArticles()
        }
    }
    
    /**
     * 设置难度值选择RecyclerView
     */
    private fun setupLexileRecyclerView() {
        // 初始化为空列表，后续会通过观察者更新
        val initialLexileList = listOf<Int>()
        
        lexileAdapter = LexileAdapter(initialLexileList) {
            selectLexile(it)
        }
        
        binding.rvLexile.apply {
            layoutManager = LinearLayoutManager(this@LibraryActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = lexileAdapter
        }
    }
    
    /**
     * 选择难度值
     * @param lexile 难度值，null表示全部
     */
    private fun selectLexile(lexile: Int?) {
        currentLexile = lexile
        viewModel.selectLexile(lexile)
        lexileAdapter.updateSelectedLexile(lexile)
    }
    
    /**
     * 设置数据观察者
     */
    private fun setupObservers() {
        // 观察分类列表数据
        viewModel.articleTypes.observe(this) { types ->
            typeAdapter.submitList(types)
        }
        
        // 观察难度值列表数据
        viewModel.lexileLevels.observe(this) { lexileList ->
            // 重新创建适配器，更新数据源
            lexileAdapter = LexileAdapter(lexileList) {
                selectLexile(it)
            }
            binding.rvLexile.adapter = lexileAdapter
        }
        
        // 观察文章列表数据
        viewModel.articles.observe(this) { articles ->
            articleAdapter.submitList(articles)
        }
        
        // 观察加载状态
        viewModel.isLoading.observe(this) { isLoading ->
            binding.swipeRefresh.isRefreshing = isLoading
        }
        
        // 观察错误信息
        viewModel.errorMessage.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }
}
