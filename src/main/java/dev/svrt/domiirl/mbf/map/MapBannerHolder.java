package dev.svrt.domiirl.mbf.map;

import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

// Implemented on MapItemSavedData
public interface MapBannerHolder {

	// Server: the last look seen per banner marker id, from the world or from any copy of the map
	Map<String, MapBannerLook> mbf$knownLooks();

	// Client: the looks read from a copy of the map, and the tag they came from
	List<MapBannerLook> mbf$looks();

	@Nullable Tag mbf$looksTag();

	void mbf$setLooks(@Nullable Tag tag, List<MapBannerLook> looks);
}
