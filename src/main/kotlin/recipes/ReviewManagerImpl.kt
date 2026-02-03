package recipes

import java.time.Instant

class ReviewManagerImpl : ReviewManager {

    val reviews = mutableMapOf<ReviewId, Review>()
    private var nextReviewId = 1

    // Reverse indexes to quickly look up reviews by recipe & users
    private val recipeReviewIndex = mutableMapOf<RecipeId, MutableList<ReviewId>>()
    private val userReviewIndex = mutableMapOf<UserId, MutableList<ReviewId>>()

    override fun addReview(userId: UserId, recipeId: RecipeId, rating: Int, text: String): ReviewId {
        val reviewId = "review${nextReviewId++}"
        val review = Review(
            userId = userId,
            recipeId = recipeId,
            rating = rating,
            text = text,
            createdAt = Instant.now()
        )
        reviews[reviewId] = review

        // Populate reverse indexes
        recipeReviewIndex.getOrPut(recipeId) { mutableListOf() }.add(reviewId)
        userReviewIndex.getOrPut(userId) { mutableListOf() }.add(reviewId)

        return reviewId
    }

    override fun getReview(reviewId: ReviewId): Review? {
        return reviews[reviewId]
    }

    override fun deleteReview(reviewId: ReviewId): Boolean {
        val review = reviews.remove(reviewId) ?: return false

        // Clean up reverse indexes
        recipeReviewIndex.removeFromIndex(review.recipeId, reviewId)
        userReviewIndex.removeFromIndex(review.userId, reviewId)

        return true
    }

    override fun getReviewsForRecipe(recipeId: RecipeId): List<ReviewId> {
        return recipeReviewIndex[recipeId]?.sortedByRecentFirst() ?: emptyList()
    }

    override fun getReviewsForUser(userId: UserId): List<ReviewId> {
        return userReviewIndex[userId]?.sortedByRecentFirst() ?: emptyList()
    }

    private fun List<ReviewId>.sortedByRecentFirst(): List<ReviewId> {
        return sortedByDescending { reviews[it]?.createdAt }
    }

}
