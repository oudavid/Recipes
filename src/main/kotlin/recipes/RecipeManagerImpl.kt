package recipes

class RecipeManagerImpl(
    private val reviewManager: ReviewManager? = null
) : RecipeManager {

    private val recipes = mutableMapOf<RecipeId, Recipe>()
    private var nextRecipeId = 1

    // Reverse indexes to quickly look up recipes by ingredient & users
    private val ingredientIndex = mutableMapOf<String, MutableSet<RecipeId>>()
    private val userRecipeIndex = mutableMapOf<UserId, MutableSet<RecipeId>>()

    override fun addRecipe(userId: UserId, name: String, ingredients: List<String>, steps: List<String>): RecipeId? {
        if (recipeNameExists(name)) return null
        val recipeId = "recipe${nextRecipeId++}"
        val recipe = Recipe(
            name = name,
            ingredients = ingredients,
            steps = steps,
            ownerId = userId
        )
        recipes[recipeId] = recipe

        // Populate ingredient reverse index
        for (ingredient in ingredients) {
            ingredientIndex.getOrPut(ingredient) { mutableSetOf() }.add(recipeId)
        }

        // Populate user-recipe reverse index
        userRecipeIndex.getOrPut(userId) { mutableSetOf() }.add(recipeId)

        return recipeId
    }

    override fun getRecipe(recipeId: String): String? {
        if (!recipeIdExists(recipeId)) return null
        return recipes[recipeId].toString()
    }

    override fun updateRecipe(recipeId: String, name: String, ingredients: List<String>, steps: List<String>): Boolean {
        val oldRecipe = recipes[recipeId] ?: return false
        if (recipeNameExists(name, recipeId)) return false

        // Remove old ingredients from reverse index
        for (ingredient in oldRecipe.ingredients) {
            ingredientIndex.removeFromIndex(ingredient, recipeId)
        }

        val recipe = Recipe(
            name = name,
            ingredients = ingredients,
            steps = steps,
            ownerId = oldRecipe.ownerId
        )
        recipes[recipeId] = recipe

        // Add new ingredients to reverse index
        for (ingredient in ingredients) {
            ingredientIndex.getOrPut(ingredient) { mutableSetOf() }.add(recipeId)
        }

        return true
    }

    override fun deleteRecipe(recipeId: String): Boolean {
        val recipe = recipes.remove(recipeId) ?: return false

        // Clean up ingredient reverse index
        for (ingredient in recipe.ingredients) {
            ingredientIndex.removeFromIndex(ingredient, recipeId)
        }

        // Clean up user-recipe reverse index
        userRecipeIndex.removeFromIndex(recipe.ownerId, recipeId)

        // Delete all reviews for this recipe
        reviewManager?.let { rm ->
            val reviewIds = rm.getReviewsForRecipe(recipeId)
            for (reviewId in reviewIds) {
                rm.deleteReview(reviewId)
            }
        }

        return true
    }

    override fun searchRecipeByIngredient(ingredient: String): List<RecipeId> {
        val matchingIds = ingredientIndex[ingredient] ?: return emptyList()
        return matchingIds
            .mapNotNull { id -> recipes[id]?.let { id to it } }
            .sortedWith(compareByDescending<Pair<RecipeId, Recipe>> { it.second.ingredients.size }.thenBy { it.first })
            .map { it.first }
    }

    override fun searchRecipeByName(name: String): List<RecipeId> {
        return recipes.entries
            .filter { it.value.name.contains(name) }
            .map { it.key }
    }

    override fun getRecipesByUser(userId: UserId): List<RecipeId> {
        return userRecipeIndex[userId]?.toList() ?: emptyList()
    }

    private fun recipeIdExists(recipeId: String) = recipes[recipeId] != null
    private fun recipeNameExists(recipeName: String, recipeId: RecipeId? = null) =
        recipes.filter { it.key != recipeId }.values.any { it.name == recipeName }
}

/**
 * Remove value from index, and deletes the index if it was the last value in list.
 */
internal fun <K, V, C : MutableCollection<V>> MutableMap<K, C>.removeFromIndex(key: K, value: V) {
    this[key]?.let {
        it.remove(value)
        if (it.isEmpty()) remove(key)
    }
}
