package net.crossbound.client.renderer;

import net.minecraft.resources.ResourceLocation;

import net.crossbound.entity.BrittleStarMinion;
import org.confluence.mod.client.summoner.AbstractAttachmentEntityGeoRenderer;
import org.confluence.mod.client.summoner.ModelContext;
import org.confluence.mod.client.summoner.RenderContext;
import org.confluence.mod.common.summoner.attachmentEntity.PathNode;

/**
 * 海蛇尾（召唤物）渲染器。
 *
 * <p>base 推导出三个资源：{@code geo/entity/brittle_star.geo.json}、
 * {@code textures/entity/brittle_star.png}（单数 entity）、{@code animations/entity/brittle_star.animation.json}。
 *
 * <p>模型原始尺寸只有 3.74×1.73×9.0 单位（≈0.23×0.11×0.56 格），所以放大 3 倍（≈0.7×0.33×1.7 格）。
 * geo 朝 -Z，MC yaw=0 朝 +Z，故整体转 180°。
 * <b>不要覆写 modelModify</b>（那是整条绘制管线），改 createContext。
 */
public class BrittleStarMinionRenderer extends AbstractAttachmentEntityGeoRenderer<BrittleStarMinion> {
	private static final ResourceLocation BASE = ResourceLocation.fromNamespaceAndPath("crossbound", "entity/brittle_star");
	private static final float SCALE = 3.0F;
	private static final ModelContext MODEL = new ModelContext()
			.scale(SCALE, SCALE, SCALE)
			.rotationOffset(180.0F, 0.0F, 0.0F)
			.alphaDistanceFactor(1.5F);

	public BrittleStarMinionRenderer() {
		super(BASE);
	}

	@Override
	protected RenderContext<BrittleStarMinion> createContext(BrittleStarMinion minion, PathNode node, float partialTick, int light) {
		return new RenderContext<BrittleStarMinion>(minion, node, partialTick, light).model(MODEL);
	}
}
