package com.homeoassist.ai

class DrEahmaRequestException(
    val userMessage: String,
    cause: Throwable
) : Exception(userMessage, cause)
