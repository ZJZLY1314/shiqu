package com.shiqu.librarydemo.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.shiqu.librarydemo.R
import com.shiqu.librarydemo.data.model.Article
import com.shiqu.librarydemo.databinding.ItemArticleBinding

/**
 * 文章列表适配器
 * 用于右侧主文章列表展示
 */
class ArticleAdapter(
    private val onItemClick: (Article) -> Unit
) : RecyclerView.Adapter<ArticleAdapter.ViewHolder>() {

    private var items = listOf<Article>()

    /**
     * 更新数据
     * @param newItems 新的文章列表
     */
    fun submitList(newItems: List<Article>) {
        items = newItems
        notifyDataSetChanged()
    }

    /**
     * 添加更多数据（用于分页加载）
     * @param moreItems 要添加的文章列表
     */
    fun addItems(moreItems: List<Article>) {
        val oldSize = items.size
        items = items + moreItems
        notifyItemRangeInserted(oldSize, moreItems.size)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemArticleBinding.inflate(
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
        private val binding: ItemArticleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        /**
         * 绑定数据到视图
         * @param article 文章数据
         */
        fun bind(article: Article) {
            binding.apply {
                // 设置文章标题
                tvTitle.text = article.title

                // 设置难度值
                tvLexile.text = "难度: ${article.lexile?.lexile ?: 0}"

                // 设置阅读字数
                tvWordCount.text = "${article.wordCount}词"

                // 加载封面图片
                Glide.with(ivCover.context)
                    .load(article.cover)
                    .transform( RoundedCorners(16))
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .into(ivCover)

                // 设置状态标签
                if (!article.statusText.isNullOrEmpty()) {
                    tvStatus.text = article.statusText
                    tvStatus.visibility = android.view.View.VISIBLE

                    // 根据状态设置不同的背景色
                    when (article.statusText) {
                        "体验生活" -> tvStatus.setBackgroundResource(R.drawable.bg_status_blue)
                        "仿生复制" -> tvStatus.setBackgroundResource(R.drawable.bg_status_orange)
                        "成长教育" -> tvStatus.setBackgroundResource(R.drawable.bg_status_green)
                        else -> tvStatus.setBackgroundResource(R.drawable.bg_status_blue)
                    }
                } else {
                    tvStatus.visibility = android.view.View.GONE
                }

                // 点击事件
                root.setOnClickListener {
                    onItemClick(article)
                }
            }
        }
    }
}