package recipes

interface UserManager {
    fun addUser(name: String): UserId
    fun getUser(userId: UserId): User?
    fun deleteUser(userId: UserId): Boolean
}
