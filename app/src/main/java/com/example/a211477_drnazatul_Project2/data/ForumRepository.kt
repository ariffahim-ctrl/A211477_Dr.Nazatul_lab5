package com.example.a211477_drnazatul_Project2.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// Data structure for the Q&A Forum Post
data class ForumPost(
    val id: String = "",
    val matricNo: String = "A211477", // Your unique Identifier
    val authorName: String = "Student_A211477",
    val questionTitle: String = "",
    val questionContent: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

class ForumRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val forumCollection = firestore.collection("upskill_qa_forum")

    // 1. PUSH data to Cloud Integration (Firebase)
    fun uploadQuestion(title: String, content: String, onComplete: (Boolean) -> Unit) {
        val postId = forumCollection.document().id
        val newPost = ForumPost(
            id = postId,
            questionTitle = title,
            questionContent = content
        )

        forumCollection.document(postId).set(newPost)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { e ->
                Log.e("FirebaseForum", "Upload failed", e)
                onComplete(false)
            }
    }

    // 2. FETCH data as a real-time stream flow from Cloud Integration (Firebase)
    fun getRealTimePosts(): Flow<List<ForumPost>> = callbackFlow {
        val listener = forumCollection.orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val posts = snapshot?.toObjects(ForumPost::class.java) ?: emptyList()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }
}