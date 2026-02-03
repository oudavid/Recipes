package recipes

import kotlin.test.*

class RecipeManagerImplTest {

    private lateinit var reviewManager: ReviewManagerImpl
    private lateinit var recipeManager: RecipeManagerImpl

    @BeforeTest
    fun setUp() {
        reviewManager = ReviewManagerImpl()
        recipeManager = RecipeManagerImpl(reviewManager = reviewManager)
    }

    // --- addRecipe ---

    @Test
    fun `addRecipe returns a recipe id`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))
        assertNotNull(id)
    }

    @Test
    fun `addRecipe with duplicate name returns null`() {
        recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))
        val duplicate = recipeManager.addRecipe("user2", "spaghetti", listOf("rice", "soy sauce"), listOf("steam rice"))
        assertNull(duplicate)
    }

    @Test
    fun `addRecipe generates unique ids after deletion`() {
        val id1 = recipeManager.addRecipe("user1", "pancakes", listOf("flour", "eggs", "milk"), listOf("mix batter", "cook on griddle"))
        recipeManager.deleteRecipe(id1!!)
        val id2 = recipeManager.addRecipe("user1", "waffles", listOf("flour", "eggs", "butter"), listOf("mix batter", "press in iron"))
        assertNotEquals(id1, id2)
    }

    // --- getRecipe ---

    @Test
    fun `getRecipe returns string for existing recipe`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        val result = recipeManager.getRecipe(id)
        assertNotNull(result)
        assertTrue(result.contains("spaghetti"))
    }

    @Test
    fun `getRecipe returns null for nonexistent id`() {
        assertNull(recipeManager.getRecipe("nonexistent"))
    }

    // --- updateRecipe ---

    @Test
    fun `updateRecipe succeeds for existing recipe`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        val result = recipeManager.updateRecipe(id, "spaghetti", listOf("pasta", "tomato sauce", "meatballs"), listOf("boil pasta", "add sauce", "top with meatballs"))
        assertTrue(result)
        assertTrue(recipeManager.getRecipe(id)!!.contains("meatballs"))
    }

    @Test
    fun `updateRecipe returns false for nonexistent id`() {
        assertFalse(recipeManager.updateRecipe("nonexistent", "omelette", listOf("eggs", "butter"), listOf("whisk eggs", "cook in pan")))
    }

    @Test
    fun `updateRecipe returns false when name conflicts with another recipe`() {
        recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))
        val id2 = recipeManager.addRecipe("user1", "caesar salad", listOf("lettuce", "croutons"), listOf("chop lettuce", "toss"))!!
        assertFalse(recipeManager.updateRecipe(id2, "spaghetti", listOf("lettuce", "croutons"), listOf("chop lettuce", "toss")))
    }

    @Test
    fun `updateRecipe allows keeping the same name`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        assertTrue(recipeManager.updateRecipe(id, "spaghetti", listOf("pasta", "tomato sauce", "parmesan"), listOf("boil pasta", "add sauce")))
    }

    @Test
    fun `updateRecipe preserves owner`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        recipeManager.updateRecipe(id, "spaghetti", listOf("pasta", "pesto"), listOf("boil pasta", "mix with pesto"))
        assertTrue(recipeManager.getRecipe(id)!!.contains("user1"))
    }

    // --- deleteRecipe ---

    @Test
    fun `deleteRecipe returns true for existing recipe`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        assertTrue(recipeManager.deleteRecipe(id))
    }

    @Test
    fun `deleteRecipe returns false for nonexistent id`() {
        assertFalse(recipeManager.deleteRecipe("nonexistent"))
    }

    @Test
    fun `deleteRecipe removes recipe from getRecipe`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        recipeManager.deleteRecipe(id)
        assertNull(recipeManager.getRecipe(id))
    }

    // --- searchRecipeByIngredient (reverse index) ---

    @Test
    fun `searchRecipeByIngredient returns matching recipes`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        recipeManager.addRecipe("user1", "caesar salad", listOf("lettuce", "croutons"), listOf("chop lettuce", "toss"))
        assertEquals(listOf(id), recipeManager.searchRecipeByIngredient("pasta"))
    }

    @Test
    fun `searchRecipeByIngredient returns empty for no match`() {
        recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))
        assertEquals(emptyList(), recipeManager.searchRecipeByIngredient("avocado"))
    }

    @Test
    fun `searchRecipeByIngredient sorts by ingredient count descending then by id`() {
        val id1 = recipeManager.addRecipe("user1", "simple pasta", listOf("pasta", "olive oil"), listOf("boil", "drizzle"))!!
        val id2 = recipeManager.addRecipe("user1", "loaded pasta", listOf("pasta", "olive oil", "garlic", "parmesan"), listOf("boil", "saute", "toss"))!!
        val results = recipeManager.searchRecipeByIngredient("pasta")
        assertEquals(listOf(id2, id1), results)
    }

    @Test
    fun `searchRecipeByIngredient updates after deletion`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil pasta", "add sauce"))!!
        recipeManager.deleteRecipe(id)
        assertEquals(emptyList(), recipeManager.searchRecipeByIngredient("pasta"))
    }

    @Test
    fun `searchRecipeByIngredient updates after recipe update`() {
        val id = recipeManager.addRecipe("user1", "stir fry", listOf("tofu", "soy sauce"), listOf("fry tofu", "add sauce"))!!
        recipeManager.updateRecipe(id, "stir fry", listOf("chicken", "soy sauce"), listOf("fry chicken", "add sauce"))
        assertEquals(emptyList(), recipeManager.searchRecipeByIngredient("tofu"))
        assertEquals(listOf(id), recipeManager.searchRecipeByIngredient("chicken"))
    }

    // --- searchRecipeByName ---

    @Test
    fun `searchRecipeByName returns matching recipes`() {
        val id = recipeManager.addRecipe("user1", "spaghetti bolognese", listOf("pasta", "beef"), listOf("cook"))!!
        assertEquals(listOf(id), recipeManager.searchRecipeByName("bolognese"))
    }

    @Test
    fun `searchRecipeByName returns empty for no match`() {
        recipeManager.addRecipe("user1", "spaghetti", listOf("pasta"), listOf("boil"))
        assertEquals(emptyList(), recipeManager.searchRecipeByName("risotto"))
    }

    // --- getRecipesByUser (reverse index) ---

    @Test
    fun `getRecipesByUser returns recipes owned by user`() {
        val id1 = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil", "mix"))!!
        val id2 = recipeManager.addRecipe("user1", "caesar salad", listOf("lettuce", "croutons"), listOf("chop", "toss"))!!
        recipeManager.addRecipe("user2", "tomato soup", listOf("tomatoes", "broth"), listOf("simmer", "blend"))
        val results = recipeManager.getRecipesByUser("user1")
        assertTrue(results.containsAll(listOf(id1, id2)))
        assertEquals(2, results.size)
    }

    @Test
    fun `getRecipesByUser returns empty for unknown user`() {
        assertEquals(emptyList(), recipeManager.getRecipesByUser("nobody"))
    }

    @Test
    fun `getRecipesByUser updates after deletion`() {
        val id = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil", "mix"))!!
        recipeManager.deleteRecipe(id)
        assertEquals(emptyList(), recipeManager.getRecipesByUser("user1"))
    }

    // --- cascade deletion ---

    @Test
    fun `deleteRecipe cascades to reviews`() {
        val recipeId = recipeManager.addRecipe("user1", "spaghetti", listOf("pasta", "tomato sauce"), listOf("boil", "mix"))!!
        val reviewId = reviewManager.addReview("user2", recipeId, 5, "Absolutely delicious!")
        recipeManager.deleteRecipe(recipeId)
        assertNull(reviewManager.getReview(reviewId))
        assertEquals(emptyList(), reviewManager.getReviewsForRecipe(recipeId))
    }
}
