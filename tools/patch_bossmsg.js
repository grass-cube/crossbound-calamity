const fs=require('fs');
const p='src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java';
let s=fs.readFileSync(p,'utf8');
const before=s;

// 1) 颜色改成汇流 GlobalColors.EVENT 的精确值 0xAF4BFF
s=s.replace('private static final int BOSS_MESSAGE_COLOR = 0xAC4AFB; // 汇流聊天栏实际取色（截图采样）',
            'private static final int BOSS_MESSAGE_COLOR = 0xAF4BFF; // = 汇流 GlobalColors.EVENT（11488255）');

// 2) 去掉 palat 字体（汇流类里根本没有任何 withFont 调用），改成 BOLD
s=s.replace(`\t\t// 字体也照抄汇流：他们的 Boss 播报用 confluence:palat（Terraria 风格的衬线位图字体）。
\t\t// palat 只覆盖 a-z / A-Z，中文会走它 providers 里 reference 的 minecraft:include/unifont ——
\t\t// 这正是你截图里那种「方块感」的中文，和默认字体的中文不一样。
\t\tstyle = style.withFont(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("confluence", "palat"));`,
`\t\t// 汇流的实现（org.confluence.lib.api.entity.Boss 的静态 sendBossMessage）是：
\t\t// Component.translatable(key, name).withColor(GlobalColors.EVENT.get()).withStyle(ChatFormatting.BOLD)
\t\t// —— 没有 withFont，字形差异来自 BOLD（原版粗体是把同一张字形右移 1px 重画），不是自定义字体。
\t\tstyle = style.applyFormat(net.minecraft.ChatFormatting.BOLD);`);

if(s===before){console.log('NO CHANGE'); process.exit(1);}
fs.writeFileSync(p,s);
console.log('patched:', s.includes('0xAF4BFF'), s.includes('ChatFormatting.BOLD'), !s.includes('palat'));
