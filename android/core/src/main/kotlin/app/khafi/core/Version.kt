package app.khafi.core

/** A version such as 1.10.2, so that 1.10 comes after 1.9. */
data class Version(private val parts: List<Int>) : Comparable<Version> {
    override fun compareTo(other: Version): Int {
        for (place in 0 until maxOf(parts.size, other.parts.size)) {
            val order = parts.getOrElse(place) { 0 }.compareTo(other.parts.getOrElse(place) { 0 })
            if (order != 0) return order
        }
        return 0
    }

    companion object {
        /** Reads "1.2.0" or a tag like "v1.2.0". Null when it is anything else. */
        fun of(text: String): Version? {
            val parts = text.removePrefix("v").split(".").map { it.toIntOrNull() ?: return null }
            return Version(parts)
        }
    }
}
