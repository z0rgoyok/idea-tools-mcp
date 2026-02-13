package com.github.hechtcarmel.jetbrainsindexmcpplugin.tools.project

import com.github.hechtcarmel.jetbrainsindexmcpplugin.constants.ToolNames
import com.github.hechtcarmel.jetbrainsindexmcpplugin.server.models.ToolCallResult
import com.github.hechtcarmel.jetbrainsindexmcpplugin.tools.AbstractMcpTool
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionPlaces
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

@Suppress("unused")
class SyncGradleProjectsTool : AbstractMcpTool() {
    override val name = ToolNames.GRADLE_SYNC

    override val description = """
        Refresh Gradle project metadata and dependencies.
        Use after changes to Gradle files (settings/build.gradle, etc.).
    """.trimIndent()

    override val inputSchema: JsonObject = buildJsonObject {
        put("type", "object")
        putJsonObject("properties") {
            putJsonObject("project_path") {
                put("type", "string")
                put("description", "Absolute path to project root. Only needed when multiple projects are open.")
            }
        }
        putJsonArray("required") {}
    }

    override val requiresPsiSync: Boolean = false

    override suspend fun doExecute(
        project: Project,
        @Suppress("UNUSED_PARAMETER") arguments: JsonObject,
    ): ToolCallResult {
        if (!isGradleProject(project)) {
            return createErrorResult(
                "Current project is not a Gradle project (missing settings.gradle/settings.gradle.kts/build.gradle/build.gradle.kts)."
            )
        }

        val actionId = findGradleSyncActionId()
            ?: return createErrorResult(
                "Could not find IDE action for Gradle sync. Ensure Gradle support is available for this IDE."
            )

        val action = ActionManager.getInstance().getAction(actionId)
            ?: return createErrorResult("Gradle sync action '$actionId' is unavailable.")

        return runCatching {
            ApplicationManager.getApplication().invokeAndWait {
                ActionManager.getInstance().tryToExecute(
                    action,
                    null,
                    null,
                    ActionPlaces.UNKNOWN,
                    false
                )
            }
            createSuccessResult("Gradle sync started via action '$actionId'.")
        }.getOrElse { e ->
            createErrorResult("Failed to start Gradle sync: ${e.message ?: "Unknown error"}")
        }
    }

    private fun isGradleProject(project: Project): Boolean {
        val basePath = project.basePath ?: return false
        val baseDir = LocalFileSystem.getInstance().findFileByPath(basePath) ?: return false
        return GRADLE_MARKER_FILES.any { baseDir.findChild(it) != null }
    }

    private fun findGradleSyncActionId(): String? {
        val actionManager = ActionManager.getInstance()
        return GRADLE_SYNC_ACTION_IDS.firstOrNull { actionManager.getAction(it) != null }
    }

    companion object {
        private val GRADLE_MARKER_FILES = listOf(
            "settings.gradle",
            "settings.gradle.kts",
            "build.gradle",
            "build.gradle.kts",
            "gradlew",
            "gradlew.bat"
        )

        private val GRADLE_SYNC_ACTION_IDS = listOf(
            "ExternalSystem.RefreshAllProjects",
            "ExternalSystemProjectRefreshAction",
            "ExternalSystem.RefreshProject",
            "ExternalSystem.Project.Refresh"
        )
    }
}
