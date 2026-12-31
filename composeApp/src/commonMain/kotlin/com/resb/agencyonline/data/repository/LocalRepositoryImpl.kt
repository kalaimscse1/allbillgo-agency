package com.resb.agencyonline.data.repository

import com.resb.agencyonline.core.storage.SessionManager

// Expect class for platform-specific LocalRepository implementation
expect class LocalRepositoryImpl(
    sessionManager: SessionManager,
) : LocalRepository