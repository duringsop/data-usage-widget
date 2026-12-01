package com.s26fe.datausagewidget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * 15분마다 실행되지만, 밤 20:00 ~ 다음날 오전 06:30에는 자동 갱신을 건너뜁니다.
 */
class DataUsageRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (DataUsageRepository.isQuietHours()) {
            return Result.success()
        }
        DataUsageWidget().updateAll(applicationContext)
        return Result.success()
    }
}
