package dev.svrt.domiirl.mbf.mixin.map;

import dev.svrt.domiirl.mbf.map.MapBannerHolder;
import dev.svrt.domiirl.mbf.map.MapBannerLook;
import dev.svrt.domiirl.mbf.map.MapBannerSync;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapBanner;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin implements MapBannerHolder {

	@Shadow
	@Final
	public ResourceKey<Level> dimension;

	@Shadow
	@Final
	private Map<String, MapBanner> bannerMarkers;

	@Shadow
	@Final
	Map<String, MapDecoration> decorations;

	@Unique
	private Map<String, MapBannerLook> mbf$knownLooks;

	@Unique
	private List<MapBannerLook> mbf$looks;

	@Unique
	private @Nullable Tag mbf$looksTag;

	//? if >=26.1 {
	@Inject(method = "tickCarriedBy", at = @At("TAIL"))
	private void mbf$syncBannerLooks(Player player, ItemStack itemStack, @Nullable ItemFrame frame, CallbackInfo ci) {
		MapBannerSync.sync(this, this.bannerMarkers, this.decorations, this.dimension, player, itemStack, frame);
	}
	//?} else {
	/*@Inject(method = "tickCarriedBy", at = @At("TAIL"))
	private void mbf$syncBannerLooks(Player player, ItemStack itemStack, CallbackInfo ci) {
		MapBannerSync.sync(this, this.bannerMarkers, this.decorations, this.dimension, player, itemStack, itemStack.getFrame());
	}
	*///?}

	@Override
	public Map<String, MapBannerLook> mbf$knownLooks() {
		if (this.mbf$knownLooks == null) {
			this.mbf$knownLooks = new HashMap<>();
		}
		return this.mbf$knownLooks;
	}

	@Override
	public List<MapBannerLook> mbf$looks() {
		return this.mbf$looks != null ? this.mbf$looks : List.of();
	}

	@Override
	public @Nullable Tag mbf$looksTag() {
		return this.mbf$looksTag;
	}

	@Override
	public void mbf$setLooks(@Nullable Tag tag, List<MapBannerLook> looks) {
		this.mbf$looksTag = tag;
		this.mbf$looks = looks;
	}
}
