package dev.svrt.domiirl.mbf;

import com.mojang.blaze3d.platform.NativeImage;
import dev.svrt.domiirl.mbf.errors.ErrorSystemManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

//? if >26.3 {
/*import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
*///?} else {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}
//? if >=1.21.11 {
import com.mojang.blaze3d.systems.RenderSystem;
//?}
//? if >=26.3 {
import com.mojang.renderpearl.api.textures.FilterMode;
//?} else if >=1.21.11 {
/*import com.mojang.blaze3d.textures.FilterMode;
*///?}

// Textures painted from the layers of a banner, one per look, for things drawn from a texture of their own
public final class BannerTextures {

	// Lays the painted flag onto the texture's image. The flag is the banner texture's flag box area, 42 by 41
	public interface Layout {
		void apply(NativeImage flag, NativeImage image) throws IOException;
	}

	private static final int FLAG_WIDTH = 42;
	private static final int FLAG_HEIGHT = 41;
	// Bounds the cache when many designs come by; a dropped texture is painted again the next time it is needed
	private static final int MAX_TEXTURES = 64;

	private record Look(DyeColor baseColor, BannerPatternLayers patterns) {
	}

	private final String name;
	private final int width;
	private final int height;
	private final boolean smooth;
	private final Layout layout;
	private final Map<Look, Identifier> textures = new HashMap<>();
	//? if >26.3 {
	/*// The texture manager only borrows these, releasing one there does not free it
	private final Map<Identifier, TextureResources> resources = new HashMap<>();
	*///?}
	private int nextId;

	// smooth samples the texture linearly, for textures drawn smaller than their pixels
	public BannerTextures(String name, int width, int height, boolean smooth, Layout layout) {
		this.name = name;
		this.width = width;
		this.height = height;
		this.smooth = smooth;
		this.layout = layout;
	}

	public @Nullable Identifier get(DyeColor baseColor, BannerPatternLayers patterns) {
		Look look = new Look(baseColor, patterns);
		// A failed texture is remembered as null too, so a broken resource pack does not retry every frame
		if (this.textures.containsKey(look)) {
			return this.textures.get(look);
		}
		if (this.textures.size() >= MAX_TEXTURES) {
			this.release();
		}
		Identifier texture = this.create(look);
		this.textures.put(look, texture);
		return texture;
	}

	private void release() {
		for (Identifier texture : this.textures.values()) {
			if (texture != null) {
				Minecraft.getInstance().getTextureManager().release(texture);
				//? if >26.3 {
				/*this.resources.remove(texture).close();
				*///?}
			}
		}
		this.textures.clear();
	}

	private @Nullable Identifier create(Look look) {
		NativeImage image = null;
		try (NativeImage flag = new NativeImage(FLAG_WIDTH, FLAG_HEIGHT, true)) {
			paint(flag, BannerSprites.cloth(), -1);
			paint(flag, BannerSprites.patternBase(), BannerSprites.tint(look.baseColor()));
			for (BannerPatternLayers.Layer layer : look.patterns().layers()) {
				paint(flag, BannerSprites.pattern(layer.pattern()), BannerSprites.tint(layer.color()));
			}

			image = new NativeImage(this.width, this.height, true);
			this.layout.apply(flag, image);
			Identifier id = MoreBannerFeatures.id(this.name + "/" + this.nextId++);
			this.upload(id, image);
			return id;
		} catch (IOException | RuntimeException exception) {
			if (image != null) {
				image.close();
			}
			ErrorSystemManager.reportException();
			exception.printStackTrace();
			return null;
		}
	}

	//? if >26.3 {
	/*private void upload(Identifier id, NativeImage image) {
		TextureResources texture = TextureResources.from2dImage(id::toString, image, this.smooth
			? RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)
			: RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
		image.close();
		this.resources.put(id, texture);
		Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(texture));
	}
	*///?} else {
	private void upload(Identifier id, NativeImage image) {
		Minecraft.getInstance().getTextureManager().register(id, this.texture(id, image));
	}

	private DynamicTexture texture(Identifier id, NativeImage image) {
		//? if >=1.21.11 {
		boolean smooth = this.smooth;
		return new DynamicTexture(id::toString, image) {
			{
				if (smooth) {
					this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
				}
			}
		};
		//?} else {
		/*//? if >=1.21.5 {
		DynamicTexture texture = new DynamicTexture(id::toString, image);
		//?} else {
		/^DynamicTexture texture = new DynamicTexture(image);
		^///?}
		if (this.smooth) {
			texture.setFilter(true, false);
		}
		return texture;
		*///?}
	}
	//?}

	// Blends one layer of the banner texture over the flag, tinted like BannerRenderer tints it
	private static void paint(NativeImage flag, SpriteId spriteId, int tint) throws IOException {
		Identifier texture = spriteId.texture();
		try (InputStream stream = open(texture.getNamespace(), "textures/" + texture.getPath() + ".png");
			 NativeImage layer = NativeImage.read(stream)) {
			// Resource packs may ship banner textures at a higher resolution than 64x64
			int scale = Math.max(1, layer.getWidth() / 64);
			for (int y = 0; y < FLAG_HEIGHT; y++) {
				for (int x = 0; x < FLAG_WIDTH; x++) {
					int source = ARGB.multiply(getPixel(layer, x * scale, y * scale), tint);
					setPixel(flag, x, y, over(source, getPixel(flag, x, y)));
				}
			}
		}
	}

	private static int over(int top, int bottom) {
		float alpha = ARGB.alpha(top) / 255.0F;
		if (alpha >= 1.0F) {
			return top;
		}
		float bottomAlpha = ARGB.alpha(bottom) / 255.0F * (1.0F - alpha);
		float outAlpha = alpha + bottomAlpha;
		if (outAlpha <= 0.0F) {
			return 0;
		}
		return ARGB.color(
			Math.round(outAlpha * 255.0F),
			Math.round((ARGB.red(top) * alpha + ARGB.red(bottom) * bottomAlpha) / outAlpha),
			Math.round((ARGB.green(top) * alpha + ARGB.green(bottom) * bottomAlpha) / outAlpha),
			Math.round((ARGB.blue(top) * alpha + ARGB.blue(bottom) * bottomAlpha) / outAlpha)
		);
	}

	public static InputStream open(String namespace, String path) throws IOException {
		//? if >=1.21 {
		Identifier file = Identifier.fromNamespaceAndPath(namespace, path);
		//?} else {
		/*Identifier file = new Identifier(namespace, path);
		*///?}
		//? if >=1.19 {
		return Minecraft.getInstance().getResourceManager().open(file);
		//?} else {
		/*return Minecraft.getInstance().getResourceManager().getResource(file).getInputStream();
		*///?}
	}

	// ARGB, which NativeImage only speaks from 1.21.4; before that its pixels are ABGR
	public static int getPixel(NativeImage image, int x, int y) {
		//? if >=1.21.4 {
		return image.getPixel(x, y);
		//?} else {
		/*int abgr = image.getPixelRGBA(x, y);
		return (abgr & 0xFF00FF00) | (abgr & 0xFF) << 16 | (abgr >> 16 & 0xFF);
		*///?}
	}

	public static void setPixel(NativeImage image, int x, int y, int argb) {
		//? if >=1.21.4 {
		image.setPixel(x, y, argb);
		//?} else {
		/*image.setPixelRGBA(x, y, (argb & 0xFF00FF00) | (argb & 0xFF) << 16 | (argb >> 16 & 0xFF));
		*///?}
	}
}
