package dev.svrt.domiirl.mbf.map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.svrt.domiirl.mbf.BannerSprites;
import dev.svrt.domiirl.mbf.BannerTextures;
import dev.svrt.domiirl.mbf.Poses;
import dev.svrt.domiirl.mbf.config.MBFOptions;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
//? if >=1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderTypes;
//?}
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

//? if <1.21 {
/*import net.minecraft.util.ARGB;
*///?}

// Draws a marked banner over its vanilla map icon: vanilla's shape with a flag big enough to show its patterns.
// Vanilla's icon fills an 8 by 8 cell; this one is 11 high, centred on that cell, and covers every pixel of it
public final class MapBannerIcons {

	private static final int OUTLINE = 0xFF000000;
	// The flag's front face in the 64x64 banner texture
	private static final int FACE_X = 1;
	private static final int FACE_Y = 1;
	private static final int FACE_WIDTH = 20;
	private static final int FACE_HEIGHT = 40;

	// The flag is drawn with about four screen pixels per five texels on a held map, so it is sampled smoothly;
	// picking single texels would drop a different column of a thin stripe at every position
	private static final BannerTextures FLAGS = new BannerTextures("map", FACE_WIDTH, FACE_HEIGHT, true, (flag, image) -> {
		for (int y = 0; y < FACE_HEIGHT; y++) {
			for (int x = 0; x < FACE_WIDTH; x++) {
				BannerTextures.setPixel(image, x, y, BannerTextures.getPixel(flag, FACE_X + x, FACE_Y + y));
			}
		}
	});

	private MapBannerIcons() {
	}

	public static boolean enabled() {
		return MBFOptions.MAP_BANNERS.getBooleanValue();
	}

	// x, y, rot and index as MapRenderer places the decoration; index orders it among the decorations drawn
	public static void draw(PoseStack poseStack, SubmitNodeCollector buffers, MapBannerLook look, float x, float y, int rot, int index, int light) {
		Identifier flag = FLAGS.get(look.baseColor(), look.patterns());
		if (flag == null) {
			return;
		}
		poseStack.pushPose();
		// MapRenderer's own decoration transform
		poseStack.translate(x / 2.0F + 64.0F, y / 2.0F + 64.0F, -0.02F);
		Poses.rotateDegrees(poseStack, Axis.ZP, rot * 360 / 16.0F);
		poseStack.scale(4.0F, 4.0F, 3.0F);
		poseStack.translate(-0.125F, 0.125F, 0.0F);
		// Vanilla puts decoration n at n * -0.001: halfway to the next one keeps this in front of its own icon only
		float z = index * -0.001F - 0.0005F;

		RenderType outlineType = renderType(BannerSprites.patternBase().atlasLocation());
		RenderType flagType = renderType(flag);
		//? if >=1.21.9 {
		buffers.submitCustomGeometry(poseStack, outlineType, (pose, consumer) -> outline(pose, consumer, z, light));
		buffers.submitCustomGeometry(poseStack, flagType, (pose, consumer) -> quad(pose, consumer, 2, -0.5F, 6, 7.5F, 0, 0, 1, 1, -1, z, light));
		//?} else {
		/*outline(poseStack.last(), buffers.getBuffer(outlineType), z, light);
		quad(poseStack.last(), buffers.getBuffer(flagType), 2, -0.5F, 6, 7.5F, 0, 0, 1, 1, -1, z, light);
		*///?}
		poseStack.popPose();
	}

	private static RenderType renderType(Identifier texture) {
		//? if >=1.21.11 {
		return RenderTypes.text(texture);
		//?} else {
		/*return RenderType.text(texture);
		*///?}
	}

	// In pixels of vanilla's 8 by 8 cell, x to the right and y down: the crossbar, an outline column on each side
	// of the 1:2 flag, and the pole below it
	private static void outline(PoseStack.Pose pose, VertexConsumer consumer, float z, int light) {
		TextureAtlasSprite base = BannerSprites.sprite(BannerSprites.patternBase());
		float u0 = base.getU0() + (base.getU1() - base.getU0()) * FACE_X / 64.0F;
		float u1 = base.getU0() + (base.getU1() - base.getU0()) * (FACE_X + FACE_WIDTH) / 64.0F;
		float v0 = base.getV0() + (base.getV1() - base.getV0()) * FACE_Y / 64.0F;
		float v1 = base.getV0() + (base.getV1() - base.getV0()) * (FACE_Y + FACE_HEIGHT) / 64.0F;
		quad(pose, consumer, 0, -1.5F, 8, -0.5F, u0, v0, u1, v1, OUTLINE, z, light);
		quad(pose, consumer, 1, -0.5F, 2, 7.5F, u0, v0, u1, v1, OUTLINE, z, light);
		quad(pose, consumer, 6, -0.5F, 7, 7.5F, u0, v0, u1, v1, OUTLINE, z, light);
		quad(pose, consumer, 3, 7.5F, 5, 9.5F, u0, v0, u1, v1, OUTLINE, z, light);
	}

	private static void quad(PoseStack.Pose pose, VertexConsumer consumer, float x0, float y0, float x1, float y1,
							 float u0, float v0, float u1, float v1, int color, float z, int light) {
		// Banner markers are turned 180 degrees, which puts icon pixel (x, y) at (1 - x / 4, 1 - y / 4)
		vertex(pose, consumer, 1 - x1 / 4, 1 - y0 / 4, z, u1, v0, color, light);
		vertex(pose, consumer, 1 - x0 / 4, 1 - y0 / 4, z, u0, v0, color, light);
		vertex(pose, consumer, 1 - x0 / 4, 1 - y1 / 4, z, u0, v1, color, light);
		vertex(pose, consumer, 1 - x1 / 4, 1 - y1 / 4, z, u1, v1, color, light);
	}

	private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, int color, int light) {
		//? if >=1.21 {
		consumer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setLight(light);
		//?} else {
		/*consumer.vertex(pose.pose(), x, y, z).color(ARGB.red(color), ARGB.green(color), ARGB.blue(color), ARGB.alpha(color)).uv(u, v).uv2(light).endVertex();
		*///?}
	}
}
