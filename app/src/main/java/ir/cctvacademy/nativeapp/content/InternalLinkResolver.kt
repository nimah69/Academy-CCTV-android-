package ir.cctvacademy.nativeapp.content

/** Outcome of resolving an internal source reference (for example "#t17") to a native destination. */
sealed interface LinkResolution {
    /** The target is a topic that exists in the loaded content; navigate to it. */
    data class Topic(val topicId: String) : LinkResolution

    /** Blank, malformed or not-yet-migrated target; the UI shows a controlled message instead of failing. */
    data class Missing(val target: String) : LinkResolution
}

/**
 * Chapter- and topic-independent resolver shared by every chapter, so link behaviour does not
 * depend on which topic is open. It never changes source ids: the target is matched verbatim
 * (after dropping a leading "#") against the ids of the loaded topics.
 */
object InternalLinkResolver {
    fun resolve(rawTarget: String, knownTopicIds: Set<String>): LinkResolution {
        val id = rawTarget.trim().removePrefix("#").trim()
        return if (id.isNotEmpty() && id in knownTopicIds) LinkResolution.Topic(id) else LinkResolution.Missing(id.ifEmpty { rawTarget.trim() })
    }
}
