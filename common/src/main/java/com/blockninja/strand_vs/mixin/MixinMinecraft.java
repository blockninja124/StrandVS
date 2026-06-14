package com.blockninja.strand_vs.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.blockninja.strand_vs.StrandVSMod;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    
    @Inject(at = @At("TAIL"), method = "<init>")
    private void init(CallbackInfo info) {
        
        StrandVSMod.getLOG().info("This line is printed by an example mod common mixin!");
        StrandVSMod.getLOG().info("MC Version: {}", Minecraft.getInstance().getVersionType());
    }
}