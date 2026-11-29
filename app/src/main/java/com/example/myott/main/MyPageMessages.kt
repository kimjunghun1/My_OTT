package com.example.myott.main

// ---------------------------------------------------------------
// 마이페이지 상단 문구 (장르별)
// 점수 1위 장르에 맞는 문구를 보여준다. 장르는 TMDB 장르 id 기준.
// ---------------------------------------------------------------

data class GenreMessage(
    val title: String,    // 큰 글씨 (예: "십덕이시네요!")
    val subtitle: String, // 작은 글씨 (예: "애니메이션을 정말 좋아하시는군요")
)

// TODO: 문구 담당 팀원이 보내준 문구로 채우기
// 형식: TMDB 장르 id to GenreMessage("큰 글씨", "작은 글씨"),
// 여기에 없는 장르는 아래 genreMessage()의 기본 문구("○○ 마니아시네요!")가 나온다.
val GenreMessages: Map<Int, GenreMessage> = mapOf(
    // ----- 영화 장르 -----
    // 28 to GenreMessage("", ""),     // 액션
    // 12 to GenreMessage("", ""),     // 모험
    // 16 to GenreMessage("", ""),     // 애니메이션
    // 35 to GenreMessage("", ""),     // 코미디
    // 80 to GenreMessage("", ""),     // 범죄
    // 99 to GenreMessage("", ""),     // 다큐멘터리
    // 18 to GenreMessage("", ""),     // 드라마
    // 10751 to GenreMessage("", ""),  // 가족
    // 14 to GenreMessage("", ""),     // 판타지
    // 36 to GenreMessage("", ""),     // 역사
    // 27 to GenreMessage("", ""),     // 공포
    // 10402 to GenreMessage("", ""),  // 음악
    // 9648 to GenreMessage("", ""),   // 미스터리
    // 10749 to GenreMessage("", ""),  // 로맨스
    // 878 to GenreMessage("", ""),    // SF
    // 10770 to GenreMessage("", ""),  // TV 영화
    // 53 to GenreMessage("", ""),     // 스릴러
    // 10752 to GenreMessage("", ""),  // 전쟁
    // 37 to GenreMessage("", ""),     // 서부
    // ----- TV 장르 -----
    // 10759 to GenreMessage("", ""),  // 액션·모험
    // 10762 to GenreMessage("", ""),  // 어린이
    // 10763 to GenreMessage("", ""),  // 뉴스
    // 10764 to GenreMessage("", ""),  // 리얼리티
    // 10765 to GenreMessage("", ""),  // SF·판타지
    // 10766 to GenreMessage("", ""),  // 소프 오페라
    // 10767 to GenreMessage("", ""),  // 토크쇼
    // 10768 to GenreMessage("", ""),  // 전쟁·정치
)

// 점수 1위 장르에 맞는 문구 고르기
fun genreMessage(genreId: Int?, genreName: String?): GenreMessage {
    if (genreId == null) {
        // 점수가 하나도 없을 때 (처음 사용 / 초기화 직후)
        return GenreMessage(
            title = "아직 취향 기록이 없어요",
            subtitle = "관심 있는 콘텐츠를 눌러 보면 취향을 분석해 드릴게요"
        )
    }
    return GenreMessages[genreId] ?: GenreMessage(
        title = "${genreName ?: "이 장르"} 마니아시네요!",
        subtitle = "가장 점수가 높은 장르: ${genreName.orEmpty()}"
    )
}
