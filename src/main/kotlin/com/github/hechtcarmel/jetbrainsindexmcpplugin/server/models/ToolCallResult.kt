package com.github.hechtcarmel.jetbrainsindexmcpplugin.server.models

data class ToolCallResult(
    val content: List<ContentBlock>,
    val isError: Boolean = false
)
