package cvut.fel.zan.movieapp.data.repository

import cvut.fel.zan.movieapp.data.db.UserProfil.UserProfile
import cvut.fel.zan.movieapp.data.db.UserProfil.UserProfileDao

class UserProfileRepository(private val profileDao: UserProfileDao) {
    suspend fun getProfile(): UserProfile? = profileDao.getProfile()
    suspend fun saveProfile(profile: UserProfile) = profileDao.saveProfile(profile)
    suspend fun updateProfile(profile: UserProfile) = profileDao.updateProfile(profile)
}