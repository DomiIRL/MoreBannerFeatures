package dev.svrt.domiirl.mbf.mixin.map;

import dev.svrt.domiirl.mbf.map.MapBannerTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

	@Inject(method = "tick", at = @At("TAIL"))
	private void mbf$trackMapBanners(CallbackInfo ci) {
		MapBannerTracker.tick((Minecraft) (Object) this);
	}
}
