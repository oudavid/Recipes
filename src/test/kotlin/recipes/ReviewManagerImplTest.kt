package recipes

import kotlin.test.*

class ReviewManagerImplTest {

    private lateinit var reviewManager: ReviewManagerImpl

    @BeforeTest
    fun setUp() {
        reviewManager = ReviewManagerImpl()
    }

    // --- addReview ---

    @Test
    fun `addReview returns a review id`() {
        val id = reviewManager.addReview("user1", "recipe1", 5, "Absolutely delicious!")
        assertNotNull(id)
    }

    @Test
    fun `addReview generates unique ids`() {
        val id1 = reviewManager.addReview("user1", "recipe1", 5, "Loved the flavors")
        val id2 = reviewManager.addReview("user1", "recipe2", 3, "A bit too salty")
        assertNotEquals(id1, id2)
    }

    // --- getReview ---

    @Test
    fun `getReview returns review for existing id`() {
        val id = reviewManager.addReview("user1", "recipe1", 5, "Absolutely delicious!")
        val review = reviewManager.getReview(id)
        assertNotNull(review)
        assertEquals("user1", review.userId)
        assertEquals("recipe1", review.recipeId)
        assertEquals(5, review.rating)
        assertEquals("Absolutely delicious!", review.text)
    }

    @Test
    fun `getReview returns null for nonexistent id`() {
        assertNull(reviewManager.getReview("nonexistent"))
    }

    // --- deleteReview ---

    @Test
    fun `deleteReview returns true for existing review`() {
        val id = reviewManager.addReview("user1", "recipe1", 5, "Absolutely delicious!")
        assertTrue(reviewManager.deleteReview(id))
    }

    @Test
    fun `deleteReview returns false for nonexistent id`() {
        assertFalse(reviewManager.deleteReview("nonexistent"))
    }

    @Test
    fun `deleteReview removes review from getReview`() {
        val id = reviewManager.addReview("user1", "recipe1", 5, "Absolutely delicious!")
        reviewManager.deleteReview(id)
        assertNull(reviewManager.getReview(id))
    }

    // --- getReviewsForRecipe (reverse index) ---

    @Test
    fun `getReviewsForRecipe returns reviews for recipe`() {
        val r1 = reviewManager.addReview("user1", "recipe1", 5, "Loved the flavors")
        val r2 = reviewManager.addReview("user2", "recipe1", 3, "Could use more seasoning")
        reviewManager.addReview("user1", "recipe2", 4, "Nice and crispy")
        val results = reviewManager.getReviewsForRecipe("recipe1")
        assertEquals(2, results.size)
        assertTrue(results.containsAll(listOf(r1, r2)))
    }

    @Test
    fun `getReviewsForRecipe returns empty for no reviews`() {
        assertEquals(emptyList(), reviewManager.getReviewsForRecipe("recipe1"))
    }

    @Test
    fun `getReviewsForRecipe updates after deletion`() {
        val r1 = reviewManager.addReview("user1", "recipe1", 5, "Loved the flavors")
        reviewManager.deleteReview(r1)
        assertEquals(emptyList(), reviewManager.getReviewsForRecipe("recipe1"))
    }

    // --- getReviewsForUser (reverse index) ---

    @Test
    fun `getReviewsForUser returns reviews by user`() {
        val r1 = reviewManager.addReview("user1", "recipe1", 5, "Loved the flavors")
        val r2 = reviewManager.addReview("user1", "recipe2", 4, "Nice and crispy")
        reviewManager.addReview("user2", "recipe1", 3, "Could use more seasoning")
        val results = reviewManager.getReviewsForUser("user1")
        assertEquals(2, results.size)
        assertTrue(results.containsAll(listOf(r1, r2)))
    }

    @Test
    fun `getReviewsForUser returns empty for unknown user`() {
        assertEquals(emptyList(), reviewManager.getReviewsForUser("nobody"))
    }

    @Test
    fun `getReviewsForUser updates after deletion`() {
        val r1 = reviewManager.addReview("user1", "recipe1", 5, "Loved the flavors")
        reviewManager.deleteReview(r1)
        assertEquals(emptyList(), reviewManager.getReviewsForUser("user1"))
    }

    // --- sorting by most recent ---

    @Test
    fun `getReviewsForRecipe sorts by most recent first`() {
        val r1 = reviewManager.addReview("user1", "recipe1", 5, "Made this yesterday, loved it")
        Thread.sleep(10)
        val r2 = reviewManager.addReview("user2", "recipe1", 3, "Tried it today, not bad")
        val results = reviewManager.getReviewsForRecipe("recipe1")
        assertEquals(listOf(r2, r1), results)
    }

    @Test
    fun `getReviewsForUser sorts by most recent first`() {
        val r1 = reviewManager.addReview("user1", "recipe1", 5, "Made this yesterday, loved it")
        Thread.sleep(10)
        val r2 = reviewManager.addReview("user1", "recipe2", 3, "Tried it today, not bad")
        val results = reviewManager.getReviewsForUser("user1")
        assertEquals(listOf(r2, r1), results)
    }
}
