package dev.svrt.domiirl.mbf.mixin.map;

//? if >=1.21.2 {
import com.mojang.blaze3d.vertex.PoseStack;
import dev.svrt.domiirl.mbf.accessor.MapDecorationLookState;
import dev.svrt.domiirl.mbf.map.MapBannerHolder;
import dev.svrt.domiirl.mbf.map.MapBannerIcons;
import dev.svrt.domiirl.mbf.map.MapBannerLook;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;
import java.util.List;

@Mixin(MapRenderer.class)
public abstract class MapRendererMixin {

	// The render states are made from the decorations one by one, in the same order
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void mbf$extractBannerLooks(MapId mapId, MapItemSavedData mapData, MapRenderState mapRenderState, CallbackInfo ci) {
		List<MapBannerLook> looks = ((MapBannerHolder) mapData).mbf$looks();
		Iterator<MapRenderState.MapDecorationRenderState> states = mapRenderState.decorations.iterator();
		for (MapDecoration decoration : mapData.getDecorations()) {
			if (!states.hasNext()) {
				return;
			}
			((MapDecorationLookState) states.next()).mbf$setLook(looks.isEmpty() ? null : MapBannerLook.find(looks, decoration));
		}
	}

	//? if >26.3 {
	/*@Inject(method = "submit", at = @At("TAIL"))
	*///?} else {
	@Inject(method = "render", at = @At("TAIL"))
	//?}
	private void mbf$drawBannerLooks(MapRenderState mapRenderState, PoseStack poseStack, SubmitNodeCollector buffers, boolean onlyFrame, int light, CallbackInfo ci) {
		if (!MapBannerIcons.enabled()) {
			return;
		}
		int index = 0;
		for (MapRenderState.MapDecorationRenderState decoration : mapRenderState.decorations) {
			if (!onlyFrame || decoration.renderOnFrame) {
				MapBannerLook look = ((MapDecorationLookState) decoration).mbf$look();
				if (look != null) {
					MapBannerIcons.draw(poseStack, buffers, look, decoration.x, decoration.y, decoration.rot, index, light);
				}
				index++;
			}
		}
	}
}
//?}
