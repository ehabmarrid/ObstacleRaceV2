package com.example.obstaclerace.logic

import android.content.Context
import android.widget.ImageView
import com.bumptech.glide.Glide

class ImageLoader private constructor(private val context: Context) {

    fun load(url: String, imageView: ImageView) {
        Glide.with(context)
            .load(url)
            .centerCrop()
            .into(imageView)
    }

    fun load(resourceId: Int, imageView: ImageView) {
        Glide.with(context)
            .load(resourceId)
            .centerCrop()
            .into(imageView)
    }

    companion object {
        @Volatile
        private var instance: ImageLoader? = null

        fun getInstance(context: Context): ImageLoader {
            return instance ?: synchronized(this) {
                instance ?: ImageLoader(context.applicationContext).also { instance = it }
            }
        }
    }
}
