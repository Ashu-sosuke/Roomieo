package com.roomieo.app.core.data.repository

import com.roomieo.app.R
import com.roomieo.app.core.model.Gender
import com.roomieo.app.core.model.UserProfile
import com.roomieo.app.core.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

interface ProfileRepository {
    val currentProfile: StateFlow<UserProfile>
    suspend fun saveProfile(profile: UserProfile): Result<Unit>
    suspend fun updateProfile(transform: (UserProfile) -> UserProfile): Result<UserProfile>
}

class MockProfileRepository : ProfileRepository {

    private val initialProfile = UserProfile(
        id = UUID.randomUUID().toString(),
        fullName = "Aarav Sharma",
        age = 22,
        gender = Gender.MALE,
        collegeOrWorkplace = "Graphic Era University",
        occupation = "Computer Science Student",
        city = "Dehradun",
        locality = "Rajpur Road",
        avatarEmoji = "👨‍💻",
        avatarResId = R.drawable.avatar_male_1,
        bio = "Final year CS student. Love tech, weekend football and early morning tea.",
        interests = setOf("Tech", "Fitness", "Gaming", "Travel"),
        lookingForVibe = setOf("Friendly flatmate", "Peaceful environment"),
        role = UserRole.SEEKER
    )

    private val _currentProfile = MutableStateFlow(initialProfile)
    override val currentProfile: StateFlow<UserProfile> = _currentProfile.asStateFlow()

    companion object {
        val instance: MockProfileRepository by lazy { MockProfileRepository() }
    }

    override suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        _currentProfile.value = profile
        return Result.success(Unit)
    }

    override suspend fun updateProfile(transform: (UserProfile) -> UserProfile): Result<UserProfile> {
        val updated = transform(_currentProfile.value)
        _currentProfile.value = updated
        return Result.success(updated)
    }
}
