
package com.example.myott

import com.example.myott.API.Credits
import com.example.myott.API.tmdbService
import com.example.myott.BuildConfig

class PersonRepository(
    private val personDao: PersonDao,
    private val recentContentDao: RecentContentDao
) {

    // 최종 저장 가능한 최대 인원
    private val MAX_DIRECTORS = 3
    private val MAX_ACTORS = 5

    // 작품 하나에서 수집할 최대 인원
    private val MAX_DIRECTORS_PER_CONTENT = 2
    private val MAX_ACTORS_PER_CONTENT = 2

    // 감독 목록 실시간 관찰
    val directors = personDao.observeDirectors()

    // 배우 목록 실시간 관찰
    val actors = personDao.observeActors()

    // 상세 화면 진입 시 최근 조회 작품과 인물 등록
    suspend fun registerViewedContent(
        movieId: Int,
        mediaType: String,
        currentCredits: Credits?
    ) {

        // 현재 조회한 작품 저장
        recentContentDao.saveRecentContent(
            RecentContentRecord(
                movieId = movieId,
                mediaType = mediaType
            )
        )

        // 최근 조회 작품 목록 가져오기
        val recentContents =
            recentContentDao.getAllRecentContents()

        // 최근 3개를 제외한 오래된 조회 기록 삭제
        recentContents.drop(3).forEach { oldContent ->
            recentContentDao.deleteRecentContent(
                movieId = oldContent.movieId,
                mediaType = oldContent.mediaType
            )
        }

        // 오래된 작품부터 최신 작품 순서로 처리
        // 최신 작품의 인물이 최종적으로 남도록 하기 위함
        for (content in recentContents.take(3).reversed()) {

            // 현재 상세 화면에서 이미 가져온 크레딧은 재사용
            val credits = if (
                content.movieId == movieId &&
                content.mediaType == mediaType
            ) {
                currentCredits
            } else {

                // 이전에 조회한 작품은 TMDB에서 크레딧 다시 가져오기
                try {
                    if (content.mediaType == "tv") {
                        tmdbService.getTvDetail(
                            tvId = content.movieId,
                            apiKey = BuildConfig.TMDB_API_KEY
                        ).credits
                    } else {
                        tmdbService.getMovieDetail(
                            movieId = content.movieId,
                            apiKey = BuildConfig.TMDB_API_KEY
                        ).credits
                    }
                } catch (e: Exception) {
                    // 해당 작품 조회 실패 시 다음 작품 처리
                    null
                }
            }

            // 해당 작품의 감독과 배우 등록
            registerPeople(credits)
        }
    }

    // 감독 등록
    private suspend fun registerDirectors(credits: Credits?) {

        if (credits?.crew == null) return

        // Director인 사람만 선택하고 최대 2명까지 가져오기
        val directorList = credits.crew
            .filter {
                it.job == "Director" &&
                        !it.name.isNullOrBlank()
            }
            .distinctBy { it.id }
            .take(MAX_DIRECTORS_PER_CONTENT)

        for (director in directorList) {

            val personName = director.name ?: continue

            registerPerson(
                personId = director.id,
                personName = personName,
                personType = "DIRECTOR",
                maxCount = MAX_DIRECTORS
            )
        }
    }

    // 배우 등록
    private suspend fun registerActors(credits: Credits?) {

        if (credits?.cast == null) return

        // 출연 순서가 빠른 배우 최대 2명 선택
        val actorList = credits.cast
            .sortedBy { it.order ?: Int.MAX_VALUE }
            .distinctBy { it.id }
            .take(MAX_ACTORS_PER_CONTENT)

        for (actor in actorList) {

            val personName = actor.name ?: continue

            registerPerson(
                personId = actor.id,
                personName = personName,
                personType = "ACTOR",
                maxCount = MAX_ACTORS
            )
        }
    }

    // 감독과 배우 등록
    private suspend fun registerPeople(credits: Credits?) {

        registerDirectors(credits)
        registerActors(credits)
    }

    // 공통 인물 저장 기능
    private suspend fun registerPerson(
        personId: Int,
        personName: String,
        personType: String,
        maxCount: Int
    ) {

        // 이미 저장된 인물인지 확인
        val existingPerson = personDao.getPerson(
            personId = personId,
            personType = personType
        )

        // 중복 인물은 저장하지 않음
        if (existingPerson != null) return

        // 현재 저장된 인원 확인
        val currentCount = personDao.getPersonCount(personType)

        // 최대 인원에 도달하면 가장 오래된 인물 삭제
        if (currentCount >= maxCount) {
            personDao.deleteOldestPerson(personType)
        }

        // 새로운 인물 저장
        personDao.insertPerson(
            PersonRecord(
                personId = personId,
                personName = personName,
                personType = personType
            )
        )
    }
}
