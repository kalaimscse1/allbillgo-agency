package com.resb.agencyonline.core.storage

interface SessionManager {
    fun getAuthToken(): String?
    fun saveAuthToken(token: String)
    fun getCompanyCode(): String?
    fun saveCompanyCode(code: String)
    fun getCompanyMasterCode(): String?
    fun saveCompanyMasterCode(code: String)
    fun getUserLogin(): Boolean
    fun saveUserLogin(login: Boolean)
    fun clearSession()
    fun isLoggedIn(): Boolean
}