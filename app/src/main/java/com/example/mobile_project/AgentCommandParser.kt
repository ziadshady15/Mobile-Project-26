package com.example.mobile_project

data class AgentCommand(val type: String, val params: Map<String, String>)

data class AgentReply(val text: String, val command: AgentCommand?)

class AgentCommandParser {
    private val knownTypes = listOf(
        "ADD", "DELETE", "FAV", "FILTER", "OPEN", "CALL", "SMS", "EMAIL", "FILL"
    )

    fun parse(response: String): AgentReply {
        if (!response.contains("||")) {
            return AgentReply(response.trim(), null)
        }
        val parts = response.split("||")
        val text = parts[0].trim()
        val command = parts[1].trim()
        return AgentReply(text, parseCommand(command))
    }

    fun parseCommand(command: String): AgentCommand? {
        if (command.isEmpty()) return null

        val pieces = command.split(";")
        val type = pieces[0].trim().uppercase()
        if (type !in knownTypes) return null

        val params = mutableMapOf<String, String>()
        for (piece in pieces.drop(1)) {
            if (!piece.contains("=")) continue
            val key = piece.substringBefore("=").trim().lowercase()
            val value = piece.substringAfter("=").trim()
            if (key.isNotEmpty()) params[key] = value
        }
        return AgentCommand(type, params)
    }
}
