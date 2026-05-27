package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE isCurrentUser = 1 LIMIT 1")
    fun getCurrentUserFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUserDirect(): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
    suspend fun getProfileById(userId: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles")
    fun getAllProfilesFlow(): Flow<List<UserProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)
}

@Dao
interface FeedPostDao {
    @Query("SELECT * FROM feed_posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<FeedPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: FeedPostEntity)

    @Update
    suspend fun updatePost(post: FeedPostEntity)

    @Query("DELETE FROM feed_posts WHERE id = :id")
    suspend fun deletePostById(id: Int)
}

@Dao
interface ConnectionDao {
    @Query("SELECT * FROM connections")
    fun getAllConnections(): Flow<List<ConnectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConnection(connection: ConnectionEntity)

    @Update
    suspend fun updateConnection(connection: ConnectionEntity)

    @Query("DELETE FROM connections WHERE userId = :userId")
    suspend fun removeConnection(userId: String)
}

@Dao
interface EncryptedMessageDao {
    @Query("""
        SELECT * FROM encrypted_messages 
        WHERE (senderId = :user1 AND receiverId = :user2) 
           OR (senderId = :user2 AND receiverId = :user1) 
        ORDER BY timestamp ASC
    """)
    fun getMessagesBetween(user1: String, user2: String): Flow<List<EncryptedMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: EncryptedMessageEntity)

    @Query("""
        SELECT * FROM encrypted_messages 
        WHERE (senderId = :myId AND receiverId = :peerId) 
           OR (senderId = :peerId AND receiverId = :myId) 
        ORDER BY timestamp DESC LIMIT 1
    """)
    fun getLastMessageFlow(myId: String, peerId: String): Flow<EncryptedMessageEntity?>

    @Query("DELETE FROM encrypted_messages WHERE (senderId = :user1 AND receiverId = :user2) OR (senderId = :user2 AND receiverId = :user1)")
    suspend fun clearChatHistory(user1: String, user2: String)
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM post_comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPostFlow(postId: Int): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Query("DELETE FROM post_comments WHERE postId = :postId")
    suspend fun deleteCommentsForPost(postId: Int)

    @Query("DELETE FROM post_comments WHERE id = :commentId")
    suspend fun deleteCommentById(commentId: Int)
}

@Dao
interface ReelDao {
    @Query("SELECT * FROM reels ORDER BY timestamp DESC")
    fun getAllReelsFlow(): Flow<List<ReelEntity>>

    @Query("SELECT * FROM reels ORDER BY timestamp DESC")
    suspend fun getAllReelsDirect(): List<ReelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReel(reel: ReelEntity)

    @Update
    suspend fun updateReel(reel: ReelEntity)

    @Query("DELETE FROM reels WHERE id = :id")
    suspend fun deleteReelById(id: Int)
}

@Dao
interface ReelCommentDao {
    @Query("SELECT * FROM reel_comments WHERE reelId = :reelId ORDER BY timestamp ASC")
    fun getCommentsForReelFlow(reelId: Int): Flow<List<ReelCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: ReelCommentEntity)

    @Query("DELETE FROM reel_comments WHERE reelId = :reelId")
    suspend fun deleteCommentsForReel(reelId: Int)

    @Query("DELETE FROM reel_comments WHERE id = :commentId")
    suspend fun deleteCommentById(commentId: Int)
}
