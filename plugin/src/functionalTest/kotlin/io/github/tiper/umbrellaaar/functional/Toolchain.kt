package io.github.tiper.umbrellaaar.functional

/**
 * The versions every fixture builds with, picked with `-Pumbrellaaar.toolchain=oldest|newest`.
 * `-Pumbrellaaar.agp`, `.kgp` and `.gradle` replace single versions, which is how the canary tries a
 * preview without a release of this list.
 */
internal data class Toolchain(val agp: String, val kgp: String, val gradle: String) {

    /**
     * From AGP 9.6.0-alpha08 the manifest merger ignores `tools:` merge directives in a library's
     * manifest, but for `tools:node` on `<uses-permission>`, and says so in a warning.
     */
    val librariesIgnoreToolsDirectives: Boolean get() = agpAtLeast("9.6.0-alpha08")

    /** Compares as AGP numbers its releases: `9.6.0-alpha08` < `9.6.0-beta01` < `9.6.0-rc01` < `9.6.0`. */
    fun agpAtLeast(version: String): Boolean = agpOrder(agp) >= agpOrder(version)

    companion object {
        private val STAGES = listOf("alpha", "beta", "rc")

        private fun agpOrder(version: String): List<Int> {
            val (release, preview) = version.split('-', limit = 2).let { it[0] to it.getOrNull(1) }
            val numbers = release.split('.').map(String::toInt)
            val stage = preview?.let { tag -> STAGES.indexOfFirst(tag::startsWith).also { require(it >= 0) { "Unknown AGP preview '$version'" } } } ?: STAGES.size
            val build = preview?.dropWhile(Char::isLetter)?.toIntOrNull() ?: 0
            return numbers + stage + build
        }

        private operator fun List<Int>.compareTo(other: List<Int>): Int = zip(other).firstOrNull { (a, b) -> a != b }?.let { (a, b) -> a.compareTo(b) } ?: size.compareTo(other.size)

        private val OLDEST = Toolchain(agp = "9.0.0", kgp = "2.2.10", gradle = "9.1.0")
        private val NEWEST = Toolchain(agp = "9.5.0", kgp = "2.4.21", gradle = "9.8.2")

        val current: Toolchain = when (val name = System.getProperty("umbrellaaar.toolchain", "oldest")) {
            "oldest" -> OLDEST
            "newest" -> NEWEST
            else -> error("Unknown toolchain '$name': expected oldest or newest")
        }.run {
            copy(
                agp = System.getProperty("umbrellaaar.agp", agp),
                kgp = System.getProperty("umbrellaaar.kgp", kgp),
                gradle = System.getProperty("umbrellaaar.gradle", gradle),
            )
        }
    }
}
