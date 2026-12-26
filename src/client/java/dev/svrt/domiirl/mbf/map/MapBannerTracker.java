package dev.svrt.domiirl.mbf.map;

import com.mojang.serialization.DynamicOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.Objects;

// The renderers only get a map's id and data, so the looks on the copies the player can see are copied onto the data
public final class MapBannerTracker {

	private MapBannerTracker() {
	}

	public static void tick(Minecraft minecraft) {
		ClientLevel level = minecraft.level;
		if (level == null || minecraft.player == null || level.getGameTime() % 10 != 0) {
			return;
		}
		DynamicOps<Tag> ops = MapBannerLook.ops(level);
		Inventory inventory = minecraft.player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			track(inventory.getItem(slot), level, ops);
		}
		for (Entity entity : level.entitiesForRendering()) {
			if (entity instanceof ItemFrame frame) {
				track(frame.getItem(), level, ops);
			}
		}
	}

	private static void track(ItemStack itemStack, ClientLevel level, DynamicOps<Tag> ops) {
		if (!(itemStack.getItem() instanceof MapItem) || !(MapItem.getSavedData(itemStack, level) instanceof MapBannerHolder holder)) {
			return;
		}
		Tag tag = MapBannerLook.read(itemStack);
		if (!Objects.equals(tag, holder.mbf$looksTag())) {
			holder.mbf$setLooks(tag, MapBannerLook.decode(tag, ops));
		}
	}
}
