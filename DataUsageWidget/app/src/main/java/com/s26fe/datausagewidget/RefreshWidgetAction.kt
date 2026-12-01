package com.s26fe.datausagewidget

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * 위젯을 한 번 터치하면 즉시 갱신하고,
 * Android 17/One UI 백그라운드 토스트 제한을 우회해 위젯 상단에 2.5초간
 * "데이터 사용량이 갱신 되었습니다" 문구를 직접 표시합니다.
 */
class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        DataUsageRepository.showUpdatedBannerUntilMillis = System.currentTimeMillis() + 2_500L
        DataUsageWidget().updateAll(context)

        try {
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    "데이터 사용량이 갱신 되었습니다",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (_: Exception) {
            // 최신 Android/One UI에서 백그라운드 Toast가 제한되어도 위젯 상단 문구가 정상 표시됨
        }

        delay(2_500L)
        DataUsageRepository.showUpdatedBannerUntilMillis = 0L
        DataUsageWidget().updateAll(context)
    }
}
