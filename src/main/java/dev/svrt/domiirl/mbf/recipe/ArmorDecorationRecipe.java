package dev.svrt.domiirl.mbf.recipe;

import dev.svrt.domiirl.mbf.utils.BannerItems;
import dev.svrt.domiirl.mbf.registry.ModRecipeSerializers;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
//? if >=1.21.2 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
//?}
//? if <1.21.2 && >=1.19.4 {
/*import net.minecraft.world.item.Equipable;
*///?}
//? if <1.19.4 {
/*import net.minecraft.world.item.ArmorItem;
*///?}
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

//? if >=26.1 {
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
//?} else if >=1.20.5 {
/*import net.minecraft.core.HolderLookup;
*///?}
//? if <26.1 && >=1.19.3 {
/*import net.minecraft.world.item.crafting.CraftingBookCategory;
*///?}
//? if <1.21.2 && >=1.19.3 {
/*import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
*///?}
//? if <1.20.5 {
/*import net.minecraft.core.RegistryAccess;
*///?}
//? if <1.20.2 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
//? if <1.19.3 {
/*import net.minecraft.world.item.crafting.SimpleRecipeSerializer;
*///?}

public class ArmorDecorationRecipe extends CustomRecipe {

    //? if >=26.1 {
    // StreamCodec.unit only encodes the exact instance it holds, so both codecs share one
    public static final ArmorDecorationRecipe INSTANCE = new ArmorDecorationRecipe();
    public static final MapCodec<ArmorDecorationRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, ArmorDecorationRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<ArmorDecorationRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public ArmorDecorationRecipe() {
        super();
    }
    //?} else if >=1.21.2 {
    /*public static final RecipeSerializer<ArmorDecorationRecipe> SERIALIZER = new CustomRecipe.Serializer<>(ArmorDecorationRecipe::new);

    public ArmorDecorationRecipe(CraftingBookCategory category) {
        super(category);
    }
    *///?} else if >=1.20.2 {
    /*public static final RecipeSerializer<ArmorDecorationRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(ArmorDecorationRecipe::new);

    public ArmorDecorationRecipe(CraftingBookCategory category) {
        super(category);
    }
    *///?} else if >=1.19.3 {
    /*public static final RecipeSerializer<ArmorDecorationRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(ArmorDecorationRecipe::new);

    // Recipes carried their own id until 1.20.2
    public ArmorDecorationRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }
    *///?} else {
    /*public static final RecipeSerializer<ArmorDecorationRecipe> SERIALIZER = new SimpleRecipeSerializer<>(ArmorDecorationRecipe::new);

    // No crafting book categories before 1.19.3
    public ArmorDecorationRecipe(ResourceLocation id) {
        super(id);
    }
    *///?}

    @Override
    public @NotNull RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipeSerializers.ARMOR_DECORATION;
    }

    //? if <1.21.2 {
    /*@Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }
    *///?}

    // Armor and a banner decorate it, decorated armor and shears take the banner off again
    @Override
    public boolean matches(CraftingInput craftingInput, Level level) {
        int armor = -1;
        int other = -1;

        for (int i = 0; i < craftingInput.size(); i++) {
            ItemStack stack = craftingInput.getItem(i);
            if (stack.isEmpty()) continue;
            if (armor == -1 && isValidArmor(stack)) {
                armor = i;
            } else if (other == -1 && (stack.getItem() instanceof BannerItem || stack.getItem() instanceof ShearsItem)) {
                other = i;
            } else {
                return false;
            }
        }

        return armor != -1 && other != -1
            && (craftingInput.getItem(other).getItem() instanceof BannerItem || BannerItems.isDecorated(craftingInput.getItem(armor)));
    }

    @Override
    //? if >=26.1 {
    public ItemStack assemble(CraftingInput craftingInput) {
    //?} else if >=1.20.5 {
    /*public ItemStack assemble(CraftingInput craftingInput, HolderLookup.Provider registryAccess) {
    *///?} else if >=1.19.4 {
    /*public ItemStack assemble(CraftingInput craftingInput, RegistryAccess registryAccess) {
    *///?} else {
    /*public ItemStack assemble(CraftingInput craftingInput) {
    *///?}
        ItemStack armor = ItemStack.EMPTY;
        ItemStack banner = ItemStack.EMPTY;

        for (int i = 0; i < craftingInput.size(); i++) {
            ItemStack stack = craftingInput.getItem(i);
            if (isValidArmor(stack)) {
                armor = stack;
            } else if (stack.getItem() instanceof BannerItem) {
                banner = stack;
            }
        }

        if (armor.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // Pumpkins and heads stack, and one craft uses up one of them
        ItemStack result = armor.copy();
        result.setCount(1);

        if (banner.isEmpty()) {
            BannerItems.undecorate(result);
        } else {
            BannerItems.decorate(result, banner);
        }

        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput craftingInput) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(craftingInput.size(), ItemStack.EMPTY);
        int armor = -1;
        int shears = -1;

        for (int i = 0; i < craftingInput.size(); i++) {
            ItemStack stack = craftingInput.getItem(i);
            if (stack.getItem() instanceof ShearsItem) {
                shears = i;
            } else if (isValidArmor(stack)) {
                armor = i;
            }
        }

        if (armor != -1 && shears != -1) {
            remaining.set(armor, BannerItems.asBanner(craftingInput.getItem(armor)));
            remaining.set(shears, worn(craftingInput.getItem(shears)));
        }

        return remaining;
    }

    private static ItemStack worn(ItemStack shears) {
        ItemStack worn = shears.copy();
        if (worn.isDamageableItem()) {
            worn.setDamageValue(worn.getDamageValue() + 1);
            if (worn.getDamageValue() >= worn.getMaxDamage()) {
                return ItemStack.EMPTY;
            }
        }
        return worn;
    }

    public boolean isValidArmor(ItemStack itemStack) {
        //? if >=1.21.2 {
        Equippable equippable = itemStack.get(DataComponents.EQUIPPABLE);
        return equippable != null && (equippable.slot() == EquipmentSlot.CHEST || equippable.slot() == EquipmentSlot.HEAD);
        //?} else if >=1.19.4 {
        /*Equipable equipable = Equipable.get(itemStack);
        return equipable != null && (equipable.getEquipmentSlot() == EquipmentSlot.CHEST || equipable.getEquipmentSlot() == EquipmentSlot.HEAD);
        *///?} else {
        /*return itemStack.getItem() instanceof ArmorItem armorItem && (armorItem.getSlot() == EquipmentSlot.CHEST || armorItem.getSlot() == EquipmentSlot.HEAD);
        *///?}
    }
}
