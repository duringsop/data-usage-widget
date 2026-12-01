package com.s26fe.datausagewidget

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 위젯을 한 번 터치하면 즉시 갱신하고 안내 토스트를 띄웁니다.
 * (야간 시간대에도 사용자가 직접 터치하면 즉시 갱신됩니다.)
 */
class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        DataUsageWidget().updateAll(context)
        withContext(Dispatchers.Main) {
            Toast.makeText(
                context,
                "데이터 사용량을 갱신하였습니다",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
