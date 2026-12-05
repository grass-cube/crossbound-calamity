package net.crossbound.client.renderer;

import net.crossbound.entity.StormlionEntity;
import net.crossbound.geckolib.StormlionGeoModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** 风暴蚁狮渲染器：走 GeckoLib，模型来自 stormlion.bbmodel */
public class StormlionRenderer extends GeoEntityRenderer<StormlionEntity> {
	public StormlionRenderer(EntityRendererProvider.Context context) {
		super(context, new StormlionGeoModel());
		this.shadowRadius = 0.6F;
	}

	/** 原版死亡表现（翻倒 + 白烟）由尸块系统取代：死亡后不再渲染本体。 */
	@Override
	public void render(StormlionEntity entity, float entityYaw, float partialTick, com.mojang.blaze3d.vertex.PoseStack poseStack,
			net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight) {
		// 不在这里拦截死亡帧：碎片抓取挂在 GeoRenderEvent.Entity.Post 上，
		// 一旦提前 return，Post 事件就不会触发 → 碎块永远不生成。
		// 死亡表现由 DeathFragments 在生成碎块后 discard 掉本体来跳过（照抄汇流）。
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}
}
