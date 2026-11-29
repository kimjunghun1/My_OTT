package com.example.myott.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myott.AppContainer
import kotlin.math.roundToInt

// 색상 (메인 화면과 같은 다크 + 보라 계열)
private val MyPageBackground = Color(0xFF121212)
private val MyPageCard = Color(0xFF202020)
private val MyPagePurple = Color(0xFF9363EB)
private val MyPageText = Color.White
private val MyPageSubText = Color(0xFFAAAAAA)

// 원형 그래프 조각 하나: 장르 이름 + 비율(0~100) + 색 + 점수
data class GenreRatio(
    val genre: String,
    val percent: Float,
    val color: Color,
    val score: Int = 0,
)

// 그래프 조각에 쓸 색 목록 (점수 높은 장르부터 하나씩, 마지막 회색은 "기타")
val GenreChartColors = listOf(
    Color(0xFF9363EB), // 보라
    Color(0xFF4FC3F7), // 하늘
    Color(0xFFFFB74D), // 주황
    Color(0xFF81C784), // 초록
    Color(0xFFF06292), // 분홍
    Color(0xFF90A4AE), // 회색 (기타)
)

// 마이페이지 화면 (하단 탭 '마이페이지')
// MainScreen에서 MyPageScreen()으로 부른다. 데이터는 MyPageViewModel이 준비한다.
@Composable
fun MyPageScreen(modifier: Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as AppContainer
    val viewModel: MyPageViewModel = viewModel(
        factory = MyPageViewModel.factory(app.contentScoreRepository, app.genreRepository)
    )
    val uiState by viewModel.uiState.collectAsState()

    MyPageContent(
        uiState = uiState,
        onResetConfirm = viewModel::resetScores,
        modifier = modifier
    )
}

// 마이페이지 화면 내용 (데이터를 받아서 그리기만 함)
// 1. 상단 문구  2. 장르 점수 원형 그래프  3. 취향 점수 초기화 버튼
@Composable
private fun MyPageContent(
    uiState: MyPageUiState,
    onResetConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MyPageBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "마이페이지",
            color = MyPagePurple,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 1. 상단 문구 (점수 1위 장르 기준, MyPageMessages.kt)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MyPageCard)
                .padding(20.dp)
        ) {
            Text(
                text = uiState.message.title,
                color = MyPageText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.message.subtitle,
                color = MyPageSubText,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 2. 원형 그래프
        Text(
            text = "나의 장르 취향",
            color = MyPageText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "관심 있음 · 상세 보기 · 검색으로 쌓인 장르 점수 기준",
            color = MyPageSubText,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(20.dp))

        GenrePieChart(
            ratios = uiState.ratios,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 그래프 범례 (색 · 장르 · 비율 · 점수)
        uiState.ratios.forEach { ratio ->
            LegendRow(ratio)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 3. 취향 점수 초기화 버튼 → 확인 창
        Button(
            onClick = { showResetDialog = true },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MyPagePurple,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(text = "취향 점수 초기화", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "장르 점수가 모두 0점이 되고, 선호 장르만으로 추천돼요",
            color = MyPageSubText,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    // 초기화 확인 창 — '초기화'를 눌러야만 실제로 점수가 0점이 된다.
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("취향 점수 초기화") },
            text = { Text("지금까지 쌓인 장르 점수가 모두 0점이 돼요.\n선택한 선호 장르만으로 다시 추천할까요?") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetConfirm()
                }) { Text("초기화") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("취소") }
            }
        )
    }
}

// 원형 그래프 — 비율만큼 조각을 그린다. 기록이 없으면 회색 원 + 안내 문구
@Composable
private fun GenrePieChart(ratios: List<GenreRatio>, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (ratios.isEmpty()) {
                drawCircle(color = MyPageCard)
            } else {
                var startAngle = -90f // 12시 방향부터 시계 방향으로
                ratios.forEach { ratio ->
                    val sweepAngle = 360f * ratio.percent / 100f
                    drawArc(
                        color = ratio.color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true
                    )
                    startAngle += sweepAngle
                }
            }
        }
        if (ratios.isEmpty()) {
            Text(text = "기록 없음", color = MyPageSubText, fontSize = 14.sp)
        }
    }
}

// 범례 한 줄: ● 장르 이름 ........ 00% (0점)
@Composable
private fun LegendRow(ratio: GenreRatio) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(ratio.color)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = ratio.genre, color = MyPageText, fontSize = 14.sp)
        }
        Text(
            text = "${ratio.percent.roundToInt()}%  (${ratio.score}점)",
            color = MyPageSubText,
            fontSize = 14.sp
        )
    }
}

// ---------------- Android Studio 미리보기용 (앱 실행과는 무관) ----------------

// 점수 없음 / 초기화 직후 상태
@Preview(name = "기록 없음", showBackground = true, backgroundColor = 0xFF121212, heightDp = 800)
@Composable
private fun MyPageEmptyPreview() {
    MyPageContent(uiState = MyPageUiState(), onResetConfirm = {})
}

// 그래프 모양 확인용 예시 (미리보기 창에서만 보이고 앱에는 들어가지 않음)
@Preview(name = "그래프 예시", showBackground = true, backgroundColor = 0xFF121212, heightDp = 800)
@Composable
private fun MyPageSamplePreview() {
    MyPageContent(
        uiState = MyPageUiState(
            ratios = listOf(
                GenreRatio("애니메이션", 45f, GenreChartColors[0], 9),
                GenreRatio("로맨스", 25f, GenreChartColors[1], 5),
                GenreRatio("SF", 20f, GenreChartColors[2], 4),
                GenreRatio("기타", 10f, GenreChartColors[5], 2),
            ),
            message = genreMessage(16, "애니메이션")
        ),
        onResetConfirm = {}
    )
}
