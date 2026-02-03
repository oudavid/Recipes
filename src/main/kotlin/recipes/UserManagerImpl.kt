package recipes

class UserManagerImpl(
    private val recipeManager: RecipeManager
) : UserManager {

    val users = mutableMapOf<UserId, User>()
    private var nextUserId = 1

    override fun addUser(name: String): UserId {
        val userId = "user${nextUserId++}"
        users[userId] = User(name = name)
        return userId
    }

    override fun getUser(userId: UserId): User? {
        return users[userId]
    }

    override fun deleteUser(userId: UserId): Boolean {
        if (users.remove(userId) == null) return false

        // Delete all recipes & reviews owned by this user
        val recipeIds = recipeManager.getRecipesByUser(userId)
        for (recipeId in recipeIds) {
            recipeManager.deleteRecipe(recipeId)
        }

        return true
    }
}
