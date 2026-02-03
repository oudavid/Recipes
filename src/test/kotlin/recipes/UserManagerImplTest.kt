package recipes

import kotlin.test.*

class UserManagerImplTest {

    private lateinit var reviewManager: ReviewManagerImpl
    private lateinit var recipeManager: RecipeManagerImpl
    private lateinit var userManager: UserManagerImpl

    @BeforeTest
    fun setUp() {
        reviewManager = ReviewManagerImpl()
        recipeManager = RecipeManagerImpl(reviewManager = reviewManager)
        userManager = UserManagerImpl(recipeManager = recipeManager)
    }

    // --- addUser ---

    @Test
    fun `addUser returns a user id`() {
        val id = userManager.addUser("Alice")
        assertNotNull(id)
    }

    @Test
    fun `addUser generates unique ids`() {
        val id1 = userManager.addUser("Alice")
        val id2 = userManager.addUser("Bob")
        assertNotEquals(id1, id2)
    }

    // --- getUser ---

    @Test
    fun `getUser returns user for existing id`() {
        val id = userManager.addUser("Alice")
        val user = userManager.getUser(id)
        assertNotNull(user)
        assertEquals("Alice", user.name)
    }

    @Test
    fun `getUser returns null for nonexistent id`() {
        assertNull(userManager.getUser("nonexistent"))
    }

    // --- deleteUser ---

    @Test
    fun `deleteUser returns true for existing user`() {
        val id = userManager.addUser("Alice")
        assertTrue(userManager.deleteUser(id))
    }

    @Test
    fun `deleteUser returns false for nonexistent id`() {
        assertFalse(userManager.deleteUser("nonexistent"))
    }

    @Test
    fun `deleteUser removes user from getUser`() {
        val id = userManager.addUser("Alice")
        userManager.deleteUser(id)
        assertNull(userManager.getUser(id))
    }

    // --- cascade deletion ---

    @Test
    fun `deleteUser cascades to recipes`() {
        val userId = userManager.addUser("Alice")
        val recipeId = recipeManager.addRecipe(userId, "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        userManager.deleteUser(userId)
        assertNull(recipeManager.getRecipe(recipeId))
        assertEquals(emptyList(), recipeManager.getRecipesByUser(userId))
    }

    @Test
    fun `deleteUser cascades to reviews through recipes`() {
        val alice = userManager.addUser("Alice")
        val bob = userManager.addUser("Bob")
        val recipeId = recipeManager.addRecipe(alice, "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        val reviewId = reviewManager.addReview(bob, recipeId, 5, "Absolutely delicious!")

        userManager.deleteUser(alice)

        assertNull(recipeManager.getRecipe(recipeId))
        assertNull(reviewManager.getReview(reviewId))
        assertEquals(emptyList(), reviewManager.getReviewsForRecipe(recipeId))
        assertEquals(emptyList(), reviewManager.getReviewsForUser(bob))
    }

    @Test
    fun `deleteUser does not affect other users`() {
        val alice = userManager.addUser("Alice")
        val bob = userManager.addUser("Bob")
        recipeManager.addRecipe(alice, "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))
        val bobRecipe = recipeManager.addRecipe(bob, "caesar salad", listOf("lettuce", "croutons"), listOf("chop lettuce", "toss"))!!

        userManager.deleteUser(alice)

        assertNotNull(userManager.getUser(bob))
        assertNotNull(recipeManager.getRecipe(bobRecipe))
    }

    @Test
    fun `deleteUser cleans ingredient index`() {
        val userId = userManager.addUser("Alice")
        recipeManager.addRecipe(userId, "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))
        userManager.deleteUser(userId)
        assertEquals(emptyList(), recipeManager.searchRecipeByIngredient("pasta"))
    }
}
