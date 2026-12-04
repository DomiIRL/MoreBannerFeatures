package dev.svrt.domiirl.mbf.map;

import com.mojang.serialization.DynamicOps;
import dev.svrt.domiirl.mbf.mixin.map.ItemFrameAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.saveddata.maps.MapBanner;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Keeps the banner looks on a carried or framed map in step with the banners it marks
public final class MapBannerSync {

	private MapBannerSync() {
	}

	public static void sync(MapBannerHolder holder, Map<String, MapBanner> markers, Map<String, MapDecoration> decorations,
							ResourceKey<Level> dimension, Player player, ItemStack itemStack, @Nullable ItemFrame frame) {
		// Framed maps are only ticked every 10 ticks, carried ones every tick
		if (frame == null && player.tickCount % 10 != 0) {
			return;
		}
		Map<String, MapBannerLook> known = holder.mbf$knownLooks();
		known.keySet().retainAll(markers.keySet());
		Tag carriedTag = MapBannerLook.read(itemStack);
		if (markers.isEmpty() && carriedTag == null) {
			return;
		}

		//? if >=1.20 {
		Level level = player.level();
		//?} else {
		/*Level level = player.getLevel();
		*///?}
		DynamicOps<Tag> ops = MapBannerLook.ops(level);
		List<MapBannerLook> carried = null;
		List<MapBannerLook> looks = new ArrayList<>();
		for (Map.Entry<String, MapBanner> marker : markers.entrySet()) {
			MapDecoration decoration = decorations.get(marker.getKey());
			if (decoration == null) {
				continue;
			}
			MapBannerLook look = fromWorld(level, dimension, marker.getValue(), decoration);
			if (look == null) {
				look = known.get(marker.getKey());
			}
			if (look == null) {
				// After a restart a copy of the map remembers banners that are not loaded right now
				if (carried == null) {
					carried = MapBannerLook.decode(carriedTag, ops);
				}
				look = MapBannerLook.find(carried, decoration);
			}
			if (look != null) {
				known.put(marker.getKey(), look);
				looks.add(look);
			}
		}

		if (MapBannerLook.write(itemStack, looks, ops) && frame != null) {
			// The frame's item only syncs when its entity data is set to a new stack
			frame.getEntityData().set(ItemFrameAccessor.mbf$dataItem(), itemStack.copy());
		}
	}

	private static @Nullable MapBannerLook fromWorld(Level level, ResourceKey<Level> dimension, MapBanner banner, MapDecoration decoration) {
		//? if >=1.20.5 {
		BlockPos pos = banner.pos();
		DyeColor color = banner.color();
		//?} else {
		/*BlockPos pos = banner.getPos();
		DyeColor color = banner.getColor();
		*///?}
		if (level.dimension() != dimension || !level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof BannerBlockEntity bannerBlockEntity)) {
			return null;
		}
		//? if >=1.20.5 {
		BannerPatternLayers patterns = bannerBlockEntity.getPatterns();
		return new MapBannerLook(decoration.x(), decoration.y(), color, patterns);
		//?} else if >=1.20.2 {
		/*BannerPatternLayers patterns = BannerPatternLayers.fromRenderList(bannerBlockEntity.getPatterns());
		return new MapBannerLook(decoration.x(), decoration.y(), color, patterns);
		*///?} else {
		/*BannerPatternLayers patterns = BannerPatternLayers.fromRenderList(bannerBlockEntity.getPatterns());
		return new MapBannerLook(decoration.getX(), decoration.getY(), color, patterns);
		*///?}
	}
}
