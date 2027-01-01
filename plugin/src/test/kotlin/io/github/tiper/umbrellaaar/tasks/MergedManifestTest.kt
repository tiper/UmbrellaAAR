package io.github.tiper.umbrellaaar.tasks

import java.io.File
import java.lang.reflect.Proxy
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertTrue
import org.gradle.api.logging.Logger

class MergedManifestTest {

    private val dir = createTempDirectory("merged-manifest").toFile()

    /** A [Logger] that keeps what it is asked to warn about. */
    private val warnings = mutableListOf<String>()
    private val logger = Proxy.newProxyInstance(Logger::class.java.classLoader, arrayOf(Logger::class.java)) { _, method, args ->
        if (method.name == "warn" && args?.size == 1) warnings += args[0].toString()
        if (method.returnType == Boolean::class.javaPrimitiveType) false else null
    } as Logger

    private fun manifest(name: String, application: String = "") = File(dir, name).apply {
        writeText(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" xmlns:tools="http://schemas.android.com/tools" package="com.acme.$name">
                <application>$application</application>
            </manifest>
            """.trimIndent(),
        )
    }

    @Test
    fun `the merger's warnings are logged as written, as stock logs them`() {
        val main = manifest("main", """<service android:name="com.acme.Gone%sService" tools:node="remove" />""")

        mergeManifests(main, listOf("lib" to manifest("lib")), packageOverride = "", logger)

        assertTrue(warnings.any { "com.acme.Gone%sService" in it }, "Expected the merger's warning in $warnings")
    }
}
