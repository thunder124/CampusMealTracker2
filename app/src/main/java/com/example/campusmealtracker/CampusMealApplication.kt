package com.example.campusmealtracker

import android.app.Application

class CampusMealApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
