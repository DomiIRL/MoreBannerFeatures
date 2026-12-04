package dev.svrt.domiirl.mbf.mixin.map;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemFrame.class)
public interface ItemFrameAccessor {

	@Accessor("DATA_ITEM")
	static EntityDataAccessor<ItemStack> mbf$dataItem() {
		throw new AssertionError();
	}
}
