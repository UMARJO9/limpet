package app.limpet.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ShellEnvironmentTest {

    private val home = File("/app/files/home")
    private val tmp = File("/app/cache/tmp")

    private fun envOf(command: ShellCommand): Map<String, String> =
        command.environment.associate { it.substringBefore('=') to it.substringAfter('=') }

    @Test
    fun startsSystemShellAsLoginShellInHome() {
        val command = ShellEnvironment.systemShell(home, tmp, emptyMap())

        assertEquals("/system/bin/sh", command.executable)
        assertEquals(listOf("-sh"), command.arguments)
        assertEquals(home.absolutePath, command.workingDirectory)
    }

    @Test
    fun setsTerminalAndDirectoryVariables() {
        val env = envOf(ShellEnvironment.systemShell(home, tmp, emptyMap()))

        assertEquals(home.absolutePath, env["HOME"])
        assertEquals(tmp.absolutePath, env["TMPDIR"])
        assertEquals("/system/bin/sh", env["SHELL"])
        assertEquals("xterm-256color", env["TERM"])
        assertEquals("en_US.UTF-8", env["LANG"])
    }

    @Test
    fun keepsSystemPathAndAndroidRuntimeVariables() {
        val system = mapOf(
            "PATH" to "/product/bin:/system/bin",
            "ANDROID_ROOT" to "/system",
            "BOOTCLASSPATH" to "/apex/a.jar:/apex/b.jar",
        )

        val env = envOf(ShellEnvironment.systemShell(home, tmp, system))

        assertEquals("/product/bin:/system/bin", env["PATH"])
        assertEquals("/system", env["ANDROID_ROOT"])
        assertEquals("/apex/a.jar:/apex/b.jar", env["BOOTCLASSPATH"])
    }

    @Test
    fun fallsBackToDefaultPathWhenMissingOrBlank() {
        for (system in listOf(emptyMap(), mapOf("PATH" to " "))) {
            val env = envOf(ShellEnvironment.systemShell(home, tmp, system))
            assertEquals(ShellEnvironment.DEFAULT_SYSTEM_PATH, env["PATH"])
        }
    }

    @Test
    fun doesNotLeakOtherAppVariables() {
        val system = mapOf("CLASSPATH" to "/x.apk", "SECRET_TOKEN" to "x", "ANDROID_DATA" to "/data")

        val env = envOf(ShellEnvironment.systemShell(home, tmp, system))

        assertFalse(env.containsKey("CLASSPATH"))
        assertFalse(env.containsKey("SECRET_TOKEN"))
        assertEquals("/data", env["ANDROID_DATA"])
    }

    @Test
    fun environmentIsSortedAndUnique() {
        val entries = ShellEnvironment.systemShell(home, tmp, mapOf("ANDROID_ROOT" to "/system")).environment
        val names = entries.map { it.substringBefore('=') }

        assertEquals(names.sorted(), names)
        assertEquals(names.toSet().size, names.size)
        assertTrue(entries.all { it.contains('=') })
    }
}
