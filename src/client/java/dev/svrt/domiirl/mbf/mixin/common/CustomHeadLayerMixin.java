package dev.svrt.domiirl.mbf.mixin.common;

import com.mojang.blaze3d.vertex.PoseStack;
//? if <1.21.4 {
/*import dev.svrt.domiirl.mbf.utils.BannerItems;
import dev.svrt.domiirl.mbf.utils.MBFUtils;
*///?}
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
//? if >=1.21.4 {
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.level.block.SkullBlock;
//?} else {
/*import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
//? if <1.21.4 {
/*import org.spongepowered.asm.mixin.Unique;
*///?}
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if <1.21.4 {
/*import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The layer draws either a skull or one item, so a banner on top of what is worn takes a second pass
@Mixin(CustomHeadLayer.class)
public abstract class CustomHeadLayerMixin {

	//? if >=1.21.4 {
	@Shadow
	public abstract void submit(PoseStack poseStack, SubmitNodeCollector buffer, int light, LivingEntityRenderState state, float yRot, float xRot);

	@Inject(
		method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V",
		at = @At("TAIL")
	)
	private void mbf$bannerOnSkull(PoseStack poseStack, SubmitNodeCollector buffer, int light, LivingEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
		SkullBlock.Type skull = state.wornHeadType;
		if (skull != null && !state.headItem.isEmpty()) {
			state.wornHeadType = null;
			//? if >=1.21.9 {
			this.submit(poseStack, buffer, light, state, yRot, xRot);
			//?} else {
			/*this.render(poseStack, buffer, light, state, yRot, xRot);
			*///?}
			state.wornHeadType = skull;
		}
	}
	//?} else {
	/*@Unique
	private boolean mbf$bannerPass;

	@Shadow
	public abstract void render(PoseStack poseStack, SubmitNodeCollector buffer, int light, LivingEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float age, float yRot, float xRot);

	@Inject(
		method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
		at = @At("RETURN")
	)
	private void mbf$bannerOnHead(PoseStack poseStack, SubmitNodeCollector buffer, int light, LivingEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float age, float yRot, float xRot, CallbackInfo ci) {
		if (!this.mbf$bannerPass && !mbf$bannerToShow(entity).isEmpty()) {
			this.mbf$bannerPass = true;
			this.render(poseStack, buffer, light, entity, limbSwing, limbSwingAmount, partialTick, age, yRot, xRot);
			this.mbf$bannerPass = false;
		}
	}

	@ModifyVariable(
		method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
		at = @At("STORE"),
		ordinal = 0
	)
	private ItemStack mbf$drawBanner(ItemStack headItem, PoseStack poseStack, SubmitNodeCollector buffer, int light, LivingEntity entity) {
		return this.mbf$bannerPass ? mbf$bannerToShow(entity) : headItem;
	}

	@Unique
	private static ItemStack mbf$bannerToShow(LivingEntity entity) {
		if (entity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof BannerItem) {
			return ItemStack.EMPTY; // Banner Items are already handled by Vanilla
		}

		ItemStack itemStack = MBFUtils.getHeadItem(entity);
		return itemStack.getItem() instanceof BannerItem || BannerItems.isDecorated(itemStack) ? BannerItems.asBanner(itemStack) : ItemStack.EMPTY;
	}
	*///?}
}
