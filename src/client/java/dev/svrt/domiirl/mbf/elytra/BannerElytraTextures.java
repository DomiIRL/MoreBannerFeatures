package dev.svrt.domiirl.mbf.elytra;

import com.mojang.blaze3d.platform.NativeImage;
import dev.svrt.domiirl.mbf.BannerTextures;
import dev.svrt.domiirl.mbf.RendererUtils;
import dev.svrt.domiirl.mbf.accessor.Bannerable;
import dev.svrt.domiirl.mbf.config.MBFOptions;
import dev.svrt.domiirl.mbf.utils.BannerItems;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;

// Elytra textures painted with a banner, the way a cape texture carries its own elytra. Vanilla draws the elytra
// from a player's texture in place of the default one, so only that texture changes
public final class BannerElytraTextures {

	// The elytra texture is laid out like vanilla's 64x32 one at twice the size, so a wing face of 10x20 texels in
	// vanilla's layout gets the banner's 20x40 face pixel for pixel
	private static final int WIDTH = 128;
	private static final int HEIGHT = 64;
	private static final int SCALE = 2;

	// Faces of the banner's flag box (texOffs 0,0, 20x40x1) and the elytra wing faces they are copied to (texOffs
	// 22,0, 10x20x2): x, y, width and height, in pixels of the 64x64 banner and the 64x32 elytra texture.
	// Vanilla's elytra texture leaves the wing face at 24,2 transparent and draws both sides of the one at 36,2,
	// so the banner's front goes there, the way OptiFine lays out its banner capes
	private static final int[][] BANNER_FACES = {
		{1, 0, 20, 1}, {21, 0, 20, 1}, {21, 1, 1, 40}, {22, 1, 20, 40}, {0, 1, 1, 40}, {1, 1, 20, 40},
	};
	private static final int[][] ELYTRA_FACES = {
		{24, 0, 10, 2}, {34, 0, 10, 2}, {22, 2, 2, 20}, {24, 2, 10, 20}, {34, 2, 2, 20}, {36, 2, 10, 20},
	};

	private static final BannerTextures TEXTURES = new BannerTextures("elytra", WIDTH, HEIGHT, false, (flag, elytra) -> {
		for (int face = 0; face < BANNER_FACES.length; face++) {
			copyFace(flag, BANNER_FACES[face], elytra, ELYTRA_FACES[face]);
		}
		cutOut(elytra);
	});

	private BannerElytraTextures() {
	}

	// The texture for an elytra worn by a player render state, or before 1.21.2 a player, with a banner as cape
	public static @Nullable Identifier forWearer(Object wearer) {
		if (!MBFOptions.ELYTRA_BANNERS.getBooleanValue() || !(wearer instanceof Bannerable bannerable) || !bannerable.mbf$isEnabled()) {
			return null;
		}
		ItemStack banner = bannerable.mbf$getBannerItem();
		if (!RendererUtils.isLegitPlayerBannerEquipment(banner)) {
			return null;
		}
		return TEXTURES.get(BannerItems.baseColor(banner), BannerItems.patterns(banner));
	}

	private static void copyFace(NativeImage flag, int[] from, NativeImage elytra, int[] to) {
		int width = to[2] * SCALE;
		int height = to[3] * SCALE;
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int pixel = BannerTextures.getPixel(flag, from[0] + x * from[2] / width, from[1] + y * from[3] / height);
				BannerTextures.setPixel(elytra, to[0] * SCALE + x, to[1] * SCALE + y, pixel);
			}
		}
	}

	// The wing box is a flat slab; the transparent pixels of the elytra texture cut the wing shape out of it
	private static void cutOut(NativeImage elytra) throws IOException {
		//? if >=1.21.2 {
		String path = "textures/entity/equipment/wings/elytra.png";
		//?} else {
		/*String path = "textures/entity/elytra.png";
		*///?}
		try (InputStream stream = BannerTextures.open("minecraft", path); NativeImage shape = NativeImage.read(stream)) {
			for (int y = 0; y < HEIGHT; y++) {
				for (int x = 0; x < WIDTH; x++) {
					int alpha = ARGB.alpha(BannerTextures.getPixel(shape, x * shape.getWidth() / WIDTH, y * shape.getHeight() / HEIGHT));
					int pixel = BannerTextures.getPixel(elytra, x, y);
					BannerTextures.setPixel(elytra, x, y, ARGB.color(ARGB.alpha(pixel) * alpha / 255, ARGB.red(pixel), ARGB.green(pixel), ARGB.blue(pixel)));
				}
			}
		}
	}
}
