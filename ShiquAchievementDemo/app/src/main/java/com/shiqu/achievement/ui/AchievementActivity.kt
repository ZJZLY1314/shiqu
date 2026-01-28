package com.shiqu.achievement.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.shiqu.achievement.R
import com.shiqu.achievement.databinding.ActivityAchievementBinding
import com.shiqu.achievement.ui.viewmodel.AchievementViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * 成就页面Activity
 * 横屏模式展示，包含左侧成长记录图表和右侧思维能力分析
 */
class AchievementActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAchievementBinding
    private lateinit var viewModel: AchievementViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAchievementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // 初始化ViewModel
        viewModel = ViewModelProvider(this)[AchievementViewModel::class.java]
        
        // 设置观察者
        setupObservers()
        
        // 初始化图表
        setupChart()
        
        // 初始化思维能力进度条
        setupAbilityBars()
        
        // 加载数据
        viewModel.loadAllData()
        
        // 返回按钮
        binding.btnBack.setOnClickListener {
            finish()
        }
    }
    
    /**
     * 设置数据观察者
     * 监听ViewModel中的数据变化并更新UI
     */
    private fun setupObservers() {
        // 观察成长记录数据
        viewModel.growthRecordData.observe(this) { data ->
            data?.let {
                updateChart(it)
                updateSummaryInfo(it)
            }
        }
        
        // 观察思维能力数据
        viewModel.thinkingAbilityData.observe(this) { data ->
            data?.let {
                updateAbilityBars(it)
            }
        }
        
        // 观察加载状态
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        // 观察错误信息
        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * 初始化图表基础配置
     */
    private fun setupChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(false)
            setPinchZoom(false)
            setDrawGridBackground(false)
            legend.isEnabled = true
            
            // 配置X轴
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(true)
                gridColor = Color.parseColor("#E8E8E8")
                textColor = Color.parseColor("#999999")
                textSize = 10f
                granularity = 1f
            }
            
            // 配置左侧Y轴（学习时长）
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#E8E8E8")
                textColor = Color.parseColor("#44D7B6")
                textSize = 10f
                axisMinimum = 0f
            }
            
            // 配置右侧Y轴（答题数）
            axisRight.apply {
                setDrawGridLines(false)
                textColor = Color.parseColor("#FF8C3A")
                textSize = 10f
                axisMinimum = 0f
            }
        }
    }
    
    /**
     * 更新图表数据
     * @param data 成长记录数据
     */
    private fun updateChart(data: com.shiqu.achievement.data.model.GrowthRecordData) {
        val studyTimeEntries = mutableListOf<Entry>()
        val questionCountEntries = mutableListOf<Entry>()
        val dateLabels = mutableListOf<String>()
        
        // 准备学习时长数据
        data.studyTimeList?.forEachIndexed { index, item ->
            studyTimeEntries.add(Entry(index.toFloat(), item.duration))
            dateLabels.add(formatDate(item.date))
        }
        
        // 准备答题数据
        data.questionCountList?.forEachIndexed { index, item ->
            questionCountEntries.add(Entry(index.toFloat(), item.count.toFloat()))
        }
        
        // 创建学习时长数据集
        val studyTimeDataSet = LineDataSet(studyTimeEntries, "每日学习时长（分钟）").apply {
            color = Color.parseColor("#44D7B6")
            setCircleColor(Color.parseColor("#44D7B6"))
            circleRadius = 4f
            lineWidth = 2f
            setDrawValues(false)
            mode = LineDataSet.Mode.LINEAR
            axisDependency = YAxis.AxisDependency.LEFT
        }
        
        // 创建答题数数据集
        val questionCountDataSet = LineDataSet(questionCountEntries, "累计答题数（个）").apply {
            color = Color.parseColor("#FF8C3A")
            setCircleColor(Color.parseColor("#FF8C3A"))
            circleRadius = 4f
            lineWidth = 2f
            setDrawValues(false)
            mode = LineDataSet.Mode.LINEAR
            axisDependency = YAxis.AxisDependency.RIGHT
        }
        
        // 设置图表数据
        val lineData = LineData(studyTimeDataSet, questionCountDataSet)
        binding.lineChart.data = lineData
        
        // 设置X轴标签
        binding.lineChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index >= 0 && index < dateLabels.size) {
                    dateLabels[index]
                } else ""
            }
        }
        
        binding.lineChart.invalidate()
    }
    
    /**
     * 格式化日期字符串
     * @param dateStr 原始日期字符串
     * @return 格式化后的日期字符串 (MM-dd)
     */
    private fun formatDate(dateStr: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dateStr)
            date?.let { outputFormat.format(it) } ?: dateStr
        } catch (e: Exception) {
            dateStr
        }
    }
    
    /**
     * 更新汇总信息
     * @param data 成长记录数据
     */
    private fun updateSummaryInfo(data: com.shiqu.achievement.data.model.GrowthRecordData) {
        val totalTime = data.totalStudyTime ?: "0时0分"
        val totalCount = data.totalQuestionCount ?: 0
        val accuracy = data.accuracy ?: "0.0"
        
        binding.tvSummary.text = "太棒了，截至目前，你已累计学习${totalTime}，题目总正确率为${accuracy}%，一起继续探索知识的宝库吧！"
    }
    
    /**
     * 初始化思维能力进度条
     */
    private fun setupAbilityBars() {
        // 初始状态，等待数据加载
    }
    
    /**
     * 更新思维能力进度条
     * @param data 思维能力数据
     */
    private fun updateAbilityBars(data: com.shiqu.achievement.data.model.ThinkingAbilityData) {
        data.abilities?.let { abilities ->
            // 根据返回的数据动态更新进度条
            if (abilities.size >= 5) {
                updateProgressBar(binding.progressBar1, binding.tvAbility1, abilities[0])
                updateProgressBar(binding.progressBar2, binding.tvAbility2, abilities[1])
                updateProgressBar(binding.progressBar3, binding.tvAbility3, abilities[2])
                updateProgressBar(binding.progressBar4, binding.tvAbility4, abilities[3])
                updateProgressBar(binding.progressBar5, binding.tvAbility5, abilities[4])
            }
        }
    }
    
    /**
     * 更新单个进度条
     * @param progressBar 进度条控件
     * @param textView 标签文本控件
     * @param ability 能力数据
     */
    private fun updateProgressBar(
        progressBar: com.shiqu.achievement.ui.widget.VerticalProgressBar,
        textView: android.widget.TextView,
        ability: com.shiqu.achievement.data.model.AbilityItem
    ) {
        val percentage = (ability.score / ability.maxScore * 100).coerceIn(0f, 100f)
        progressBar.setProgress(percentage, ability.score.toString())
        textView.text = ability.name
    }
}
