package dev.svrt.domiirl.mbf.accessor;

import dev.svrt.domiirl.mbf.map.MapBannerLook;
import org.jetbrains.annotations.Nullable;

public interface MapDecorationLookState {
	@Nullable MapBannerLook mbf$look();

	void mbf$setLook(@Nullable MapBannerLook look);
}
