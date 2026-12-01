package com.s26fe.datausagewidget

import android.app.AppOpsManager
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.net.ConnectivityManager
import android.os.Process
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

data class DataUsageSnapshot(
    val hasPermission: Boolean,
    val monthNumber: Int,
    val usedMb: Long,
    val remainingMb: Long,
    val remainingPercent: Int,
    val isWarning: Boolean,
    val isCritical: Boolean,
    val updatedAt: String
)

object DataUsageRepository {
    // 월 제공량: 6 GB (6,000 MB 기준 / 1024 기준은 6144L로 변경 가능)
    const val MONTHLY_LIMIT_MB: Long = 6_000L
    private const val BYTES_PER_MB: Double = 1_000_000.0
    const val WARNING_REMAINING_PERCENT: Int = 20
    const val CRITICAL_REMAINING_PERCENT: Int = 5

    @Volatile
    var showUpdatedBannerUntilMillis: Long = 0L

    fun shouldShowUpdatedBanner(): Boolean =
        System.currentTimeMillis() < showUpdatedBannerUntilMillis

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun isQuietHours(now: LocalTime = LocalTime.now()): Boolean {
        // 밤 20:00 ~ 다음날 오전 06:30 자동 갱신 중지
        val startQuiet = LocalTime.of(20, 0)
        val endQuiet = LocalTime.of(6, 30)
        return !now.isBefore(startQuiet) || now.isBefore(endQuiet)
    }

    fun queryCurrentMonthUsage(context: Context): DataUsageSnapshot {
        val today = LocalDate.now()
        val nowTimeText = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))

        if (!hasUsageStatsPermission(context)) {
            return DataUsageSnapshot(
                hasPermission = false,
                monthNumber = today.monthValue,
                usedMb = 0L,
                remainingMb = MONTHLY_LIMIT_MB,
                remainingPercent = 100,
                isWarning = false,
                isCritical = false,
                updatedAt = nowTimeText
            )
        }

        val startOfMonthMillis = today
            .withDayOfMonth(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val endMillis = System.currentTimeMillis()

        val totalBytes = try {
            val statsManager = context.getSystemService(NetworkStatsManager::class.java)
            @Suppress("DEPRECATION")
            val bucket = statsManager.querySummaryForDevice(
                ConnectivityManager.TYPE_MOBILE,
                null,
                startOfMonthMillis,
                endMillis
            )
            (bucket?.rxBytes ?: 0L) + (bucket?.txBytes ?: 0L)
        } catch (_: Exception) {
            0L
        }

        val usedMb = (totalBytes / BYTES_PER_MB).toLong().coerceAtLeast(0L)
        val remainingMb = (MONTHLY_LIMIT_MB - usedMb).coerceAtLeast(0L)
        val remainingPercent = ((remainingMb.toDouble() / MONTHLY_LIMIT_MB.toDouble()) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        return DataUsageSnapshot(
            hasPermission = true,
            monthNumber = today.monthValue,
            usedMb = usedMb,
            remainingMb = remainingMb,
            remainingPercent = remainingPercent,
            isWarning = remainingPercent <= WARNING_REMAINING_PERCENT,
            isCritical = remainingPercent < CRITICAL_REMAINING_PERCENT,
            updatedAt = nowTimeText
        )
    }
}
