package recipes

import java.time.Instant

typealias ReviewId = String

data class Review(
    val userId: UserId,
    val recipeId: RecipeId,
    val rating: Int,
    val text: String,
    val createdAt: Instant
)
