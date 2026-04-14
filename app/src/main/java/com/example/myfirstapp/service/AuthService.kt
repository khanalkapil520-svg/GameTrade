package com.example.myfirstapp.service

import android.content.Context
import android.util.Patterns
import com.example.myfirstapp.model.User
import com.example.myfirstapp.model.UserRole
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

class AuthService(context: Context) {

    private val prefs = context.getSharedPreferences("gametrade_auth", Context.MODE_PRIVATE)
    private val usersKey = "users"

    init {
        seedAdminIfNeeded()
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        role: UserRole
    ): Result<User> {
        delay(300)

        if (!isValidEmail(email)) {
            return Result.failure(Exception("Enter a valid email address"))
        }

        if (!isValidPassword(password)) {
            return Result.failure(Exception("Password must be at least 6 characters"))
        }

        val users = loadStoredUsers().toMutableList()

        if (users.any { it.user.email.equals(email.trim(), ignoreCase = true) }) {
            return Result.failure(Exception("Email already exists"))
        }

        val newUser = User(
            id = System.currentTimeMillis().toString(),
            name = name.trim(),
            email = email.trim(),
            role = role,
            avatarUrl = null
        )

        users.add(StoredUser(newUser, password))
        saveStoredUsers(users)

        return Result.success(newUser)
    }

    suspend fun login(email: String, password: String): Result<User> {
        delay(300)

        val users = loadStoredUsers()
        val foundUser = users.find { it.user.email.equals(email.trim(), ignoreCase = true) }
            ?: return Result.failure(Exception("Invalid email or password"))

        return if (foundUser.password == password) {
            Result.success(foundUser.user)
        } else {
            Result.failure(Exception("Invalid email or password"))
        }
    }

    suspend fun updateUser(updatedUser: User): Result<User> {
        delay(200)

        val users = loadStoredUsers().toMutableList()
        val index = users.indexOfFirst { it.user.id == updatedUser.id }

        if (index == -1) {
            return Result.failure(Exception("User not found"))
        }

        users[index] = users[index].copy(user = updatedUser)
        saveStoredUsers(users)

        return Result.success(updatedUser)
    }

    fun getAllUsers(): List<User> {
        return loadStoredUsers().map { it.user }
    }

    fun deleteUser(userId: String): Boolean {
        val users = loadStoredUsers().toMutableList()
        val userToDelete = users.find { it.user.id == userId } ?: return false

        if (userToDelete.user.role == UserRole.ADMIN) return false

        val removed = users.removeAll { it.user.id == userId }
        if (removed) {
            saveStoredUsers(users)
        }
        return removed
    }

    private fun seedAdminIfNeeded() {
        val users = loadStoredUsers().toMutableList()
        val hasAdmin = users.any { it.user.email.equals("admin@gametrade.com", ignoreCase = true) }

        if (!hasAdmin) {
            users.add(
                StoredUser(
                    user = User(
                        id = "1",
                        name = "Admin User",
                        email = "admin@gametrade.com",
                        role = UserRole.ADMIN,
                        avatarUrl = null
                    ),
                    password = "Admin123"
                )
            )
            saveStoredUsers(users)
        }
    }

    private fun loadStoredUsers(): List<StoredUser> {
        val raw = prefs.getString(usersKey, null) ?: return emptyList()
        val jsonArray = JSONArray(raw)
        val users = mutableListOf<StoredUser>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)

            val user = User(
                id = obj.getString("id"),
                name = obj.getString("name"),
                email = obj.getString("email"),
                role = UserRole.valueOf(obj.getString("role")),
                avatarUrl = if (obj.isNull("avatarUrl")) null else obj.getString("avatarUrl")
            )

            users.add(
                StoredUser(
                    user = user,
                    password = obj.getString("password")
                )
            )
        }

        return users
    }

    private fun saveStoredUsers(users: List<StoredUser>) {
        val jsonArray = JSONArray()

        users.forEach { storedUser ->
            val obj = JSONObject().apply {
                put("id", storedUser.user.id)
                put("name", storedUser.user.name)
                put("email", storedUser.user.email)
                put("role", storedUser.user.role.name)
                put("avatarUrl", storedUser.user.avatarUrl)
                put("password", storedUser.password)
            }
            jsonArray.put(obj)
        }

        prefs.edit().putString(usersKey, jsonArray.toString()).apply()
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    private data class StoredUser(
        val user: User,
        val password: String
    )
}
