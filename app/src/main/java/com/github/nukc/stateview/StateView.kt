package com.github.nukc.stateview

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.onebitmonochrome.blacksbbox.R

class StateView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : FrameLayout(context, attrs, defStyle) {

    private val box = LinearLayout(context).also {
        it.orientation = LinearLayout.VERTICAL
        it.gravity = Gravity.CENTER
        it.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }

    private val loading = ProgressBar(context).also {
        it.layoutParams = LinearLayout.LayoutParams(dp(30), dp(30)).also { lp ->
            lp.gravity = Gravity.CENTER_HORIZONTAL
        }
    }

    private val empty = TextView(context).also {
        it.setTextColor(Color.parseColor("#8A8A8A"))
        it.textSize = 13f
        it.gravity = Gravity.CENTER
        it.setLineSpacing(dp(6).toFloat(), 1f)
        it.setText(R.string.state_empty)
    }

    init {
        isClickable = false
        isFocusable = false
        box.addView(loading)
        box.addView(empty)
        addView(box)
        showContent()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    fun setEmptyText(text: CharSequence) {
        empty.text = text
    }

    fun showEmpty() {
        box.visibility = VISIBLE
        loading.visibility = GONE
        empty.visibility = VISIBLE
    }

    fun showLoading() {
        box.visibility = VISIBLE
        loading.visibility = VISIBLE
        empty.visibility = GONE
    }

    fun showRetry() { showEmpty() }

    fun showContent() { box.visibility = GONE }
}
