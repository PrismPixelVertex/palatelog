package com.prismpixelvertex.palatelog

import com.prismpixelvertex.palatelog.core.sync.GoogleDriveSyncClient
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoogleDriveSyncClientTest {

    @Test
    fun buildFamilyFolderSearchQuery_restrictsToOwnedNonTrashedFolders() {
        val query = GoogleDriveSyncClient.buildFamilyFolderSearchQuery()
        assertTrue(query.contains("name = 'PalateLog_Family'"))
        assertTrue(query.contains("mimeType = 'application/vnd.google-apps.folder'"))
        assertTrue(query.contains("'me' in owners"))
        assertTrue(query.contains("trashed = false"))
    }

    @Test
    fun isAppNotAuthorizedError_detectsDrive403OwnershipErrors() {
        val appNotAuthorizedChildBody = """
            {"error":{"code":403,"errors":[{"reason":"appNotAuthorizedToChild"}]}}
        """.trimIndent()
        val appNotAuthorizedFileBody = """
            {"error":{"code":403,"errors":[{"reason":"appNotAuthorizedToFile"}]}}
        """.trimIndent()
        val insufficientPermissionsBody = """
            {"error":{"code":403,"errors":[{"reason":"insufficientFilePermissions"}]}}
        """.trimIndent()

        assertTrue(GoogleDriveSyncClient.isAppNotAuthorizedError(403, appNotAuthorizedChildBody))
        assertTrue(GoogleDriveSyncClient.isAppNotAuthorizedError(403, appNotAuthorizedFileBody))
        assertTrue(GoogleDriveSyncClient.isAppNotAuthorizedError(403, insufficientPermissionsBody))
    }

    @Test
    fun isAppNotAuthorizedError_ignoresNon403OrUnrelated403Errors() {
        val appNotAuthorizedBody = """{"error":{"errors":[{"reason":"appNotAuthorizedToChild"}]}}"""
        val rateLimit403Body = """{"error":{"code":403,"errors":[{"reason":"userRateLimitExceeded"}]}}"""

        assertFalse(GoogleDriveSyncClient.isAppNotAuthorizedError(404, appNotAuthorizedBody))
        assertFalse(GoogleDriveSyncClient.isAppNotAuthorizedError(401, appNotAuthorizedBody))
        assertFalse(GoogleDriveSyncClient.isAppNotAuthorizedError(403, rateLimit403Body))
    }
}
