
package com.example.myott

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

// 최근 상세 조회한 작품 저장
@Entity(
    tableName = "recent_content_records",
    primaryKeys = ["movieId", "mediaType"]
)
data class RecentContentRecord(
    val movieId: Int,
    val mediaType: String,
    val viewedAt: Long = System.currentTimeMillis()
)

// 최근 조회 작품 DAO
@Dao
interface RecentContentDao {

    // 작품 조회 기록 저장
    // 같은 작품을 다시 조회하면 조회 시각 갱신
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRecentContent(record: RecentContentRecord)

    // 최근 조회 작품 전체 가져오기
    @Query("""
        SELECT * FROM recent_content_records
        ORDER BY viewedAt DESC
    """)
    suspend fun getAllRecentContents(): List<RecentContentRecord>

    // 오래된 조회 기록 삭제
    @Query("""
        DELETE FROM recent_content_records
        WHERE movieId = :movieId AND mediaType = :mediaType
    """)
    suspend fun deleteRecentContent(
        movieId: Int,
        mediaType: String
    )
}
