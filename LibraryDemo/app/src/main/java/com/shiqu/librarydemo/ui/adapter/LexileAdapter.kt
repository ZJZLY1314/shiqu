package com.shiqu.librarydemo.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.shiqu.librarydemo.R

/**
 * 难度值适配器
 * 用于显示顶部水平滚动的难度值选择
 */
class LexileAdapter(
    private val lexileList: List<Int>,
    private val onLexileSelected: (Int?) -> Unit
) : RecyclerView.Adapter<LexileAdapter.LexileViewHolder>() {

    private var selectedLexile: Int? = null

    /**
     * 内部ViewHolder类
     */
    class LexileViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(R.id.tv_lexile)
    }

    /**
     * 创建ViewHolder
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LexileViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lexile, parent, false)
        return LexileViewHolder(itemView)
    }

    /**
     * 绑定ViewHolder
     */
    override fun onBindViewHolder(holder: LexileViewHolder, position: Int) {
        val lexile = lexileList[position]
        holder.textView.text = lexile.toString()

        // 设置选中状态
        holder.textView.isSelected = lexile == selectedLexile

        // 设置点击事件
        holder.textView.setOnClickListener {
            selectedLexile = lexile
            notifyDataSetChanged()
            onLexileSelected(lexile)
        }
    }

    /**
     * 获取列表项数量
     */
    override fun getItemCount(): Int = lexileList.size

    /**
     * 更新选中的难度值
     */
    fun updateSelectedLexile(lexile: Int?) {
        selectedLexile = lexile
        notifyDataSetChanged()
    }
}
