package com.example.sareesstudio.utils

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class MarginDecoration(private val space: Int) : RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view) // Item position

        // Add space to all items
        outRect.left = space
        outRect.right = space
        outRect.top = space
        outRect.bottom = space

        // Add extra spacing for the first item
        if (position == 0) {
            outRect.top = space // Add space above the first item
        }

        // Optionally, handle the last item
        if (position == state.itemCount - 1) {
            outRect.bottom = space // Add space below the last item
        }
    }
}