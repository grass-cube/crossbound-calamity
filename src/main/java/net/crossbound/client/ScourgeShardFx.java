package net.crossbound.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.crossbound.CrossboundMod;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 沙漠之灾碎裂时用的自建碎片特效。
 *
 * <p>参考汇流「毁灭者」的 {@code DestroyerDebrisParticle} 物理参数：重力 0.035/刻、
 * 初始环状抛射、自旋 9 度/刻、末段 8 刻收缩消失。碎片几何取自用户建的
 * {@code Scourge_of_the_Desert_Particle.bbmodel}（5 个分组各 1 个方块），
 * 逐面 UV 直接搬到 128×128 的模型贴图上，所以外观与原模型一致。
 *
 * <p>完全绕开 {@code ParticleEngine}：自管列表 + {@code RenderLevelStageEvent} 画，
 * 这样能用任意贴图、任意盒体，不受粒子图集（atlas）限制。
 */
@Mod.EventBusSubscriber(modid = CrossboundMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ScourgeShardFx {
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(CrossboundMod.MODID,
			"textures/item/scourge_of_the_desert_model.png");
	/** 贴图边长（像素），bbmodel 的 UV 是像素坐标，需要除以它。 */
	private static final float TEX_SIZE = 128.0F;

	/** 5 块碎片的盒体（bbmodel 单位，1 单位 = 1/16 格）：x1,y1,z1,x2,y2,z2。 */
	private static final int[][] BOX = {
			{ -8, 0, -1, -6, 2, 1 },
			{ 4, 0, 0, 5, 1, 1 },
			{ -4, 0, -1, -2, 2, 1 },
			{ 1, 0, 0, 2, 1, 1 },
			{ 7, 0, 0, 8, 1, 1 }
	};

	/** 每块 6 个面（north/east/south/west/up/down）的 UV，像素坐标 u1,v1,u2,v2。 */
	private static final float[][] UV = {
			{ 9.5F, 5F, 11.5F, 7F, 9.5F, 2F, 11.5F, 4F, 9F, 8.5F, 11F, 10.5F, 12.5F, 5F, 14.5F, 7F, 16F, 8.5F, 18F, 10.5F, 15F, 6F, 17F, 8F },
			{ 3F, 40F, 4F, 41F, 3F, 38F, 4F, 39F, 2F, 40F, 3F, 41F, 3F, 39F, 4F, 40F, 2F, 38F, 3F, 39F, 2F, 39F, 3F, 40F },
			{ 2F, 40F, 4F, 42F, 0F, 38F, 2F, 40F, 0F, 42F, 2F, 44F, 2F, 42F, 4F, 44F, 0F, 40F, 2F, 42F, 2F, 38F, 4F, 40F },
			{ 1F, 1F, 2F, 2F, 1F, 1F, 2F, 2F, 0F, 1F, 1F, 2F, 0F, 1F, 1F, 2F, 0F, 0F, 1F, 1F, 0F, 1F, 1F, 2F },
			{ 35F, 21.5F, 36F, 22.5F, 36F, 22.5F, 37F, 23.5F, 36F, 21.5F, 37F, 22.5F, 37F, 20.5F, 38F, 21.5F, 37F, 21.5F, 38F, 22.5F, 36F, 20.5F, 37F, 21.5F }
	};

	/** 与 DestroyerDebrisParticle 对齐的物理常量。 */
	private static final double GRAVITY = 0.035D;
	private static final float SPIN = 9.0F;
	private static final int LIFE = 50;
	private static final int SHRINK_TICKS = 10;
	private static final double BOUNCE = 0.34D;
	private static final double GROUND_FRICTION = 0.62D;
	private static final double AIR_DRAG = 0.99D;
	private static final int MAX_SHARDS = 160;

	private static final List<Shard> SHARDS = new ArrayList<>();
	private static boolean textureTouched = false;

	private ScourgeShardFx() {
	}

	/** 生成一簇碎片：每块模型各撒 2 片，共 10 片，带环状初速与自旋。 */
	public static void burst(double x, double y, double z, double mx, double my, double mz, int total) {
		RandomSource random = RandomSource.create();
		Vec3 motion = new Vec3(mx, my, mz);
		if (motion.lengthSqr() < 1.0E-6D) {
			motion = new Vec3(0.0D, 0.0D, 0.0D);
		} else {
			motion = motion.normalize().scale(0.18D);
		}
		int count = Math.max(1, Math.min(total, BOX.length * 2));
		for (int i = 0; i < count; i++) {
			int piece = i % BOX.length;
			{
				double angle = random.nextDouble() * Math.PI * 2.0D;
				double speed = 0.06D + random.nextDouble() * 0.14D;
				Vec3 velocity = new Vec3(
						Math.cos(angle) * speed + motion.x * (0.6D + random.nextDouble() * 0.6D),
						0.20D + random.nextDouble() * 0.28D + motion.y * 0.5D,
						Math.sin(angle) * speed + motion.z * (0.6D + random.nextDouble() * 0.6D));
				Vec3 position = new Vec3(
						x + (random.nextDouble() - 0.5D) * 0.35D,
						y + (random.nextDouble() - 0.2D) * 0.35D,
						z + (random.nextDouble() - 0.5D) * 0.35D);
				SHARDS.add(new Shard(piece, position, velocity,
						random.nextFloat() * 360.0F, random.nextFloat() * 360.0F, random.nextFloat() * 360.0F,
						(random.nextFloat() - 0.5F) * 2.0F * SPIN,
						(random.nextFloat() - 0.5F) * 2.0F * SPIN,
						(random.nextFloat() - 0.5F) * 2.0F * SPIN,
						0.85F + random.nextFloat() * 0.5F));
			}
		}
		while (SHARDS.size() > MAX_SHARDS) {
			SHARDS.remove(0);
		}
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || SHARDS.isEmpty()) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		Level level = minecraft.level;
		if (level == null) {
			SHARDS.clear();
			return;
		}
		Iterator<Shard> iterator = SHARDS.iterator();
		while (iterator.hasNext()) {
			Shard shard = iterator.next();
			if (--shard.life <= 0) {
				iterator.remove();
				continue;
			}
			Vec3 next = shard.pos.add(shard.vel);
			BlockPos blockPos = BlockPos.containing(next.x, next.y, next.z);
			boolean solid = !level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty();
			if (solid) {
				if (shard.vel.y < 0.0D) {
					// 落地：竖直反弹 + 水平摩擦，自旋也一起衰减（跟汇流碎片一个手感）
					next = new Vec3(next.x, blockPos.getY() + 1.0D + 1.0E-3D, next.z);
					shard.vel = new Vec3(shard.vel.x * GROUND_FRICTION, -shard.vel.y * BOUNCE, shard.vel.z * GROUND_FRICTION);
					shard.dYaw *= 0.5F;
					shard.dPitch *= 0.5F;
					shard.dRoll *= 0.5F;
				} else {
					// 撞到天花板/侧壁：直接停住水平速度
					next = shard.pos;
					shard.vel = new Vec3(shard.vel.x * -0.2D, shard.vel.y, shard.vel.z * -0.2D);
				}
			}
			shard.pos = next;
			shard.vel = new Vec3(shard.vel.x * AIR_DRAG, shard.vel.y - GRAVITY, shard.vel.z * AIR_DRAG);
			shard.yaw += shard.dYaw;
			shard.pitch += shard.dPitch;
			shard.roll += shard.dRoll;
		}
	}

	@SubscribeEvent
	public static void onRenderLevelStage(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SHARDS.isEmpty()) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null) {
			return;
		}
		if (!textureTouched) {
			// 手动取一次贴图，确保它被 TextureManager 加载（不是方块/物品图集里的东西）
			minecraft.getTextureManager().getTexture(TEXTURE);
			textureTouched = true;
		}
		Camera camera = event.getCamera();
		Vec3 cameraPos = camera.getPosition();
		float partialTick = event.getPartialTick();
		PoseStack poseStack = event.getPoseStack();
		MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
		VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

		for (Shard shard : SHARDS) {
			float shrink = shard.life < SHRINK_TICKS ? (shard.life + partialTick) / (float) SHRINK_TICKS : 1.0F;
			if (shrink <= 0.0F) {
				continue;
			}
			Vec3 renderPos = shard.pos.subtract(shard.vel.scale(1.0D - partialTick));
			int[] box = BOX[shard.piece];
			float cx = (box[0] + box[3]) * 0.5F;
			float cy = (box[1] + box[4]) * 0.5F;
			float cz = (box[2] + box[5]) * 0.5F;

			poseStack.pushPose();
			poseStack.translate(renderPos.x - cameraPos.x, renderPos.y - cameraPos.y, renderPos.z - cameraPos.z);
			poseStack.mulPose(Axis.YP.rotationDegrees(shard.yaw + shard.dYaw * partialTick));
			poseStack.mulPose(Axis.XP.rotationDegrees(shard.pitch + shard.dPitch * partialTick));
			poseStack.mulPose(Axis.ZP.rotationDegrees(shard.roll + shard.dRoll * partialTick));
			float scale = shard.scale * shrink / 16.0F;
			poseStack.scale(scale, scale, scale);
			poseStack.translate(-cx, -cy, -cz);
			// 取碎片所在位置的当前光照：白天亮、洞里/夜里暗
			int light = LevelRenderer.getLightColor(minecraft.level, BlockPos.containing(renderPos));
			renderBox(consumer, poseStack, box, UV[shard.piece], light);
			poseStack.popPose();
		}
		bufferSource.endBatch(RenderType.entityCutoutNoCull(TEXTURE));
	}

	private static void renderBox(VertexConsumer consumer, PoseStack poseStack, int[] box, float[] uv, int light) {
		float x1 = box[0];
		float y1 = box[1];
		float z1 = box[2];
		float x2 = box[3];
		float y2 = box[4];
		float z2 = box[5];
		// north (-Z)
		quad(consumer, poseStack, uv, light, 0, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, 0.0F, 0.0F, -1.0F);
		// east (+X)
		quad(consumer, poseStack, uv, light, 1, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, 1.0F, 0.0F, 0.0F);
		// south (+Z)
		quad(consumer, poseStack, uv, light, 2, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, 0.0F, 0.0F, 1.0F);
		// west (-X)
		quad(consumer, poseStack, uv, light, 3, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, -1.0F, 0.0F, 0.0F);
		// up (+Y)
		quad(consumer, poseStack, uv, light, 4, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, 0.0F, 1.0F, 0.0F);
		// down (-Y)
		quad(consumer, poseStack, uv, light, 5, x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1, 0.0F, -1.0F, 0.0F);
	}

	private static void quad(VertexConsumer consumer, PoseStack poseStack, float[] uv, int light, int face,
			float ax, float ay, float az, float bx, float by, float bz,
			float cx, float cy, float cz, float dx, float dy, float dz,
			float nx, float ny, float nz) {
		float u1 = uv[face * 4] / TEX_SIZE;
		float v1 = uv[face * 4 + 1] / TEX_SIZE;
		float u2 = uv[face * 4 + 2] / TEX_SIZE;
		float v2 = uv[face * 4 + 3] / TEX_SIZE;
		vertex(consumer, poseStack, ax, ay, az, u1, v2, light, nx, ny, nz);
		vertex(consumer, poseStack, bx, by, bz, u2, v2, light, nx, ny, nz);
		vertex(consumer, poseStack, cx, cy, cz, u2, v1, light, nx, ny, nz);
		vertex(consumer, poseStack, dx, dy, dz, u1, v1, light, nx, ny, nz);
		// 背面（兜底，碎片翻转时不会看穿）
		vertex(consumer, poseStack, dx, dy, dz, u1, v1, light, -nx, -ny, -nz);
		vertex(consumer, poseStack, cx, cy, cz, u2, v1, light, -nx, -ny, -nz);
		vertex(consumer, poseStack, bx, by, bz, u2, v2, light, -nx, -ny, -nz);
		vertex(consumer, poseStack, ax, ay, az, u1, v2, light, -nx, -ny, -nz);
	}

	private static void vertex(VertexConsumer consumer, PoseStack poseStack, float x, float y, float z,
			float u, float v, int light, float nx, float ny, float nz) {
		consumer.vertex(poseStack.last().pose(), x, y, z)
				.color(255, 255, 255, 255)
				.uv(u, v)
				.overlayCoords(OverlayTexture.NO_OVERLAY)
				.uv2(light)
				.normal(poseStack.last().normal(), nx, ny, nz)
				.endVertex();
	}

	private static final class Shard {
		private final int piece;
		private Vec3 pos;
		private Vec3 vel;
		private float yaw;
		private float pitch;
		private float roll;
		private float dYaw;
		private float dPitch;
		private float dRoll;
		private final float scale;
		private int life = LIFE;

		private Shard(int piece, Vec3 pos, Vec3 vel, float yaw, float pitch, float roll,
				float dYaw, float dPitch, float dRoll, float scale) {
			this.piece = piece;
			this.pos = pos;
			this.vel = vel;
			this.yaw = yaw;
			this.pitch = pitch;
			this.roll = roll;
			this.dYaw = dYaw;
			this.dPitch = dPitch;
			this.dRoll = dRoll;
			this.scale = scale;
		}
	}
}
