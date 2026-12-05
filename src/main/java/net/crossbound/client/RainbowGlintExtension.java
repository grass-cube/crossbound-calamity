package net.crossbound.client;

import net.minecraft.client.renderer.RenderType;

import org.confluence.mod.client.effect.RenderStateShardAccessor;
import org.confluence.mod.client.renderer.item.MutableRenderTypeItemExtension;

/**
 * 饰品在手上 / 背包里的彩色流光，照抄汇流的做法。
 *
 * <p>汇流的机制拆开是三件东西：
 * <ol>
 *   <li>{@code ColoredGlintContext}：一条自带 {@code RenderType} 的「着色附魔光」通道，
 *       内部存一个可写的 {@code float[] glintColor}；</li>
 *   <li>{@code RenderStateShardAccessor.GLINT_RAINBOW}：预建好的那条通道，汇流自己在
 *       {@code GameClientEvents#clientTick} 里每客户端 tick 调一次
 *       {@code setGlintColor(ExpertColorAnimation.getRed/Green/Blue())}，颜色因此一直在变；</li>
 *   <li>{@code MutableRenderTypeItemExtension}：一个 {@code IClientItemExtensions}，
 *       它的 BEWLR 先把模型按正常 RenderType 画一遍，再用传入的 RenderType 把同一份模型
 *       <b>原样再画一遍</b>——第二遍就是那层彩色流光。</li>
 * </ol>
 *
 * <p>所以物品这边只要把渲染扩展换成 {@code MutableRenderTypeItemExtension} 并返回
 * {@code GLINT_RAINBOW.renderType()} 就够了，颜色循环、深度处理、叠加方式全部沿用汇流的，
 * 自己的模组一行渲染代码都不用写。
 */
public final class RainbowGlintExtension extends MutableRenderTypeItemExtension {

	public RainbowGlintExtension() {
		super(stack -> rainbowRenderType());
	}

	private static RenderType rainbowRenderType() {
		return RenderStateShardAccessor.GLINT_RAINBOW.renderType();
	}
}
