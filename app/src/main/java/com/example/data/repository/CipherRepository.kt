package com.example.data.repository

import android.content.Context
import com.example.data.crypto.CryptoHelper
import com.example.data.database.AppDatabase
import com.example.data.database.CommentEntity
import com.example.data.database.ReelEntity
import com.example.data.database.ReelCommentEntity
import com.example.data.database.ConnectionEntity
import com.example.data.database.EncryptedMessageEntity
import com.example.data.database.FeedPostEntity
import com.example.data.database.UserProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class CipherRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val profileDao = db.userProfileDao()
    private val postDao = db.feedPostDao()
    private val connectionDao = db.connectionDao()
    private val messageDao = db.encryptedMessageDao()
    private val commentDao = db.commentDao()
    private val reelDao = db.reelDao()
    private val reelCommentDao = db.reelCommentDao()

    val currentUserFlow: Flow<UserProfileEntity?> = profileDao.getCurrentUserFlow()
    val allProfilesFlow: Flow<List<UserProfileEntity>> = profileDao.getAllProfilesFlow()
    val allPostsFlow: Flow<List<FeedPostEntity>> = postDao.getAllPosts()
    val allConnectionsFlow: Flow<List<ConnectionEntity>> = connectionDao.getAllConnections()
    val allReelsFlow: Flow<List<ReelEntity>> = reelDao.getAllReelsFlow()

    init {
        // We will seed the database inside a background scope when the repository launches
    }

    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        // 1. Check if Current User exists
        val currentUser = profileDao.getCurrentUserDirect()
        if (currentUser == null) {
            // Seed Current User Profile
            val myPair = CryptoHelper.generateRSAKeyPair()
            val myFingerprint = CryptoHelper.getKeyFingerprint(myPair.public.encoded)
            val myProfile = UserProfileEntity(
                id = "me",
                name = "Alex Mercer",
                headline = "Principal Cybersecurity Specialist at SecureLabs",
                company = "SecureLabs LLC",
                bio = "Passionate about building zero-trust network secure software, cryptographically verified identities, and encrypted peer mesh networking solutions.",
                skills = "Cryptography, Jetpack Compose, Kotlin, AES-256, Zero-Trust, RSA SecurID",
                avatarColorHex = "#2E5BFF", // Deep Indigo Accent
                rsaPublicKeyFingerprint = myFingerprint,
                isCurrentUser = true
            )
            profileDao.insertProfile(myProfile)

            // Seed other professionals
            val sarahPair = CryptoHelper.generateRSAKeyPair()
            val sarahFingerprint = CryptoHelper.getKeyFingerprint(sarahPair.public.encoded)
            val sarahProfile = UserProfileEntity(
                id = "sarah_jenkins",
                name = "Sarah Jenkins",
                headline = "Principal Cryptographic Architect @ CyberDefense Systems",
                company = "CyberDefense Systems Ltd.",
                bio = "Designing robust standard protocol suites and decentralized privacy nodes. Formally verified system engineer.",
                skills = "Zero-Knowledge Proofs, RSA, Protocol Audit, Key Exchange, IPSec",
                avatarColorHex = "#00D28A", // Crimson Emerald
                rsaPublicKeyFingerprint = sarahFingerprint,
                isCurrentUser = false
            )
            profileDao.insertProfile(sarahProfile)

            val davidPair = CryptoHelper.generateRSAKeyPair()
            val davidFingerprint = CryptoHelper.getKeyFingerprint(davidPair.public.encoded)
            val davidProfile = UserProfileEntity(
                id = "david_chen",
                name = "David Chen",
                headline = "Cryptography Lead & Blockchain Architect at SecureLedger",
                company = "SecureLedger Labs",
                bio = "Developing decentralized messaging and end-to-end peer verification engines using rust and secure hardware.",
                skills = "ECDH Exchanges, Diffie-Hellman, Rust, WebAssembly, Hardware Wallets",
                avatarColorHex = "#FF9F00", // Vibrant Tangerine
                rsaPublicKeyFingerprint = davidFingerprint,
                isCurrentUser = false
            )
            profileDao.insertProfile(davidProfile)

            val elenaPair = CryptoHelper.generateRSAKeyPair()
            val elenaFingerprint = CryptoHelper.getKeyFingerprint(elenaPair.public.encoded)
            val elenaProfile = UserProfileEntity(
                id = "elena_rostova",
                name = "Elena Rostova",
                headline = "Director of Security Compliance & Pentest Lead at ShieldHQ",
                company = "ShieldHQ Security",
                bio = "Leading Red-team simulation strategies, advanced risk compliance benchmarks, and educating teams on zero-trust cryptography.",
                skills = "Red Team Operations, Compliance, Wireshark, Penetration Testing",
                avatarColorHex = "#C61AFF", // Royal Violet
                rsaPublicKeyFingerprint = elenaFingerprint,
                isCurrentUser = false
            )
            profileDao.insertProfile(elenaProfile)

            val marcusPair = CryptoHelper.generateRSAKeyPair()
            val marcusFingerprint = CryptoHelper.getKeyFingerprint(marcusPair.public.encoded)
            val marcusProfile = UserProfileEntity(
                id = "marcus_vance",
                name = "Marcus Vance",
                headline = "Executive Security Talent Partner at SecTech Recruiting",
                company = "SecTech Recruiting Inc.",
                bio = "Recruiting elite security professionals, defense engineers, and chief information security officers (CISOs) for Fortune 100 firms.",
                skills = "Talent Advisory, Network Cryptography, Security Recruiting, Executive Placement",
                avatarColorHex = "#FF3366", // Neon Rose
                rsaPublicKeyFingerprint = marcusFingerprint,
                isCurrentUser = false
            )
            profileDao.insertProfile(marcusProfile)

            // Seed Connection configurations
            connectionDao.insertConnection(ConnectionEntity("sarah_jenkins", "connected", "sarah_shared_seed_k9x2m4"))
            connectionDao.insertConnection(ConnectionEntity("david_chen", "connected", "david_shared_seed_z7w5j9"))
            connectionDao.insertConnection(ConnectionEntity("marcus_vance", "pending_received", "marcus_rec_seed_t5c1a8"))
            connectionDao.insertConnection(ConnectionEntity("elena_rostova", "suggested", "elena_corp_seed_b2n8s3"))

            // Seed professional feed posts
            postDao.insertPost(
                FeedPostEntity(
                    id = 1,
                    authorId = "sarah_jenkins",
                    authorName = "Sarah Jenkins",
                    authorHeadline = "Principal Cryptographic Architect @ CyberDefense",
                    authorAvatarColor = "#00D28A",
                    content = "Excited to share that our team has successfully verified and deployed a decentralized peer messaging layer that combines Diffie-Hellman ephemeral key exchanges with local AES-256 block-level encryption. Privacy is a fundamental professional right, and modern enterprise networking must evolve to support truly secure networks.",
                    timestamp = System.currentTimeMillis() - 7200000, // 2 hours ago
                    likesCount = 24,
                    commentCount = 2,
                    imageUrl = "https://images.unsplash.com/photo-1558494949-ef010cbdcc31?q=80&w=640"
                )
            )

            postDao.insertPost(
                FeedPostEntity(
                    id = 2,
                    authorId = "david_chen",
                    authorName = "David Chen",
                    authorHeadline = "Cryptography Lead at SecureLedger",
                    authorAvatarColor = "#FF9F00",
                    content = "Quantum-resistant cryptography is fast becoming a core boardroom priority rather than an academic curios. We are currently prototyping lattice-based algorithms to reinforce our remote secure messaging tunnels. Checkout our demo run representing multi-loop signing workflows!",
                    timestamp = System.currentTimeMillis() - 14400000, // 4 hours ago
                    likesCount = 42,
                    commentCount = 1,
                    videoUrl = "secure_video_pqc_demo"
                )
            )

            postDao.insertPost(
                FeedPostEntity(
                    id = 3,
                    authorId = "elena_rostova",
                    authorName = "Elena Rostova",
                    authorHeadline = "Director of Security at ShieldHQ",
                    authorAvatarColor = "#C61AFF",
                    content = "A reminder to all developers: Hardcoded API keys in Android APK decompressed manifests are prime goldmines. Always utilize safe environment variables in combination with robust local decryption caches. Standardized key derivation methods (PBKDF2/Argon2) make brute-forcing virtually impossible for field intruders. Stay secure out there!",
                    timestamp = System.currentTimeMillis() - 86400000, // 1 day ago
                    likesCount = 89,
                    commentCount = 1,
                    imageUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?q=80&w=640"
                )
            )

            // Seed initial replies (comments)
            commentDao.insertComment(
                com.example.data.database.CommentEntity(
                    postId = 1,
                    authorId = "david_chen",
                    authorName = "David Chen",
                    authorHeadline = "Cryptography Lead at SecureLedger",
                    authorAvatarColor = "#FF9F00",
                    content = "This is a monumental milestone, Sarah! Does this require proprietary network equipment or can it run over commodity TCP/IP sockets?"
                )
            )

            commentDao.insertComment(
                com.example.data.database.CommentEntity(
                    postId = 1,
                    authorId = "me",
                    authorName = "Alex Mercer",
                    authorHeadline = "Principal Cybersecurity Specialist at SecureLabs",
                    authorAvatarColor = "#2E5BFF",
                    content = "Incredible depth. The local storage isolation on SQLite makes the block-level protection exceptionally secure."
                )
            )

            commentDao.insertComment(
                com.example.data.database.CommentEntity(
                    postId = 2,
                    authorId = "elena_rostova",
                    authorName = "Elena Rostova",
                    authorHeadline = "Director of Security at ShieldHQ",
                    authorAvatarColor = "#C61AFF",
                    content = "Lattice cryptography is definitely ready for main-stage compliance audits. Let's see how the packet overhead behaves under real load."
                )
            )

            commentDao.insertComment(
                com.example.data.database.CommentEntity(
                    postId = 3,
                    authorId = "sarah_jenkins",
                    authorName = "Sarah Jenkins",
                    authorHeadline = "Principal Cryptographic Architect @ CyberDefense Systems",
                    authorAvatarColor = "#00D28A",
                    content = "Preach, Elena! Rooting tools can extract raw assets from standard storage so easily. PBKDF2/Argon2 with Android Keystore is the golden standard."
                )
            )

            // Seed default encrypted greetings messages
            val sarahKeySpec = CryptoHelper.deriveAESKey("sarah_shared_seed_k9x2m4")
            val sarahIv1 = CryptoHelper.generateIV()
            val sEncrypted1 = CryptoHelper.encryptAES("Hello Alex! Thank you for connecting on CipherNet. Let's start our encrypted correspondence chat here. How is the security audit at SecureLabs coming along?", sarahKeySpec, sarahIv1)
            messageDao.insertMessage(
                EncryptedMessageEntity(
                    senderId = "sarah_jenkins",
                    receiverId = "me",
                    encryptedText = sEncrypted1.first,
                    iv = sEncrypted1.second,
                    timestamp = System.currentTimeMillis() - 3600000
                )
            )

            val myResponseIv = CryptoHelper.generateIV()
            val myEncrypted1 = CryptoHelper.encryptAES("Hi Sarah! It's fantastic to be connected. The SecureLabs audit is looking solid. We are currently doing post-quantum cryptographic protocol simulation. Storing fully encrypted local payloads has been a monumental security win!", sarahKeySpec, myResponseIv)
            messageDao.insertMessage(
                EncryptedMessageEntity(
                    senderId = "me",
                    receiverId = "sarah_jenkins",
                    encryptedText = myEncrypted1.first,
                    iv = myEncrypted1.second,
                    timestamp = System.currentTimeMillis() - 1800000
                )
            )

            // David message seed
            val davidKeySpec = CryptoHelper.deriveAESKey("david_shared_seed_z7w5j9")
            val davidIv = CryptoHelper.generateIV()
            val dEncText = CryptoHelper.encryptAES("Hey Alex, do you have that AES-256 test script we worked on yesterday? Let me know once you post it safely using our shared secure channel.", davidKeySpec, davidIv)
            messageDao.insertMessage(
                EncryptedMessageEntity(
                    senderId = "david_chen",
                    receiverId = "me",
                    encryptedText = dEncText.first,
                    iv = dEncText.second,
                    timestamp = System.currentTimeMillis() - 300000
                )
            )
        }

        // Seed Reels if none exist
        if (reelDao.getAllReelsDirect().isEmpty()) {
            reelDao.insertReel(
                ReelEntity(
                    id = 1,
                    authorId = "sarah_jenkins",
                    authorName = "Sarah Jenkins",
                    authorHeadline = "Principal Cryptographic Architect @ CyberDefense",
                    authorAvatarColor = "#00D28A",
                    content = "Pricking open a standard binary reveals cleartext strings. Here is how we enforce obfuscated symbol mappings in ProGuard and utilize advanced runtime integrity verification standard loops to reject unauthorized modifications.",
                    videoPresetId = "reel_video_obfuscation",
                    audioTrackName = "Spitfire Loop AES (Sarah Jenkins Mix)",
                    likesCount = 57,
                    commentCount = 1
                )
            )

            reelDao.insertReel(
                ReelEntity(
                    id = 2,
                    authorId = "david_chen",
                    authorName = "David Chen",
                    authorHeadline = "Cryptography Lead @ SecureLedger",
                    authorAvatarColor = "#FF9F00",
                    content = "Quick walkthrough of Diffie-Hellman Key Exchange (ECDH) on live cellular channels. Notice the negligible handshaking latency and immediate creation of independent symmetric secrets for the session tunnel!",
                    videoPresetId = "reel_video_ecdh_walkthrough",
                    audioTrackName = "ECDH Ambient Beats - David Chen",
                    likesCount = 124,
                    commentCount = 2
                )
            )

            reelDao.insertReel(
                ReelEntity(
                    id = 3,
                    authorId = "elena_rostova",
                    authorName = "Elena Rostova",
                    authorHeadline = "Director of Security at ShieldHQ",
                    authorAvatarColor = "#C61AFF",
                    content = "Pentesting live RF communications on client facilities. Demonstrating passive carrier spectrum hopping to prevent signal injection. Always verify physical and electromagnetic envelopes in high-tier datacenters!",
                    videoPresetId = "reel_video_rf_carrier",
                    audioTrackName = "Electro-Magnetic White Noise (RF Mix)",
                    likesCount = 210,
                    commentCount = 1
                )
            )

            // Seed Comments on Reels
            reelCommentDao.insertComment(
                ReelCommentEntity(
                    reelId = 1,
                    authorId = "david_chen",
                    authorName = "David Chen",
                    authorHeadline = "Cryptography Lead @ SecureLedger",
                    authorAvatarColor = "#FF9F00",
                    content = "This is a life-saver! Decompiling standard apps is too easy without symbol obfuscation."
                )
            )

            reelCommentDao.insertComment(
                ReelCommentEntity(
                    reelId = 2,
                    authorId = "elena_rostova",
                    authorName = "Elena Rostova",
                    authorHeadline = "Director of Security at ShieldHQ",
                    authorAvatarColor = "#C61AFF",
                    content = "Awesome demonstration of asymmetric key derivation!"
                )
            )

            reelCommentDao.insertComment(
                ReelCommentEntity(
                    reelId = 2,
                    authorId = "me",
                    authorName = "Alex Mercer",
                    authorHeadline = "Principal Cybersecurity Specialist at SecureLabs",
                    authorAvatarColor = "#2E5BFF",
                    content = "Are you utilizing standard curves like secp256r1 for this mesh loop?"
                )
            )

            reelCommentDao.insertComment(
                ReelCommentEntity(
                    reelId = 3,
                    authorId = "sarah_jenkins",
                    authorName = "Sarah Jenkins",
                    authorHeadline = "Principal Cryptographic Architect @ CyberDefense Systems",
                    authorAvatarColor = "#00D28A",
                    content = "Electromagnetic fields are the true final frontier of complete airgapped isolation."
                )
            )
        }
    }

    // PROFILE OPERATIONS
    suspend fun updateCurrentUser(name: String, headline: String, company: String, bio: String, skills: String) {
        val currentUser = profileDao.getCurrentUserDirect() ?: return
        val updated = currentUser.copy(
            name = name,
            headline = headline,
            company = company,
            bio = bio,
            skills = skills
        )
        profileDao.updateProfile(updated)
    }

    suspend fun getProfileById(userId: String): UserProfileEntity? {
        return profileDao.getProfileById(userId)
    }

    // FEED OPERATIONS
    suspend fun createFeedPost(content: String, imageUrl: String? = null, videoUrl: String? = null) {
        val currentUser = profileDao.getCurrentUserDirect() ?: return
        val newPost = FeedPostEntity(
            authorId = currentUser.id,
            authorName = currentUser.name,
            authorHeadline = currentUser.headline,
            authorAvatarColor = currentUser.avatarColorHex,
            content = content,
            imageUrl = imageUrl,
            videoUrl = videoUrl
        )
        postDao.insertPost(newPost)
    }

    suspend fun toggleLikePost(postId: Int) {
        val posts = postDao.getAllPosts().first()
        val target = posts.firstOrNull { it.id == postId } ?: return
        val updated = target.copy(
            hasLiked = !target.hasLiked,
            likesCount = if (target.hasLiked) target.likesCount - 1 else target.likesCount + 1
        )
        postDao.updatePost(updated)
    }

    suspend fun deletePost(id: Int) = withContext(Dispatchers.IO) {
        postDao.deletePostById(id)
        commentDao.deleteCommentsForPost(id)
    }

    fun getCommentsForPost(postId: Int): Flow<List<CommentEntity>> {
        return commentDao.getCommentsForPostFlow(postId)
    }

    suspend fun addComment(postId: Int, content: String) = withContext(Dispatchers.IO) {
        val currentUser = profileDao.getCurrentUserDirect() ?: return@withContext
        val newComment = CommentEntity(
            postId = postId,
            authorId = currentUser.id,
            authorName = currentUser.name,
            authorHeadline = currentUser.headline,
            authorAvatarColor = currentUser.avatarColorHex,
            content = content
        )
        commentDao.insertComment(newComment)
        // update parent post's comment count
        val target = postDao.getAllPosts().first().firstOrNull { it.id == postId } ?: return@withContext
        postDao.updatePost(target.copy(commentCount = target.commentCount + 1))
    }

    suspend fun deleteComment(commentId: Int, postId: Int) = withContext(Dispatchers.IO) {
        commentDao.deleteCommentById(commentId)
        val target = postDao.getAllPosts().first().firstOrNull { it.id == postId } ?: return@withContext
        val newCount = (target.commentCount - 1).coerceAtLeast(0)
        postDao.updatePost(target.copy(commentCount = newCount))
    }

    // NETWORK OPERATIONS
    val activeConnectionsFlow: Flow<List<UserProfileEntity>> = combine(
        allProfilesFlow,
        allConnectionsFlow
    ) { profiles, connections ->
        profiles.filter { profile ->
            connections.any { it.userId == profile.id && it.status == "connected" }
        }
    }

    val pendingRequestsFlow: Flow<List<UserProfileEntity>> = combine(
        allProfilesFlow,
        allConnectionsFlow
    ) { profiles, connections ->
        val pendingIds = connections.filter { it.status == "pending_received" || it.status == "pending_sent" }.map { it.userId }
        profiles.filter { pendingIds.contains(it.id) }
    }

    val suggestedProfilesFlow: Flow<List<UserProfileEntity>> = combine(
        allProfilesFlow,
        allConnectionsFlow
    ) { profiles, connections ->
        val excludedIds = connections.map { it.userId }.toSet() + "me"
        profiles.filter { !excludedIds.contains(it.id) }
    }

    suspend fun sendConnectionRequest(userId: String) {
        val seed = "seed_${userId}_${System.currentTimeMillis().toString().takeLast(6)}"
        connectionDao.insertConnection(ConnectionEntity(userId, "pending_sent", seed))
    }

    suspend fun acceptConnection(userId: String) {
        val existing = allConnectionsFlow.first().firstOrNull { it.userId == userId }
        val seed = existing?.sharedAesKeySeed ?: "seed_${userId}_${System.currentTimeMillis().toString().takeLast(6)}"
        connectionDao.insertConnection(ConnectionEntity(userId, "connected", seed))
    }

    suspend fun ignoreConnection(userId: String) {
        connectionDao.removeConnection(userId)
    }

    // MESSAGING OPERATIONS
    fun getMessagesBetween(peerId: String): Flow<List<EncryptedMessageEntity>> {
        return messageDao.getMessagesBetween("me", peerId)
    }

    suspend fun sendEncryptedMessage(peerId: String, content: String) {
        val connections = allConnectionsFlow.first()
        val cConfig = connections.firstOrNull { it.userId == peerId && it.status == "connected" } ?: return
        val keySpec = CryptoHelper.deriveAESKey(cConfig.sharedAesKeySeed)
        val iv = CryptoHelper.generateIV()
        val (encryptedText, ivBase64) = CryptoHelper.encryptAES(content, keySpec, iv)

        val newMessage = EncryptedMessageEntity(
            senderId = "me",
            receiverId = peerId,
            encryptedText = encryptedText,
            iv = ivBase64,
            timestamp = System.currentTimeMillis()
        )
        messageDao.insertMessage(newMessage)
    }

    suspend fun clearChatHistory(peerId: String) {
        messageDao.clearChatHistory("me", peerId)
    }

    // REELS OPERATIONS
    suspend fun createReel(content: String, videoPresetId: String, audioTrackName: String) = withContext(Dispatchers.IO) {
        val currentUser = profileDao.getCurrentUserDirect() ?: return@withContext
        val newReel = ReelEntity(
            authorId = currentUser.id,
            authorName = currentUser.name,
            authorHeadline = currentUser.headline,
            authorAvatarColor = currentUser.avatarColorHex,
            content = content,
            videoPresetId = videoPresetId,
            audioTrackName = audioTrackName
        )
        reelDao.insertReel(newReel)
    }

    suspend fun toggleLikeReel(reelId: Int) = withContext(Dispatchers.IO) {
        val reels = reelDao.getAllReelsDirect()
        val target = reels.firstOrNull { it.id == reelId } ?: return@withContext
        val updated = target.copy(
            hasLiked = !target.hasLiked,
            likesCount = if (target.hasLiked) target.likesCount - 1 else target.likesCount + 1
        )
        reelDao.updateReel(updated)
    }

    suspend fun deleteReel(id: Int) = withContext(Dispatchers.IO) {
        reelDao.deleteReelById(id)
        reelCommentDao.deleteCommentsForReel(id)
    }

    fun getCommentsForReel(reelId: Int): Flow<List<ReelCommentEntity>> {
        return reelCommentDao.getCommentsForReelFlow(reelId)
    }

    suspend fun addCommentToReel(reelId: Int, content: String) = withContext(Dispatchers.IO) {
        val currentUser = profileDao.getCurrentUserDirect() ?: return@withContext
        val newComment = ReelCommentEntity(
            reelId = reelId,
            authorId = currentUser.id,
            authorName = currentUser.name,
            authorHeadline = currentUser.headline,
            authorAvatarColor = currentUser.avatarColorHex,
            content = content
        )
        reelCommentDao.insertComment(newComment)
        // update count
        val reels = reelDao.getAllReelsDirect()
        val target = reels.firstOrNull { it.id == reelId } ?: return@withContext
        reelDao.updateReel(target.copy(commentCount = target.commentCount + 1))
    }

    suspend fun deleteCommentFromReel(commentId: Int, reelId: Int) = withContext(Dispatchers.IO) {
        reelCommentDao.deleteCommentById(commentId)
        val reels = reelDao.getAllReelsDirect()
        val target = reels.firstOrNull { it.id == reelId } ?: return@withContext
        val newCount = (target.commentCount - 1).coerceAtLeast(0)
        reelDao.updateReel(target.copy(commentCount = newCount))
    }
}
