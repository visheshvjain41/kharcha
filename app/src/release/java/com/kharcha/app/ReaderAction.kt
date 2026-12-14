package com.kharcha.app

import android.app.Activity

internal fun readerAction(@Suppress("UNUSED_PARAMETER") activity: Activity): (() -> Unit)? = null

internal fun readerIsActive(@Suppress("UNUSED_PARAMETER") activity: Activity) = false
