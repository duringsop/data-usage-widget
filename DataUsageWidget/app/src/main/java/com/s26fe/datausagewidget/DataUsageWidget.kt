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
        val showUpdatedBanner = DataUsageRepository.shouldShowUpdatedBanner()

        provideContent {
            WidgetContent(
                context = context,
                snapshot = snapshot,
                gaugeBitmap = gaugeBitmap,
                showUpdatedBanner = showUpdatedBanner
            )
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        snapshot: DataUsageSnapshot,
        gaugeBitmap: android.graphics.Bitmap,
        showUpdatedBanner: Boolean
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
                .background(Color(0xE0181E26))
                .cornerRadius(28.dp)
                .clickable(clickAction)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 상단 행: 남은 데이터 (N월) | 사용 OOO MB (중복 시계 제거, 16sp Bold)
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "남은 데이터 (${snapshot.monthNumber}월)",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFFFFFFF)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = if (snapshot.hasPermission) {
                        "사용 ${nf.format(snapshot.usedMb)} MB"
                    } else {
                        "권한 필요"
                    },
                    style = TextStyle(
                        color = ColorProvider(Color(0xEBFFFFFF)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(12.dp))

            // 중앙: 68dp 큰 게이지 막대
            Image(
                provider = ImageProvider(gaugeBitmap),
                contentDescription = "남은 모바일 데이터 게이지",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(68.dp)
            )

            Spacer(modifier = GlanceModifier.height(12.dp))

            // 하단 행: 갱신 직후 2.5초 문구 OR 일반 상태(단일 시계 표시)
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showUpdatedBanner && snapshot.hasPermission) {
                    Text(
                        text = "데이터 사용량이 갱신 되었습니다",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF4ADE80)),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                } else {
                    val leftText = when {
                        !snapshot.hasPermission -> "위젯을 눌러 권한을 허용하세요"
                        snapshot.isCritical -> "잔여 5% 미만 · 데이터 주의"
                        else -> "월 6,000 MB · 터치하여 갱신"
                    }
                    val leftColor = if (snapshot.hasPermission && snapshot.isCritical) {
                        Color(0xFFF87171)
                    } else {
                        Color(0xA6FFFFFF)
                    }
                    Text(
                        text = leftText,
                        style = TextStyle(
                            color = ColorProvider(leftColor),
                            fontSize = 13.sp,
                            fontWeight = if (snapshot.isCritical) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    if (snapshot.hasPermission) {
                        Text(
                            text = "${snapshot.updatedAt} 갱신",
                            style = TextStyle(
                                color = ColorProvider(Color(0xCCFFFFFF)),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}
