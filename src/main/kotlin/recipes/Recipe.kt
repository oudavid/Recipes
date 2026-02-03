package recipes

data class Recipe(
    val name: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val ownerId: UserId
) {
    override fun toString(): String {
        return "$name ${ingredients.joinToString(",")} ${steps.joinToString(",")} owner:$ownerId"
    }
}

typealias RecipeId = String