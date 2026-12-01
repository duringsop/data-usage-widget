package com.s26fe.datausagewidget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.text.NumberFormat
import java.util.Locale

class DataUsageWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = DataUsageRepository.queryCurrentMonthUsage(context)
        val gaugeBitmap = WidgetBarRenderer.renderGaugeBitmap(context, snapshot)

        provideContent {
            WidgetContent(
                context = context,
                snapshot = snapshot,
                gaugeBitmap = gaugeBitmap
            )
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        snapshot: DataUsageSnapshot,
        gaugeBitmap: android.graphics.Bitmap
    ) {
        val nf = NumberFormat.getNumberInstance(Locale.KOREA)
        val clickAction = if (snapshot.hasPermission) {
            actionRunCallback<RefreshWidgetAction>()
        } else {
            actionStartActivity(Intent(context, MainActivity::class.java))
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xE0181C20))
                .cornerRadius(24.dp)
                .clickable(clickAction)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "남은 데이터 (${snapshot.monthNumber}월)",
                    style = TextStyle(
                        color = ColorProvider(Color(0xF0FFFFFF)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = if (snapshot.hasPermission) {
                        "사용 ${nf.format(snapshot.usedMb)} MB · ${snapshot.updatedAt}"
                    } else {
                        "권한 필요"
                    },
                    style = TextStyle(
                        color = ColorProvider(Color(0xB3FFFFFF)),
                        fontSize = 12.sp
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            Image(
                provider = ImageProvider(gaugeBitmap),
                contentDescription = "남은 모바일 데이터 게이지",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(48.dp)
            )
        }
    }
}
