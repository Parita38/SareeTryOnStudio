package com.example.sareesstudio.utils

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import kotlin.math.abs

class SwipeGestureListener(val context: Context, val onSwipeUp: () -> Unit, val onSwipeDown: () -> Unit) : GestureDetector.SimpleOnGestureListener() {

    private val SWIPE_THRESHOLD = 100
    private val SWIPE_VELOCITY_THRESHOLD = 100

    override fun onFling(
        e1: MotionEvent?,
        e2: MotionEvent,
        velocityX: Float,
        velocityY: Float
    ): Boolean {
        if (e1 == null || e2 == null) return false
        val diffY = e2.y - e1.y
        val diffX = e2.x - e1.x

        return when {
            // Swipe Down (from top to bottom)
            diffY > SWIPE_THRESHOLD && abs(velocityY) > SWIPE_VELOCITY_THRESHOLD -> {
                onSwipeDown()
                true
            }
            // Swipe Up (from bottom to top)
            diffY < -SWIPE_THRESHOLD && abs(velocityY) > SWIPE_VELOCITY_THRESHOLD -> {
                onSwipeUp()
                true
            }
            else -> false
        }
    }
}
