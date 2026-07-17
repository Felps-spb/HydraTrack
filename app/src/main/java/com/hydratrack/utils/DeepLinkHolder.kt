package com.hydratrack.utils

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object DeepLinkHolder {

    private val _pendingJoinCode = MutableStateFlow<String?>(null)
    val pendingJoinCode: StateFlow<String?> = _pendingJoinCode.asStateFlow()

    fun setJoinCode(code: String) {
        _pendingJoinCode.value = code.uppercase().trim()
    }

    fun consume(): String? {
        val code = _pendingJoinCode.value
        _pendingJoinCode.value = null
        return code
    }
}
