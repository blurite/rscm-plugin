package io.blurite.rscm.compiler

import io.blurite.rscm.compiler.diagnostics.RscmDiagnostics
import io.blurite.rscm.compiler.fir.RscmFirExtensionRegistrar
import io.blurite.rscm.core.RscmMappingIndex
import org.jetbrains.kotlin.cli.report
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrarAdapter
import java.nio.file.Path

@OptIn(ExperimentalCompilerApi::class)
class RscmCompilerPluginRegistrar : CompilerPluginRegistrar() {
    override val pluginId: String = RscmCommandLineProcessor.PLUGIN_ID

    override val supportsK2: Boolean = true

    override fun ExtensionStorage.registerExtensions(configuration: CompilerConfiguration) {
        val mappingsDirectory = configuration.get(RscmCompilerConfiguration.mappingsDirectory)

        if (mappingsDirectory == null) {
            configuration.report(
                RscmDiagnostics.RSCM_CONFIGURATION_ERROR,
                "The RSCM compiler plugin requires the '${RscmCommandLineProcessor.MAPPINGS_DIRECTORY_OPTION_NAME}' option",
            )
            return
        }

        val mappingIndex =
            try {
                RscmMappingIndex.load(Path.of(mappingsDirectory))
            } catch (exception: IllegalArgumentException) {
                configuration.report(
                    RscmDiagnostics.RSCM_CONFIGURATION_ERROR,
                    exception.message ?: "Unable to load RSCM mappings",
                )
                return
            }

        FirExtensionRegistrarAdapter.registerExtension(RscmFirExtensionRegistrar(mappingIndex))
    }
}
