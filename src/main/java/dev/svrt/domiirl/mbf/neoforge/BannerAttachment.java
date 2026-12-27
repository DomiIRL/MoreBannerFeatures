//? if neoforge && >=1.21.8 {
/*package dev.svrt.domiirl.mbf.neoforge;

import dev.svrt.domiirl.mbf.MoreBannerFeatures;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

// NeoForge refuses synced entity data added to vanilla entities in dev and warns about it in production, so on
// NeoForge the banner of boats, minecarts, striders and happy ghasts is a synced attachment. The mixins still save it under "Banner".
public final class BannerAttachment {

	public static final AttachmentType<ItemStack> BANNER = AttachmentType.builder(() -> ItemStack.EMPTY)
			.sync(ItemStack.OPTIONAL_STREAM_CODEC)
			.build();

	private BannerAttachment() {
	}

	static void register(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MoreBannerFeatures.id("banner"), () -> BANNER);
	}
}
*///?}
