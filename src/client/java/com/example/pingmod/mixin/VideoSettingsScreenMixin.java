package com.example.pingmod.mixin;

import com.example.pingmod.client.VisibilityConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VideoSettingsScreen.class)
abstract class VideoSettingsScreenMixin {
    @Shadow
    @Nullable
    protected OptionsList list;

    @Inject(method = "addOptions", at = @At("TAIL"))
    private void pingmod$addCoveredBlocksOption(CallbackInfo ci) {
        if (this.list == null) {
            return;
        }

        OptionInstance<Boolean> option = OptionInstance.createBoolean(
            "options.pingmod.hideCoveredBlocks",
            VisibilityConfig.isEnabled(),
            enabled -> {
                VisibilityConfig.setEnabled(enabled);
                Minecraft.getInstance().options.save();
            }
        );
        this.list.addSmall(option);
    }
}
