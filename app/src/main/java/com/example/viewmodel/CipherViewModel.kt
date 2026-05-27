package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.EncryptedMessageEntity
import com.example.data.database.FeedPostEntity
import com.example.data.database.UserProfileEntity
import com.example.data.database.ReelEntity
import com.example.data.database.ReelCommentEntity
import com.example.data.repository.CipherRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CipherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CipherRepository(application)

    // Current User Profile State
    val currentUser: StateFlow<UserProfileEntity?> = repository.currentUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Profiles List State
    val allProfiles: StateFlow<List<UserProfileEntity>> = repository.allProfilesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live Feed posts
    val feedPosts: StateFlow<List<FeedPostEntity>> = repository.allPostsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live Reels State Flow
    val reels: StateFlow<List<ReelEntity>> = repository.allReelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active connection states
    val connectedPeers: StateFlow<List<UserProfileEntity>> = repository.activeConnectionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingPeers: StateFlow<List<UserProfileEntity>> = repository.pendingRequestsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suggestedPeers: StateFlow<List<UserProfileEntity>> = repository.suggestedProfilesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Chat configuration parameters
    val selectedPeer = MutableStateFlow<UserProfileEntity?>(null)
    val inspectionMode = MutableStateFlow(false) // View database base64 ciphertext or clean decryption
    
    // Auto-update message thread when selected peer changes
    val activeConversation: StateFlow<List<EncryptedMessageEntity>> = selectedPeer
        .flatMapLatest { peer ->
            if (peer == null) {
                flowOf(emptyList())
            } else {
                repository.getMessagesBetween(peer.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Connection configuration metadata (seeds, keys)
    val connectionSeeds: StateFlow<Map<String, String>> = repository.allConnectionsFlow
        .map { list -> list.associate { it.userId to it.sharedAesKeySeed } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch {
            // Seed base configuration on initial launch
            repository.seedDatabaseIfEmpty()
        }
    }

    // PROFILE ACTIONS
    fun modifyProfile(name: String, headline: String, company: String, bio: String, skills: String) {
        viewModelScope.launch {
            repository.updateCurrentUser(name, headline, company, bio, skills)
        }
    }

    // FEED ACTIONS
    fun publishPost(content: String, imageUrl: String? = null, videoUrl: String? = null) {
        viewModelScope.launch {
            if (content.isNotBlank() || imageUrl != null || videoUrl != null) {
                repository.createFeedPost(content, imageUrl, videoUrl)
            }
        }
    }

    fun likePost(postId: Int) {
        viewModelScope.launch {
            repository.toggleLikePost(postId)
        }
    }

    fun deletePost(postId: Int) {
        viewModelScope.launch {
            repository.deletePost(postId)
        }
    }

    // COMMENTS ACTIONS
    fun getCommentsForPost(postId: Int): Flow<List<com.example.data.database.CommentEntity>> {
        return repository.getCommentsForPost(postId)
    }

    fun addCommentToPost(postId: Int, content: String) {
        viewModelScope.launch {
            if (content.isNotBlank()) {
                repository.addComment(postId, content)
            }
        }
    }

    fun deleteCommentFromPost(commentId: Int, postId: Int) {
        viewModelScope.launch {
            repository.deleteComment(commentId, postId)
        }
    }

    // NETWORK CONNECT ACTIONS
    fun sendRequest(userId: String) {
        viewModelScope.launch {
            repository.sendConnectionRequest(userId)
        }
    }

    fun acceptRequest(userId: String) {
        viewModelScope.launch {
            repository.acceptConnection(userId)
        }
    }

    fun ignoreRequest(userId: String) {
        viewModelScope.launch {
            repository.ignoreConnection(userId)
        }
    }

    // MESSAGING ACTIONS
    fun selectActivePeer(peer: UserProfileEntity?) {
        selectedPeer.value = peer
    }

    fun toggleInspectionMode() {
        inspectionMode.value = !inspectionMode.value
    }

    fun sendSecureMessage(content: String) {
        val peer = selectedPeer.value ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.sendEncryptedMessage(peer.id, content)
        }
    }

    fun clearChatHistory() {
        val peer = selectedPeer.value ?: return
        viewModelScope.launch {
            repository.clearChatHistory(peer.id)
        }
    }

    // REELS ACTIONS
    fun publishReel(content: String, videoPresetId: String, audioTrackName: String) {
        viewModelScope.launch {
            if (content.isNotBlank()) {
                repository.createReel(content, videoPresetId, audioTrackName)
            }
        }
    }

    fun likeReel(reelId: Int) {
        viewModelScope.launch {
            repository.toggleLikeReel(reelId)
        }
    }

    fun deleteReel(reelId: Int) {
        viewModelScope.launch {
            repository.deleteReel(reelId)
        }
    }

    fun getCommentsForReel(reelId: Int): Flow<List<ReelCommentEntity>> {
        return repository.getCommentsForReel(reelId)
    }

    fun addCommentToReel(reelId: Int, content: String) {
        viewModelScope.launch {
            if (content.isNotBlank()) {
                repository.addCommentToReel(reelId, content)
            }
        }
    }

    fun deleteCommentFromReel(commentId: Int, reelId: Int) {
        viewModelScope.launch {
            repository.deleteCommentFromReel(commentId, reelId)
        }
    }
}
