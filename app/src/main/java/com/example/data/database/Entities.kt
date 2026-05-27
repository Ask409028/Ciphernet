package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val headline: String,
    val company: String,
    val bio: String,
    val skills: String, // Comma-separated list
    val avatarColorHex: String, // Dynamic visual avatar
    val rsaPublicKeyFingerprint: String,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "feed_posts")
data class FeedPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorId: String,
    val authorName: String,
    val authorHeadline: String,
    val authorAvatarColor: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val hasLiked: Boolean = false,
    val commentCount: Int = 0,
    val imageUrl: String? = null,
    val videoUrl: String? = null
)

@Entity(tableName = "post_comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val authorId: String,
    val authorName: String,
    val authorHeadline: String,
    val authorAvatarColor: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "connections")
data class ConnectionEntity(
    @PrimaryKey val userId: String,
    val status: String, // "connected", "pending_sent", "pending_received", "suggested"
    val sharedAesKeySeed: String // Distinct key exchange seed
)

@Entity(tableName = "encrypted_messages")
data class EncryptedMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: String,
    val receiverId: String,
    val encryptedText: String, // AES-256 Base64 ciphertext
    val iv: String,            // Initialization Vector Base64
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "reels")
data class ReelEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorId: String,
    val authorName: String,
    val authorHeadline: String,
    val authorAvatarColor: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val videoPresetId: String, // Identifies dynamic simulated video track
    val audioTrackName: String,
    val likesCount: Int = 0,
    val hasLiked: Boolean = false,
    val commentCount: Int = 0
)

@Entity(tableName = "reel_comments")
data class ReelCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reelId: Int,
    val authorId: String,
    val authorName: String,
    val authorHeadline: String,
    val authorAvatarColor: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
