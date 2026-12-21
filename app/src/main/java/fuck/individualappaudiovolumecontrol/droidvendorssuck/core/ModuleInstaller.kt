package fuck.individualappaudiovolumecontrol.droidvendorssuck.core

import android.content.Context
import android.content.pm.PackageManager
import java.io.File

class ModuleInstaller(private val context: Context) {
    data class InstallResult(
        val success: Boolean,
        val output: String,
        val manager: RootManager
    )

    data class DetectionResult(
        val manager: RootManager,
        val hasAPatchPackage: Boolean,
        val hasAPatchBinary: Boolean
    )

    enum class RootManager(val label: String) {
        APATCH("APatch"),
        NONE("None")
    }

    fun detectRootManager(): RootManager = detectRootManagerDetails().manager

    fun detectRootManagerDetails(): DetectionResult {
        val hasAPatchPackage = isPackageInstalled(context.packageManager, APATCH_PACKAGE)
        val hasAPatchBinary = isAPatchBinaryAvailable()
        val manager = if (hasAPatchPackage || hasAPatchBinary) RootManager.APATCH else RootManager.NONE
        return DetectionResult(
            manager = manager,
            hasAPatchPackage = hasAPatchPackage,
            hasAPatchBinary = hasAPatchBinary
        )
    }

    fun installBundledModule(manager: RootManager): InstallResult {
        if (manager != RootManager.APATCH) {
            return InstallResult(false, "APatch was not detected.", manager)
        }
        val moduleFile = copyModuleToCache() ?: return InstallResult(
            false,
            "Failed to access bundled APatch module.",
            manager
        )
        val command = "${shellQuote(APD_PATH)} module install ${shellQuote(moduleFile.absolutePath)}"
        return runSuCommand(command, manager)
    }

    private fun copyModuleToCache(): File? = runCatching {
        val cacheFile = File(context.cacheDir, MODULE_NAME)
        context.assets.open(MODULE_NAME).use { input ->
            cacheFile.outputStream().use { output -> input.copyTo(output) }
        }
        cacheFile
    }.getOrNull()

    private fun runSuCommand(command: String, manager: RootManager): InstallResult = runCatching {
        val process = ProcessBuilder("su", "-c", command)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText().trim()
        val exitCode = process.waitFor()
        InstallResult(exitCode == 0, output.ifBlank { "Exit code: $exitCode" }, manager)
    }.getOrElse { err ->
        InstallResult(false, err.javaClass.simpleName + ": " + (err.message ?: "unknown"), manager)
    }

    private fun isPackageInstalled(pm: PackageManager, packageName: String): Boolean =
        runCatching { pm.getPackageInfo(packageName, 0) }.isSuccess

    private fun isAPatchBinaryAvailable(): Boolean = runCatching {
        val process = ProcessBuilder("sh", "-c", "[ -x '$APD_PATH' ]")
            .redirectErrorStream(true)
            .start()
        process.inputStream.bufferedReader().use { it.readText() }
        process.waitFor() == 0
    }.getOrDefault(false)

    private fun shellQuote(value: String): String = "'${value.replace("'", "'\\''")}'"

    companion object {
        const val MODULE_NAME = "IndividualAppAudioVolumeControl-apatch.zip"
        private const val APATCH_PACKAGE = "me.bmax.apatch"
        private const val APD_PATH = "/data/adb/ap/bin/apd"
    }
}
