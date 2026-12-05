package net.crossbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;

import net.crossbound.CrossboundMod;
import net.crossbound.entity.BabyStormlionMinion;
import org.confluence.mod.client.summoner.AbstractAttachmentEntityGeoRenderer;
import org.confluence.mod.client.summoner.ModelContext;
import org.confluence.mod.client.summoner.RenderContext;
import org.confluence.mod.common.summoner.attachmentEntity.PathNode;

/**
 * 幼年风暴蚁狮（召唤物）渲染器。
 *
 * <p>汇流的 {@code AbstractAttachmentEntityGeoRenderer(ResourceLocation base)} 会按约定从 base 推导三个资源：
 * <ul>
 *   <li>{@code crossbound:geo/entity/baby_stormlion.geo.json}</li>
 *   <li>{@code crossbound:textures/entity/baby_stormlion.png}（注意是 entity 单数）</li>
 *   <li>{@code crossbound:animations/entity/baby_stormlion.animation.json}</li>
 * </ul>
 *
 * <p><b>千万不要覆写 {@code modelModify}</b>：基类里整个绘制管线就写在那儿（PathNode 的 yaw/pitch/roll
 * 四元数 → ModelContext 的 scale/translate → {@code AfterimageManager.renderModel(...)} → {@code render(...)}），
 * 覆写后如果不手动回调，模型一次都画不出来。要改缩放/朝向只能覆写 {@link #createContext} 往
 * {@link ModelContext} 里塞参数，这也是汇流 {@code DesertTigerRenderer} 的做法。
 *
 * <p>模型是 31×19×48 单位（≈1.9×1.2×3.0 格），原尺寸太大，缩到 0.30（≈0.6×0.35×0.9 格）。
 * geo 的头朝 -Z（bedrock 导出），而 MC 实体 yaw=0 朝 +Z，所以整体要再转 180°。
 */
public class BabyStormlionMinionRenderer extends AbstractAttachmentEntityGeoRenderer<BabyStormlionMinion> {
	private static final ResourceLocation BASE = ResourceLocation.fromNamespaceAndPath("crossbound", "entity/baby_stormlion");
	private static final float SCALE = 0.30F;
	private static final ModelContext MODEL = new ModelContext()
			.scale(SCALE, SCALE, SCALE)
			.rotationOffset(180.0F, 0.0F, 0.0F)
			.alphaDistanceFactor(1.5F);
	private static int logged;

	public BabyStormlionMinionRenderer() {
		super(BASE);
	}

	@Override
	protected RenderContext<BabyStormlionMinion> createContext(BabyStormlionMinion minion, PathNode node, float partialTick, int light) {
		if (logged < 5) {
			logged++;
			CrossboundMod.LOGGER.info("[crossbound] 渲染幼年风暴蚁狮 pos={} walking={}",
					node == null ? "null" : node.pos(), minion.isWalking());
		}
		return new RenderContext<BabyStormlionMinion>(minion, node, partialTick, light).model(MODEL);
	}
}
