package app.limpet.session

import java.io.File

/** Everything needed to start a shell process in a terminal session. */
data class ShellCommand(
    /** Absolute path of the executable. */
    val executable: String,
    /** Full argv, including argv[0]. */
    val arguments: List<String>,
    /** Working directory. */
    val workingDirectory: String,
    /** Environment as `NAME=value` entries, sorted by name. */
    val environment: List<String>,
)

/** Builds the command line and environment of shell sessions. */
object ShellEnvironment {

    const val SYSTEM_SHELL = "/system/bin/sh"

    /** Used when the app process has no PATH of its own. */
    const val DEFAULT_SYSTEM_PATH = "/system/bin:/system/xbin"

    /**
     * Variables Android sets for every process. They are passed through so that system tools
     * started from the shell (am, pm, dalvikvm, ...) find the runtime.
     */
    val PASSED_THROUGH = listOf(
        "ANDROID_ART_ROOT",
        "ANDROID_ASSETS",
        "ANDROID_DATA",
        "ANDROID_I18N_ROOT",
        "ANDROID_ROOT",
        "ANDROID_STORAGE",
        "ANDROID_TZDATA_ROOT",
        "BOOTCLASSPATH",
        "DEX2OATBOOTCLASSPATH",
        "EXTERNAL_STORAGE",
        "SYSTEMSERVERCLASSPATH",
    )

    /**
     * The Android system shell as a login shell, started in [home].
     *
     * @param home the user's home directory, inside the app's files directory
     * @param tmp directory for temporary files, inside the app's cache directory
     * @param systemEnv the environment of the app process, usually [System.getenv]
     */
    fun systemShell(home: File, tmp: File, systemEnv: Map<String, String>): ShellCommand {
        val env = sortedMapOf<String, String>()
        for (name in PASSED_THROUGH) {
            systemEnv[name]?.let { env[name] = it }
        }
        env["PATH"] = systemEnv["PATH"]?.takeIf { it.isNotBlank() } ?: DEFAULT_SYSTEM_PATH
        env["HOME"] = home.absolutePath
        env["TMPDIR"] = tmp.absolutePath
        env["SHELL"] = SYSTEM_SHELL
        env["TERM"] = "xterm-256color"
        env["COLORTERM"] = "truecolor"
        env["LANG"] = "en_US.UTF-8"

        return ShellCommand(
            executable = SYSTEM_SHELL,
            // A leading "-" in argv[0] makes the shell a login shell.
            arguments = listOf("-" + File(SYSTEM_SHELL).name),
            workingDirectory = home.absolutePath,
            environment = env.map { (name, value) -> "$name=$value" },
        )
    }
}
