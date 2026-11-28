package com.example.pingmod.mixin;

import com.example.pingmod.client.VisibilityConfig;
import com.example.pingmod.mixin.accessor.OptionsSubScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VideoSettingsScreen.class)
abstract class VideoSettingsScreenMixin {
    @Inject(method = "addOptions", at = @At("TAIL"))
    private void pingmod$addCoveredBlocksOption(CallbackInfo ci) {
        OptionsList list = ((OptionsSubScreenAccessor) (Object) this).pingmod$getList();
        if (list == null) {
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
        list.addSmall(option);
    }
}
