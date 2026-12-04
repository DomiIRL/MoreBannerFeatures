package dev.svrt.domiirl.mbf.mixin.map;

//? if >=1.21.2 {
import dev.svrt.domiirl.mbf.accessor.MapDecorationLookState;
import dev.svrt.domiirl.mbf.map.MapBannerLook;
import net.minecraft.client.renderer.state.MapRenderState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MapRenderState.MapDecorationRenderState.class)
public abstract class MapDecorationRenderStateMixin implements MapDecorationLookState {

	@Unique
	private @Nullable MapBannerLook mbf$look;

	@Override
	public @Nullable MapBannerLook mbf$look() {
		return this.mbf$look;
	}

	@Override
	public void mbf$setLook(@Nullable MapBannerLook look) {
		this.mbf$look = look;
	}
}
//?}
