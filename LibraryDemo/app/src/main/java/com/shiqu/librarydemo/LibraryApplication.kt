package com.shiqu.librarydemo

import android.app.Application

/**
 * Application类
 * 用于全局初始化
 */
class LibraryApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
    
    companion object {
        lateinit var instance: LibraryApplication
            private set
    }
}
