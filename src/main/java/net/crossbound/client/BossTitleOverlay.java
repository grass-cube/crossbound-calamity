package net.crossbound.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.crossbound.entity.DesertScourgeEntity;

import java.util.List;

/**
 * 灾厄式 Boss 出场字幕：荒漠灾虫进入视野时，屏幕上方浮出一条横带 + 名字，淡入停留淡出。
 * 纯客户端（客户端本来就看得见这个实体，不需要发包）。同一只只提示一次（按实体 id 记忆）。
 */
@Mod.EventBusSubscriber(modid = "crossbound", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BossTitleOverlay {
    private static final double RANGE_SQR = 128.0D * 128.0D;
    private static final int DURATION = 120;      // 总时长（tick）：淡入 20 + 停留 80 + 淡出 20
    private static final int FADE = 20;

    private static int shownEntityId = -1;
    private static int timer = -1;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            timer = -1;
            shownEntityId = -1;
            return;
        }
        if (timer > 0) {
            timer--;
            return;
        }
        List<DesertScourgeEntity> bosses = mc.level.getEntitiesOfClass(DesertScourgeEntity.class,
                mc.player.getBoundingBox().inflate(128.0D), e -> e.isAlive() && !e.isInvisible() && !e.isNuisance());
        for (DesertScourgeEntity boss : bosses) {
            if (boss.distanceToSqr(mc.player) > RANGE_SQR) continue;
            if (boss.getId() == shownEntityId) continue;
            shownEntityId = boss.getId();
            timer = DURATION;
            break;
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (timer <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        int w = event.getGuiGraphics().guiWidth();
        int elapsed = DURATION - timer;
        float alpha = elapsed < FADE ? elapsed / (float) FADE
                : (timer < FADE ? timer / (float) FADE : 1.0F);
        alpha = Mth.clamp(alpha, 0.0F, 1.0F);

        GuiGraphics g = event.getGuiGraphics();
        int bandY = 40;
        int bandH = 46;
        int bg = ((int) (alpha * 150.0F) << 24) | 0x0A0500;
        g.fill(0, bandY, w, bandY + bandH, bg);

        // 上下两条暗金细线
        int line = ((int) (alpha * 220.0F) << 24) | 0xC8A24A;
        g.fill(0, bandY, w, bandY + 1, line);
        g.fill(0, bandY + bandH - 1, w, bandY + bandH, line);

        int titleColor = ((int) (alpha * 255.0F) << 24) | 0xE8D9B5;
        int subColor = ((int) (alpha * 190.0F) << 24) | 0xC8A24A;

        g.pose().pushPose();
        float scale = 1.6F;
        g.pose().translate(w / 2.0F, bandY + 10.0F, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        Component title = Component.literal("荒 漠 灾 虫").withStyle(ChatFormatting.BOLD);
        g.drawString(mc.font, title, -mc.font.width(title) / 2, 0, titleColor, false);
        g.pose().popPose();

        Component sub = Component.literal("The Desert Scourge");
        g.drawString(mc.font, sub, (w - mc.font.width(sub)) / 2, bandY + 30, subColor, false);
        RenderSystem.enableBlend();
    }
}
