package com.resb.agencyonline.core.storage

actual class PlatformSessionManager actual constructor() : SessionManager {
   private companion object {
       const val AUTH_TOKEN_KEY = "auth_token"
       const val COMPANY_CODE_KEY = "company_code"
       const val COMPANY_MASTER_CODE_KEY = "company_master_code"
       const val USER_LOGIN_KEY = "user_logged_in"
   }

   override fun getAuthToken(): String? = browserLocalStorageGet(AUTH_TOKEN_KEY)

   override fun saveAuthToken(token: String) {
       browserLocalStorageSet(AUTH_TOKEN_KEY, token)
   }

   override fun getCompanyCode(): String? = browserLocalStorageGet(COMPANY_CODE_KEY)

   override fun saveCompanyCode(code: String) {
       browserLocalStorageSet(COMPANY_CODE_KEY, code)
   }

   override fun getCompanyMasterCode(): String? = browserLocalStorageGet(COMPANY_MASTER_CODE_KEY)

   override fun saveCompanyMasterCode(code: String) {
       browserLocalStorageSet(COMPANY_MASTER_CODE_KEY, code)
   }

   override fun getUserLogin(): Boolean =
       browserLocalStorageGet(USER_LOGIN_KEY)?.toBooleanStrictOrNull() ?: false

   override fun saveUserLogin(login: Boolean) {
       browserLocalStorageSet(USER_LOGIN_KEY, login.toString())
   }

   override fun clearSession() {
       browserLocalStorageRemove(AUTH_TOKEN_KEY)
       browserLocalStorageRemove(COMPANY_CODE_KEY)
       browserLocalStorageRemove(COMPANY_MASTER_CODE_KEY)
       browserLocalStorageRemove(USER_LOGIN_KEY)
   }

   override fun isLoggedIn(): Boolean = !getAuthToken().isNullOrBlank() && getUserLogin()
}