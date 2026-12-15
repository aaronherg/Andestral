package com.gooservis.andestral.shared

actual fun getInitialUrl(): String? = ActivityProvider.currentActivity?.intent?.dataString
