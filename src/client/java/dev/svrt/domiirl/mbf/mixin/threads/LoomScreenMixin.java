package dev.svrt.domiirl.mbf.mixin.threads;

//? if >=1.20.5 && !forge {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.injection.At;
//?} else {
/*import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
*///?}
import dev.svrt.domiirl.mbf.utils.BannerItems;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.LoomMenu;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LoomScreen.class)
public abstract class LoomScreenMixin extends AbstractContainerScreen<LoomMenu> {

  public LoomScreenMixin(LoomMenu abstractContainerMenu, Inventory inventory, Component component) {
    super(abstractContainerMenu, inventory, component);
  }

  // Chains with other mods that change this limit, see LoomMenuMixin
  //? if >=1.20.5 && !forge {
  @ModifyExpressionValue(method = "containerChanged", at = @At(value = "CONSTANT", args = "intValue=6", ordinal = 0))
  //?} else {
  /*@ModifyConstant(method = "containerChanged", constant = @Constant(intValue = 6, ordinal = 0))
  *///?}
  private int getLimit(int limit) {
    return Math.max(limit, BannerItems.maxLayers(this.menu.getBannerSlot().getItem(), limit));
  }
}
