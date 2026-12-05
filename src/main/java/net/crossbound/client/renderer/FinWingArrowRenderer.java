package net.crossbound.client.renderer;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import net.crossbound.entity.FinWingArrowEntity;

/**
 * 鳍翼箭用原版 {@link ArrowRenderer} 的箭矢模型渲染（32×32 的箭矢 UV 布局），
 * 贴图是 {@code textures/entity/projectile/barinade_arrow.png}。
 *
 * <p>之前用 {@code ThrownItemRenderer} 是因为只有 17×17 的物品图标，套原版箭模型会糊；
 * 现在有了 32×32 的模型贴图，就改回真正的箭矢模型（会跟着速度摆头、有拖尾朝向）。
 */
public class FinWingArrowRenderer extends ArrowRenderer<FinWingArrowEntity> {
	public static final ResourceLocation TEXTURE =
			ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entity/projectile/barinade_arrow.png");

	public FinWingArrowRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public ResourceLocation getTextureLocation(FinWingArrowEntity entity) {
		return TEXTURE;
	}
}
