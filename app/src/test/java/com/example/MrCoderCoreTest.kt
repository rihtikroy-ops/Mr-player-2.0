package com.example

import com.example.buildengine.ErrorSanitizer
import com.example.buildengine.OfflineBuildVerifier
import com.example.data.ProjectTemplate
import com.example.data.SnapshotManager
import com.example.data.WorkspaceStore
import com.example.repomap.RepoMapBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class MrCoderCoreTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `workspace scaffolds templates and offline verifier passes`() {
        val workspaceDir = tmp.newFolder("workspace")
        val store = WorkspaceStore(workspaceDir)
        store.ensureRoot()
        val project = store.createProject("demo-notes", ProjectTemplate.NOTES)!!

        val result = OfflineBuildVerifier.verifyAndPackage(project)
        assertTrue("Expected offline verification to succeed: ${result.log}", result.success)
        assertNotNull(result.artifactFile)
        assertTrue(result.artifactFile!!.exists())
        assertTrue(result.checkedFiles >= 4)
    }

    @Test
    fun `offline verifier catches unbalanced kotlin braces and sanitizes paths`() {
        val workspaceDir = tmp.newFolder("workspace")
        val store = WorkspaceStore(workspaceDir)
        store.ensureRoot()
        val project = store.scaffoldSampleProject()

        val mainKt = File(project, "app/src/main/java/com/mrcoder/defaultapp/MainActivity.kt")
        mainKt.appendText("\nfun broken() {\n")

        val result = OfflineBuildVerifier.verifyAndPackage(project)
        assertFalse(result.success)
        val err = result.error
        assertNotNull(err)
        assertEquals(ErrorSanitizer.Stage.KOTLIN, err!!.stage)
        assertFalse(err.summary.contains(project.absolutePath))
    }

    @Test
    fun `repomap indexes symbols and respects token budget`() {
        val workspaceDir = tmp.newFolder("workspace")
        val store = WorkspaceStore(workspaceDir)
        store.ensureRoot()
        val project = store.createProject("calc-app", ProjectTemplate.CALCULATOR)!!

        val index = RepoMapBuilder.buildIndex(project)
        assertTrue(index.files.isNotEmpty())
        assertTrue(index.totalSymbols > 0)

        val compactMap = RepoMapBuilder.renderMap(index, maxTokens = 120)
        assertTrue(RepoMapBuilder.estimateTokens(compactMap) <= 130)
    }

    @Test
    fun `snapshot manager creates and restores workspace checkpoints`() {
        val workspaceDir = tmp.newFolder("workspace")
        val snapshotsDir = tmp.newFolder("snapshots")
        val store = WorkspaceStore(workspaceDir)
        store.ensureRoot()
        val project = store.scaffoldSampleProject()
        val snapshots = SnapshotManager(workspaceDir, snapshotsDir)

        val target = File(project, "README_TEST.txt").apply { writeText("v1-clean") }
        val snap = snapshots.create("before-edit")
        assertTrue(snap.fileCount > 0)

        target.writeText("v2-broken")
        assertTrue(snapshots.restore(snap.id))
        assertEquals("v1-clean", target.readText())
    }
}
