package com.example.pingmod.client;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class PingModSodiumConfig implements ConfigEntryPoint {
    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        builder.registerOwnModOptions()
            .addPage(builder.createOptionPage()
                .setName(Component.translatable("options.pingmod.sodiumPage"))
                .addOptionGroup(builder.createOptionGroup()
                    .addOption(builder.createBooleanOption(Identifier.fromNamespaceAndPath("pingmod", "hide_covered_blocks"))
                        .setName(Component.translatable("options.pingmod.hideCoveredBlocks"))
                        .setTooltip(Component.translatable("options.pingmod.hideCoveredBlocks.tooltip"))
                        .setDefaultValue(true)
                        .setBinding(VisibilityConfig::setEnabled, VisibilityConfig::isEnabled)
                        .setStorageHandler(() -> {})
                    )
                    .addOption(builder.createBooleanOption(Identifier.fromNamespaceAndPath("pingmod", "particle_culling"))
                        .setName(Component.translatable("options.pingmod.particleCulling"))
                        .setTooltip(Component.translatable("options.pingmod.particleCulling.tooltip"))
                        .setDefaultValue(true)
                        .setBinding(ParticleCullingConfig::setEnabled, ParticleCullingConfig::isEnabled)
                        .setStorageHandler(() -> {})
                    )
                )
            );
    }
}
