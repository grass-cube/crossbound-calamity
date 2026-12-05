package net.crossbound.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.crossbound.item.SaharaSlicersItem;

/**
 * 把萨哈拉切割者攒下的飞刀画在玩家背后。
 *
 * <p>层数直接读手上那件物品的 NBT（{@link SaharaSlicersItem#BOLTS_KEY}），
 * 物品栈的 NBT 本来就跟着同步包走，所以服务端加、客户端画，中间不需要额外的自定义包。</p>
 *
 * <p>排版：两列竖排，从腰部往上叠，最多 10 把 = 每列 5 把；始终朝向镜头。</p>
 */
@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SlicerBoltDisplay {

	private static final ResourceLocation TEXTURE =
			ResourceLocation.fromNamespaceAndPath("crossbound", "textures/item/sahara_slicers_bolt.png");
	private static final float HALF_WIDTH = 0.20F;
	private static final float HALF_HEIGHT = 0.50F;
	/** 离玩家身体中心的距离（背后方向）。 */
	private static final double BEHIND = 0.65D;
	/** 两列的左右偏移。 */
	private static final double COLUMN = 0.26D;
	/** 每上一把抬高的距离。 */
	private static final double STEP = 0.24D;
	/** 最底下一把的高度。 */
	private static final double BASE_HEIGHT = 0.55D;

	@SubscribeEvent
	public static void onRenderLevelStage(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || minecraft.player == null) {
			return;
		}
		Camera camera = event.getCamera();
		Vec3 cameraPos = camera.getPosition();
		float partialTick = event.getPartialTick();
		PoseStack poseStack = event.getPoseStack();
		MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
		VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
		boolean drewAny = false;

		for (Player player : minecraft.level.players()) {
			int bolts = countBolts(player);
			if (bolts <= 0) {
				continue;
			}
			double px = Mth.lerp(partialTick, player.xo, player.getX());
			double py = Mth.lerp(partialTick, player.yo, player.getY());
			double pz = Mth.lerp(partialTick, player.zo, player.getZ());

			Vec3 look = player.getLookAngle();
			Vec3 flat = new Vec3(look.x, 0.0D, look.z);
			if (flat.lengthSqr() < 1.0E-6D) {
				flat = new Vec3(0.0D, 0.0D, 1.0D);
			}
			flat = flat.normalize();
			// 背后方向 + 侧向
			Vec3 behind = flat.scale(-BEHIND);
			Vec3 side = new Vec3(-flat.z, 0.0D, flat.x).normalize();

			for (int i = 0; i < bolts; i++) {
				int column = i % 2;             // 0 = 左，1 = 右
				int row = i / 2;                // 第几把往上
				double offsetX = behind.x + side.x * COLUMN * (column == 0 ? -1.0D : 1.0D);
				double offsetZ = behind.z + side.z * COLUMN * (column == 0 ? -1.0D : 1.0D);
				double y = py + BASE_HEIGHT + row * STEP;
				Vec3 pos = new Vec3(px + offsetX, y, pz + offsetZ);

				int light = LevelRenderer.getLightColor(minecraft.level, BlockPos.containing(pos));
				poseStack.pushPose();
				poseStack.translate(pos.x - cameraPos.x, pos.y - cameraPos.y, pos.z - cameraPos.z);
				poseStack.mulPose(camera.rotation());
				// 轻微摆动，避免排得太死板
				poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(
						Mth.sin((player.tickCount + i * 7) * 0.25F) * 8.0F));
				poseStack.scale(1.0F, -1.0F, 1.0F);
				quad(consumer, poseStack, light);
				poseStack.popPose();
				drewAny = true;
			}
		}

		if (drewAny) {
			bufferSource.endBatch(RenderType.entityCutoutNoCull(TEXTURE));
		}
	}

	private static int countBolts(Player player) {
		int total = 0;
		for (ItemStack stack : new ItemStack[] {player.getMainHandItem(), player.getOffhandItem()}) {
			if (stack.getItem() instanceof SaharaSlicersItem) {
				total = Math.max(total, SaharaSlicersItem.getBolts(stack));
			}
		}
		return total;
	}

	private static void quad(VertexConsumer consumer, PoseStack poseStack, int light) {
		vertex(consumer, poseStack, -HALF_WIDTH, -HALF_HEIGHT, 0.0F, 0.0F, 1.0F, light);
		vertex(consumer, poseStack, HALF_WIDTH, -HALF_HEIGHT, 0.0F, 1.0F, 1.0F, light);
		vertex(consumer, poseStack, HALF_WIDTH, HALF_HEIGHT, 0.0F, 1.0F, 0.0F, light);
		vertex(consumer, poseStack, -HALF_WIDTH, HALF_HEIGHT, 0.0F, 0.0F, 0.0F, light);
	}

	private static void vertex(VertexConsumer consumer, PoseStack poseStack,
			float x, float y, float z, float u, float v, int light) {
		consumer.vertex(poseStack.last().pose(), x, y, z)
				.color(255, 255, 255, 255)
				.uv(u, v)
				.overlayCoords(OverlayTexture.NO_OVERLAY)
				.uv2(light)
				.normal(0.0F, 0.0F, 1.0F)
				.endVertex();
	}
}
