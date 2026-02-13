package com.github.hechtcarmel.jetbrainsindexmcpplugin.tools

import com.github.hechtcarmel.jetbrainsindexmcpplugin.server.models.ContentBlock
import com.github.hechtcarmel.jetbrainsindexmcpplugin.server.models.ToolCallResult
import com.intellij.openapi.project.Project
import kotlinx.serialization.json.JsonObject

/**
 * Minimal shared base class for this isolated tool module.
 */
abstract class AbstractMcpTool : McpTool {

    protected open val requiresPsiSync: Boolean = true

    final override suspend fun execute(project: Project, arguments: JsonObject): ToolCallResult {
        return doExecute(project, arguments)
    }

    protected abstract suspend fun doExecute(project: Project, arguments: JsonObject): ToolCallResult

    protected fun createSuccessResult(message: String): ToolCallResult =
        ToolCallResult(listOf(ContentBlock.Text(message)), isError = false)

    protected fun createErrorResult(message: String): ToolCallResult =
        ToolCallResult(listOf(ContentBlock.Text(message)), isError = true)
}
