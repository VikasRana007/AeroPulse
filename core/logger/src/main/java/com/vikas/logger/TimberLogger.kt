package com.vikas.logger

import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimberLogger @Inject constructor() : AppLogger {

    override fun d(tag: String, message: String, throwable: Throwable?) {
        Timber.tag(tag).d(throwable, message)
    }

    override fun i(tag: String, message: String, throwable: Throwable?) {
        Timber.tag(tag).i(throwable, message)
    }

    override fun w(tag: String, message: String, throwable: Throwable?) {
        Timber.tag(tag).w(throwable, message)
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        Timber.tag(tag).e(throwable, message)
    }
}
