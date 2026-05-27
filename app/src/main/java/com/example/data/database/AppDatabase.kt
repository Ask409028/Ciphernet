package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        FeedPostEntity::class,
        CommentEntity::class,
        ConnectionEntity::class,
        EncryptedMessageEntity::class,
        ReelEntity::class,
        ReelCommentEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun feedPostDao(): FeedPostDao
    abstract fun commentDao(): CommentDao
    abstract fun connectionDao(): ConnectionDao
    abstract fun encryptedMessageDao(): EncryptedMessageDao
    abstract fun reelDao(): ReelDao
    abstract fun reelCommentDao(): ReelCommentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ciphernet_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
