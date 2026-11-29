package com.example.myott.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myott.GenreRepository
import com.example.myott.detail.ContentScoreRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// 마이페이지에 보여줄 상태
data class MyPageUiState(
    val ratios: List<GenreRatio> = emptyList(), // 원형 그래프 조각 (비어 있으면 "기록 없음")
    val message: GenreMessage = genreMessage(null, null), // 상단 문구
)

// 마이페이지 ViewModel
// - genre_scores 테이블의 장르 점수로 그래프 비율과 상단 문구를 만든다.
// - 초기화 버튼을 누르면 장르 점수를 모두 0점으로 만든다.
class MyPageViewModel(
    private val scoreRepository: ContentScoreRepository,
    genreRepository: GenreRepository,
) : ViewModel() {

    // 장르 점수 또는 장르 이름이 바뀔 때마다 자동으로 다시 계산된다.
    val uiState: StateFlow<MyPageUiState> = combine(
        scoreRepository.genreScores, // 장르별 점수 (높은 순)
        genreRepository.allGenres    // 한국어로 보정된 장르 이름
    ) { scores, genres ->
        val koreanNames = genres.associate { it.genreId to it.genreName }
        val positive = scores.filter { it.score > 0 }.sortedByDescending { it.score }
        val total = positive.sumOf { it.score }

        if (total == 0) {
            MyPageUiState() // 점수가 없으면 빈 그래프 + 기본 문구
        } else {
            fun nameOf(genreId: Int, fallback: String) = koreanNames[genreId] ?: fallback

            // 상위 MAX_SLICES개 장르는 각각 조각으로, 나머지는 "기타"로 묶는다
            val top = positive.take(MAX_SLICES)
            val restScore = positive.drop(MAX_SLICES).sumOf { it.score }

            val ratios = top.mapIndexed { index, genreScore ->
                GenreRatio(
                    genre = nameOf(genreScore.genreId, genreScore.genreName),
                    percent = genreScore.score * 100f / total,
                    color = GenreChartColors[index],
                    score = genreScore.score
                )
            } + if (restScore > 0) listOf(
                GenreRatio(
                    genre = "기타",
                    percent = restScore * 100f / total,
                    color = GenreChartColors.last(),
                    score = restScore
                )
            ) else emptyList()

            val first = positive.first() // 점수 1위 장르
            MyPageUiState(
                ratios = ratios,
                message = genreMessage(first.genreId, nameOf(first.genreId, first.genreName))
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MyPageUiState())

    // '취향 점수 초기화' 확인 버튼
    fun resetScores() {
        viewModelScope.launch { scoreRepository.resetGenreScores() }
    }

    companion object {
        // 그래프에 따로 보여줄 최대 장르 수 (나머지는 "기타")
        private const val MAX_SLICES = 5

        fun factory(
            scoreRepository: ContentScoreRepository,
            genreRepository: GenreRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { MyPageViewModel(scoreRepository, genreRepository) }
        }
    }
}
