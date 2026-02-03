package recipes



fun main() {
    val reviewManager = ReviewManagerImpl()
    val recipeManager = RecipeManagerImpl(reviewManager = reviewManager)
    val userManager = UserManagerImpl(recipeManager = recipeManager)

    // --- Users ---
    val alice = userManager.addUser("Alice")
    val bob = userManager.addUser("Bob")
    println("Created users: $alice, $bob")

    // --- Recipes (owned by users) ---
    val spaghettiId = recipeManager.addRecipe(
        userId = alice,
        name = "spaghetti",
        ingredients = listOf("pasta", "sauce", "meatballs"),
        steps = listOf("boil pasta", "heat sauce", "combine")
    )
    val linguineId = recipeManager.addRecipe(
        userId = alice,
        name = "linguine",
        ingredients = listOf("pasta", "sauce", "meatballs", "cheese", "garlic"),
        steps = listOf("boil pasta", "saute garlic", "mix together")
    )
    val saladId = recipeManager.addRecipe(
        userId = bob,
        name = "caesar salad",
        ingredients = listOf("lettuce", "croutons", "parmesan", "dressing"),
        steps = listOf("chop lettuce", "add toppings", "toss with dressing")
    )
    println("Spaghetti: $spaghettiId, Linguine: $linguineId, Salad: $saladId")

    // --- Reverse index: search by ingredient ---
    println("\nRecipes with 'pasta' (should be linguine first, more ingredients): ${recipeManager.searchRecipeByIngredient("pasta")}")
    println("Recipes with 'lettuce': ${recipeManager.searchRecipeByIngredient("lettuce")}")

    // --- Reverse index: recipes by user ---
    println("Alice's recipes: ${recipeManager.getRecipesByUser(alice)}")
    println("Bob's recipes: ${recipeManager.getRecipesByUser(bob)}")

    // --- Reviews ---
    val review1 = reviewManager.addReview(bob, spaghettiId!!, 5, "Amazing pasta!")
    val review2 = reviewManager.addReview(bob, linguineId!!, 4, "Great but needs more cheese")
    val review3 = reviewManager.addReview(alice, saladId!!, 3, "Decent salad")
    println("\nReviews created: $review1, $review2, $review3")

    // --- Reverse index: reviews by recipe and user ---
    println("Reviews for spaghetti: ${reviewManager.getReviewsForRecipe(spaghettiId)}")
    println("Bob's reviews: ${reviewManager.getReviewsForUser(bob)}")

    // --- Cascade delete: delete recipe cascades to reviews ---
    println("\nBefore deleting spaghetti - reviews: ${reviewManager.getReviewsForRecipe(spaghettiId)}")
    recipeManager.deleteRecipe(spaghettiId)
    println("After deleting spaghetti - reviews: ${reviewManager.getReviewsForRecipe(spaghettiId)}")
    println("Bob's remaining reviews: ${reviewManager.getReviewsForUser(bob)}")

    // --- Cascade delete: delete user cascades to recipes and reviews ---
    println("\nAlice's recipes before deletion: ${recipeManager.getRecipesByUser(alice)}")
    userManager.deleteUser(alice)
    println("Alice's recipes after deletion: ${recipeManager.getRecipesByUser(alice)}")
    println("Alice's reviews after deletion: ${reviewManager.getReviewsForUser(alice)}")
}
