package dev.svrt.domiirl.mbf.mixin.common;

import dev.svrt.domiirl.mbf.elytra.BannerElytraTextures;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.resources.Identifier;

//? if >=1.21.2 {
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

//? if >=1.21.2 {
@Mixin(WingsLayer.class)
public abstract class WingsLayerMixin<S extends HumanoidRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
//?} else {
/*@Mixin(ElytraLayer.class)
public abstract class WingsLayerMixin<S extends LivingEntity, M extends EntityModel<S>> extends RenderLayer<S, M> {
*///?}

  //? if <1.21.2 {
  /*// The wearer of the elytra being rendered, for the texture choice further down in render
  @Unique
  private LivingEntity mbf$wearer;
  *///?}

  public WingsLayerMixin(RenderLayerParent<S, M> renderLayerParent) {
    super(renderLayerParent);
  }

  //? if >=1.21.2 {
  @Inject(method = "getPlayerElytraTexture", at = @At("HEAD"), cancellable = true)
  private static void mbf$bannerElytraTexture(HumanoidRenderState state, CallbackInfoReturnable<Identifier> cir) {
    Identifier texture = BannerElytraTextures.forWearer(state);
    if (texture != null) {
      cir.setReturnValue(texture);
    }
  }
  //?} else {
  /*@ModifyArg(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderType;armorCutoutNoCull(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
  private Identifier mbf$bannerElytraTexture(Identifier texture) {
    Identifier bannerTexture = BannerElytraTextures.forWearer(this.mbf$wearer);
    return bannerTexture != null ? bannerTexture : texture;
  }

  @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"))
  private void mbf$rememberWearer(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, S wearer, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
    this.mbf$wearer = wearer;
  }
  *///?}

}
