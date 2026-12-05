package net.crossbound.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.crossbound.entity.TreasureBagEntity;
import org.joml.Matrix4f;

import java.util.Calendar;

/**
 * 宝藏袋掉落时的渲染器，对应汇流来世的 TreasureBagRenderer。
 *
 * 三层效果：
 *  1. 物品本体用 0xF000F0（满亮度）渲染 —— 洞穴里、下界、水里都不会变暗；
 *  2. 12 片随机朝向的光锥，中心不透明、尖端透明，按游戏时间缓慢旋转；
 *  3. 只对主人渲染 —— 不是主人时连物品本体都不画（别人完全看不见）。
 *
 * 1.20.1 相对汇流来世 1.21 源码的改动：
 *  - addVertex(...)  → vertex(...).endVertex()（1.21 才合并成 addVertex）
 *  - entity.getAge() → entity.tickCount（1.20.1 的 ItemEntity 没有 getAge 的公开访问）
 *  - LibMathUtils.HALF_SQRT_3 → 本地常量
 *  - DateUtils.getCalendar()  → Calendar.getInstance()
 */
public class TreasureBagEntityRenderer extends ItemEntityRenderer {
    private static final float LENGTH = 1.0F;
    private static final float WIDTH = 0.4F;
    /** (float)(Math.sqrt(3) / 2) */
    private static final float HALF_SQRT_3 = 0.8660254F;

    /** 用「年月日」当随机种子：同一天进游戏，光锥的初始朝向一致 */
    private final long time;

    public TreasureBagEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        this.time = Long.parseLong("" + year + (month < 10 ? "0" + month : month) + (day < 10 ? "0" + day : day));
    }

    @Override
    public void render(ItemEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        // 不是主人（或者不是我们的宝藏袋）→ 什么都不画
        if (!(entity instanceof TreasureBagEntity bag) || !bag.isOwner(Minecraft.getInstance().player)) {
            this.shadowStrength = 0.0F;
            return;
        }

        this.shadowStrength = 1.0F;
        // 满亮度：0xF000F0 = 天空光 15 + 方块光 15
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, 0xF000F0);

        float delta = ((float) entity.level().getGameTime() + partialTicks) / 200.0F;
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.lightning());

        poseStack.pushPose();
        // 跟随物品上下浮动
        float y = Mth.sin(((float) entity.tickCount + partialTicks) / 10.0F + entity.bobOffs) * 0.1F;
        poseStack.translate(0.0F, 0.20F + y, 0.0F);

        RandomSource random = RandomSource.create(this.time);
        for (int i = 0; i < 12; i++) {
            poseStack.mulPose(Axis.XP.rotationDegrees(i * random.nextInt(60) + delta * random.nextInt(30)));
            poseStack.mulPose(Axis.YN.rotationDegrees(i * random.nextInt(60) + delta * random.nextInt(60)));
            poseStack.mulPose(Axis.ZP.rotationDegrees(i * random.nextInt(60) + delta * random.nextInt(90)));
            Matrix4f matrix = poseStack.last().pose();
            cone(vertexConsumer, matrix, random);
        }
        poseStack.popPose();
    }


    /** 一片光锥：中心点亮、外圈三点全透明，形成从亮到消失的渐变 */
    private static void cone(VertexConsumer vertexConsumer, Matrix4f matrix, RandomSource random) {
        vertexConsumer.vertex(matrix, 0.0F, 0.0F, 0.0F)
                .color(random.nextInt(255), random.nextInt(255), random.nextInt(255), 255).endVertex();
        vertexConsumer.vertex(matrix, -HALF_SQRT_3 * WIDTH, LENGTH, -0.5F * WIDTH)
                .color(random.nextInt(255), random.nextInt(255), random.nextInt(255), 0).endVertex();
        vertexConsumer.vertex(matrix, HALF_SQRT_3 * WIDTH, LENGTH, -0.5F * WIDTH)
                .color(random.nextInt(255), random.nextInt(255), random.nextInt(255), 0).endVertex();
        vertexConsumer.vertex(matrix, 0.0F, LENGTH, WIDTH)
                .color(random.nextInt(255), random.nextInt(255), random.nextInt(255), 0).endVertex();
    }
}
