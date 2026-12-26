package dev.svrt.domiirl.mbf.mixin.map;

//? if <1.21.2 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import dev.svrt.domiirl.mbf.map.MapBannerHolder;
import dev.svrt.domiirl.mbf.map.MapBannerIcons;
import dev.svrt.domiirl.mbf.map.MapBannerLook;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(targets = "net.minecraft.client.gui.MapRenderer$MapInstance")
public abstract class MapInstanceMixin {

	@Shadow
	private MapItemSavedData data;

	@Inject(method = "draw", at = @At("TAIL"))
	private void mbf$drawBannerLooks(PoseStack poseStack, SubmitNodeCollector buffers, boolean onlyFrame, int light, CallbackInfo ci) {
		List<MapBannerLook> looks = ((MapBannerHolder) this.data).mbf$looks();
		if (looks.isEmpty() || !MapBannerIcons.enabled()) {
			return;
		}
		int index = 0;
		for (MapDecoration decoration : this.data.getDecorations()) {
			if (!onlyFrame || decoration.renderOnFrame()) {
				MapBannerLook look = MapBannerLook.find(looks, decoration);
				if (look != null) {
					//? if >=1.20.2 {
					MapBannerIcons.draw(poseStack, buffers, look, decoration.x(), decoration.y(), decoration.rot(), index, light);
					//?} else {
					/^MapBannerIcons.draw(poseStack, buffers, look, decoration.getX(), decoration.getY(), decoration.getRot(), index, light);
					^///?}
				}
				index++;
			}
		}
	}
}
*///?}
