package com.shiqu.achievement.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.shiqu.achievement.R

/**
 * 自定义竖向进度条
 * 用于展示思维能力分析中各项能力的评分进度
 * 支持动画效果和文字标签显示
 */
class VerticalProgressBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    // 背景画笔
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.color_E8E8E8)
        style = Paint.Style.FILL
    }
    
    // 进度画笔
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.color_FF8C3A)
        style = Paint.Style.FILL
    }
    
    // 文字画笔
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.color_333333)
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }
    
    // 进度值 (0-100)
    private var progress: Float = 0f
    
    // 显示的文字
    private var progressText: String = ""
    
    // 圆角半径
    private val cornerRadius = 20f
    
    /**
     * 设置进度值
     * @param progress 进度值，范围0-100
     * @param text 显示的文字标签
     */
    fun setProgress(progress: Float, text: String = "") {
        this.progress = progress.coerceIn(0f, 100f)
        this.progressText = text
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val width = width.toFloat()
        val height = height.toFloat()
        
        // 绘制背景
        val backgroundRect = RectF(0f, 0f, width, height)
        canvas.drawRoundRect(backgroundRect, cornerRadius, cornerRadius, backgroundPaint)
        
        // 计算进度高度（从底部向上）
        val progressHeight = height * (progress / 100f)
        
        if (progressHeight > 0) {
            // 绘制进度
            val progressRect = RectF(0f, height - progressHeight, width, height)
            canvas.drawRoundRect(progressRect, cornerRadius, cornerRadius, progressPaint)
            
            // 绘制文字（在进度条顶部上方）
            if (progressText.isNotEmpty() && progressHeight > 40) {
                val textY = height - progressHeight - 20
                canvas.drawText(progressText, width / 2, textY, textPaint)
            }
        }
    }
    
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val defaultWidth = 120
        val defaultHeight = 400
        
        val width = resolveSize(defaultWidth, widthMeasureSpec)
        val height = resolveSize(defaultHeight, heightMeasureSpec)
        
        setMeasuredDimension(width, height)
    }
}
