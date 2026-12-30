package com.studymaster.ai.data.backup

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupArchivePathPolicyTest {
    private val database = "study_master_local.db"
    private val manifest = "manifest.json"

    @Test fun acceptsOnlyManagedArchiveRoots() {
        assertTrue(BackupArchivePathPolicy.isAllowed(manifest, database, manifest))
        assertTrue(BackupArchivePathPolicy.isAllowed("database/$database", database, manifest))
        assertTrue(BackupArchivePathPolicy.isAllowed("student-data/student-a/profile.json", database, manifest))
        assertTrue(BackupArchivePathPolicy.isAllowed("books/book-a/content.epub", database, manifest))
    }

    @Test fun rejectsTraversalAndUnexpectedRoots() {
        listOf(
            "", "/absolute/file", "../escape", "student-data/../escape",
            "student-data//empty", "books/./content", "other/file",
            "database/other.db", "student-data\\\\escape"
        ).forEach { path ->
            assertFalse("Unexpectedly accepted: $path", BackupArchivePathPolicy.isAllowed(path, database, manifest))
        }
    }

    @Test fun resolvesChildrenOnlyInsideCanonicalRoot() {
        val root = createTempDir(prefix = "backup-root-")
        try {
            val child = BackupArchivePathPolicy.resolveChild(root, "student-a/books/book.epub")
            assertTrue(child.path.startsWith(root.canonicalPath + File.separator))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsCanonicalPathEscape() {
        val root = createTempDir(prefix = "backup-root-")
        try {
            BackupArchivePathPolicy.resolveChild(root, "../outside.txt")
        } finally {
            root.deleteRecursively()
        }
    }
}
