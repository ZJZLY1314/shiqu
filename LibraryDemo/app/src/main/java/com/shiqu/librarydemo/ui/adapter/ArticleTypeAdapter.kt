package com.shiqu.librarydemo.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.shiqu.librarydemo.R
import com.shiqu.librarydemo.data.model.ArticleType
import com.shiqu.librarydemo.databinding.ItemArticleTypeBinding

/**
 * 文章分类列表适配器
 * 用于左侧分类列表展示
 */
class ArticleTypeAdapter(
    private val onItemClick: (ArticleType) -> Unit
) : RecyclerView.Adapter<ArticleTypeAdapter.ViewHolder>() {
    
    private var items = listOf<ArticleType>()
    
    /**
     * 更新数据
     * @param newItems 新的分类列表
     */
    fun submitList(newItems: List<ArticleType>) {
        items = newItems
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemArticleTypeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }
    
    override fun getItemCount(): Int = items.size
    
    inner class ViewHolder(
        private val binding: ItemArticleTypeBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        /**
         * 绑定数据到视图
         * @param item 分类数据
         */
        fun bind(item: ArticleType) {
            binding.apply {
                tvTypeName.text = item.typeName
                
                // 设置选中状态样式
                if (item.isSelected) {
                    tvTypeName.setTextColor(root.context.getColor(R.color.color_1E90FF))
                    viewIndicator.setBackgroundColor(root.context.getColor(R.color.color_1E90FF))
                } else {
                    tvTypeName.setTextColor(root.context.getColor(R.color.color_333333))
                    viewIndicator.setBackgroundColor(root.context.getColor(R.color.transparent))
                }
                
                // 点击事件
                root.setOnClickListener {
                    onItemClick(item)
                }
            }
        }
    }
}
