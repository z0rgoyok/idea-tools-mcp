package com.github.hechtcarmel.jetbrainsindexmcpplugin.server.models

sealed interface ContentBlock {
    data class Text(val text: String) : ContentBlock
}
