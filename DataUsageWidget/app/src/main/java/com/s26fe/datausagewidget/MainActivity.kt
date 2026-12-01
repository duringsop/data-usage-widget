package com.s26fe.datausagewidget

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var refreshTrigger = mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WidgetScheduleManager.schedule(this)

        setContent {
            MaterialTheme {
                val trigger by refreshTrigger
                MainScreen(trigger = trigger)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshTrigger.value++
    }

    @Composable
    private fun MainScreen(trigger: Int) {
        val snapshot = remember(trigger) {
            DataUsageRepository.queryCurrentMonthUsage(this)
        }
        val scope = rememberCoroutineScope()
        val nf = remember { NumberFormat.getNumberInstance(Locale.KOREA) }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF121619)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "데이터 사용량 위젯",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "매월 1일 자동 초기화 · 월 6,000 MB · 20:00~06:30 자동 갱신 중지",
                    color = Color(0xFFA0AEB8),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1D2429), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        text = if (snapshot.hasPermission) "사용 정보 접근 권한: 허용됨" else "사용 정보 접근 권한: 필요함",
                        color = if (snapshot.hasPermission) Color(0xFF4ADE80) else Color(0xFFF87171),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (snapshot.hasPermission) {
                        Text(
                            text = "남은 데이터: ${snapshot.remainingPercent}% (${nf.format(snapshot.remainingMb)} MB)",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${snapshot.monthNumber}월 누적 사용: ${nf.format(snapshot.usedMb)} MB",
                            color = Color(0xFFB0BEC5),
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            text = "모바일 데이터 사용량을 읽으려면 아래 버튼을 눌러 '사용 정보 접근 허용'을 한 번 켜주세요.",
                            color = Color(0xFFD0D8DE),
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (!snapshot.hasPermission) {
                    Button(
                        onClick = {
                            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))
                    ) {
                        Text("1. 사용 정보 접근 권한 허용하러 가기", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            scope.launch {
                                DataUsageRepository.showUpdatedBannerUntilMillis = System.currentTimeMillis() + 2_500L
                                DataUsageWidget().updateAll(this@MainActivity)
                                refreshTrigger.value++
                                Toast.makeText(
                                    this@MainActivity,
                                    "데이터 사용량이 갱신 되었습니다",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))
                    ) {
                        Text("지금 위젯 갱신하기", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        try {
                            startActivity(Intent(Settings.ACTION_DATA_USAGE_SETTINGS))
                        } catch (_: Exception) {
                            startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = "(권장) 5.7 GB 자동 차단(데이터 한도) 설정 열기",
                        color = Color(0xFFD0D8DE)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", packageName, null)
                        }
                        startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = "(선택) 배터리 '제한 없음' 설정 열기",
                        color = Color(0xFFD0D8DE)
                    )
                }
            }
        }
    }
}
