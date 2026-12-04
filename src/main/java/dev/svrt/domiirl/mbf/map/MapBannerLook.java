package dev.svrt.domiirl.mbf.map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.saveddata.maps.MapBanner;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;
//?} else {
/*import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
*///?}

// A banner marked on a map, keyed by where its marker sits on the map. The server writes these into the
// map item's custom data, which vanilla already syncs, so clients without MBF only carry an unused tag
public record MapBannerLook(byte x, byte y, DyeColor baseColor, BannerPatternLayers patterns) {

	private static final String KEY = "mbf:map_banners";

	//? if >=1.20.5 {
	private static final Codec<BannerPatternLayers> PATTERNS_CODEC = BannerPatternLayers.CODEC;
	//?} else {
	/*private static final Codec<BannerPatternLayers> PATTERNS_CODEC = Codec.PASSTHROUGH.xmap(
		dynamic -> dynamic.convert(NbtOps.INSTANCE).getValue() instanceof ListTag list ? BannerPatternLayers.fromTag(list) : BannerPatternLayers.EMPTY,
		patterns -> new Dynamic<>(NbtOps.INSTANCE, patterns.toTag())
	);
	*///?}

	private static final Codec<MapBannerLook> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.BYTE.fieldOf("x").forGetter(MapBannerLook::x),
		Codec.BYTE.fieldOf("y").forGetter(MapBannerLook::y),
		Codec.INT.xmap(DyeColor::byId, DyeColor::getId).fieldOf("color").forGetter(MapBannerLook::baseColor),
		PATTERNS_CODEC.fieldOf("patterns").forGetter(MapBannerLook::patterns)
	).apply(instance, MapBannerLook::new));

	private static final Codec<List<MapBannerLook>> LIST_CODEC = CODEC.listOf();

	public static DynamicOps<Tag> ops(Level level) {
		//? if >=1.20.5 {
		return level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
		//?} else {
		/*return NbtOps.INSTANCE;
		*///?}
	}

	public static @Nullable Tag read(ItemStack itemStack) {
		//? if >=1.20.5 {
		CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
		return customData != null ? customData.copyTag().get(KEY) : null;
		//?} else {
		/*CompoundTag tag = itemStack.getTag();
		return tag != null ? tag.get(KEY) : null;
		*///?}
	}

	public static List<MapBannerLook> decode(@Nullable Tag tag, DynamicOps<Tag> ops) {
		return tag == null ? List.of() : LIST_CODEC.parse(ops, tag).result().orElse(List.of());
	}

	// Returns whether the item changed
	public static boolean write(ItemStack itemStack, List<MapBannerLook> looks, DynamicOps<Tag> ops) {
		Tag current = read(itemStack);
		Tag wanted = looks.isEmpty() ? null : LIST_CODEC.encodeStart(ops, looks).result().orElse(null);
		if (wanted == null ? current == null : wanted.equals(current)) {
			return false;
		}
		//? if >=1.20.5 {
		CustomData.update(DataComponents.CUSTOM_DATA, itemStack, tag -> {
			if (wanted == null) {
				tag.remove(KEY);
			} else {
				tag.put(KEY, wanted);
			}
		});
		//?} else {
		/*if (wanted == null) {
			itemStack.removeTagKey(KEY);
		} else {
			itemStack.getOrCreateTag().put(KEY, wanted);
		}
		*///?}
		return true;
	}

	public static @Nullable MapBannerLook find(List<MapBannerLook> looks, MapDecoration decoration) {
		for (MapBannerLook look : looks) {
			if (look.marks(decoration)) {
				return look;
			}
		}
		return null;
	}

	public boolean marks(MapDecoration decoration) {
		//? if >=1.20.5 {
		return decoration.x() == this.x && decoration.y() == this.y
			&& decoration.type().value() == new MapBanner(BlockPos.ZERO, this.baseColor, Optional.empty()).getDecoration().value();
		//?} else if >=1.20.2 {
		/*return decoration.x() == this.x && decoration.y() == this.y
			&& decoration.type() == new MapBanner(BlockPos.ZERO, this.baseColor, null).getDecoration();
		*///?} else {
		/*return decoration.getX() == this.x && decoration.getY() == this.y
			&& decoration.getType() == new MapBanner(BlockPos.ZERO, this.baseColor, null).getDecoration();
		*///?}
	}
}
