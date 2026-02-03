package recipes

interface ReviewManager {
    fun addReview(userId: UserId, recipeId: RecipeId, rating: Int, text: String): ReviewId
    fun getReview(reviewId: ReviewId): Review?
    fun deleteReview(reviewId: ReviewId): Boolean
    fun getReviewsForRecipe(recipeId: RecipeId): List<ReviewId>
    fun getReviewsForUser(userId: UserId): List<ReviewId>
}
