package dev.svrt.domiirl.mbf.mixin.threads;

//? if >=1.20.5 && !forge {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.injection.At;
//?} else {
/*import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
*///?}
import dev.svrt.domiirl.mbf.utils.BannerItems;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LoomMenu.class)
public class LoomMenuMixin {

  @Shadow @Final
  Slot bannerSlot;

  // Two @ModifyConstant on one constant do not chain: Refield's makes this one fail its injection check and crash
  // the game. @ModifyExpressionValue chains; Forge ships no MixinExtras, and Refield has no Forge build.
  //? if >=1.20.5 && !forge {
  @ModifyExpressionValue(method = "slotsChanged", at = @At(value = "CONSTANT", args = "intValue=6", ordinal = 0))
  //?} else {
  /*@ModifyConstant(method = "slotsChanged", constant = @Constant(intValue = 6, ordinal = 0))
  *///?}
  private int getLimit(int limit) {
    return Math.max(limit, BannerItems.maxLayers(this.bannerSlot.getItem(), limit));
  }
}
