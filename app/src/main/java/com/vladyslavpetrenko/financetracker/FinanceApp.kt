package com.vladyslavpetrenko.financetracker

import android.app.Application
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class FinanceApp : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        MainScope().launch {
            container.repository.addDefaultCategoriesIfEmpty()
        }
    }
}