package recipes

interface RecipeManager {
    fun addRecipe(userId: UserId, name: String, ingredients: List<String>, steps: List<String>): RecipeId?
    fun getRecipe(recipeId: String): String?
    fun updateRecipe(recipeId: String, name: String, ingredients: List<String>, steps: List<String>): Boolean
    fun deleteRecipe(recipeId: String): Boolean
    fun searchRecipeByIngredient(ingredient: String): List<RecipeId>
    fun searchRecipeByName(name: String): List<RecipeId>
    fun getRecipesByUser(userId: UserId): List<RecipeId>
}
