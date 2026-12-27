package dev.svrt.domiirl.mbf.mixin.ghast;

//? if >=1.21.6 {
import dev.svrt.domiirl.mbf.accessor.GhastBannerable;
import dev.svrt.domiirl.mbf.config.MBFOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//? if neoforge && >=1.21.8 {
/*import dev.svrt.domiirl.mbf.neoforge.BannerAttachment;
*///?}
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HappyGhast.class)
public abstract class HappyGhastMixin extends Animal implements GhastBannerable {

	//? if !neoforge || <1.21.8 {
	@Unique
	private static final EntityDataAccessor<ItemStack> BANNER = SynchedEntityData.defineId(HappyGhast.class, EntityDataSerializers.ITEM_STACK);
	//?}

	protected HappyGhastMixin(EntityType<? extends Animal> entityType, Level world) {
		super(entityType, world);
	}

	@Override
	public @NotNull ItemStack mbf$getBannerItem() {
		if (!MBFOptions.HAPPY_GHAST_BANNERS.getBooleanValue()) {
			return ItemStack.EMPTY;
		}
		//? if neoforge && >=1.21.8 {
		/*return this.getData(BannerAttachment.BANNER);
		*///?} else {
		return this.entityData.get(BANNER);
		//?}
	}

	@Override
	public void mbf$setBannerItem(@NotNull ItemStack itemStack) {
		//? if neoforge && >=1.21.8 {
		/*this.setData(BannerAttachment.BANNER, itemStack);
		*///?} else {
		this.entityData.set(BANNER, itemStack);
		//?}
	}

	//? if !neoforge || <1.21.8 {
	@Inject(method = "defineSynchedData", at = @At(value = "TAIL"))
	//? if >=1.20.5 {
	private void defineSynchedData(SynchedEntityData.Builder builder, CallbackInfo ci) {
		builder.define(BANNER, ItemStack.EMPTY);
	}
	//?} else {
	/*private void defineSynchedData(CallbackInfo ci) {
		this.entityData.define(BANNER, ItemStack.EMPTY);
	}
	*///?}
	//?}

	@Inject(method = "readAdditionalSaveData", at = @At(value = "TAIL"))
	protected void readAdditionalSaveData(ValueInput input, CallbackInfo ci) {
		super.readAdditionalSaveData(input);
		input.read("Banner", ItemStack.CODEC).ifPresent(this::mbf$setBannerItem);
	}

	@Inject(method = "addAdditionalSaveData", at = @At(value = "TAIL"))
	protected void addAdditionalSaveData(ValueOutput output, CallbackInfo ci) {
		super.addAdditionalSaveData(output);
		if (!mbf$getBannerItem().isEmpty()) {
			output.storeNullable("Banner", ItemStack.CODEC, mbf$getBannerItem());
		}
	}

	@Override
	protected void dropEquipment(ServerLevel serverLevel) {
		if (!mbf$getBannerItem().isEmpty()) spawnAtLocation(serverLevel, mbf$getBannerItem());
		super.dropEquipment(serverLevel);
	}

	@Override
	public boolean requiresCustomPersistence() {
		return !mbf$getBannerItem().isEmpty() || super.requiresCustomPersistence();
	}

}
//?}
