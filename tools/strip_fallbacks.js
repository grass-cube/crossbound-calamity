const fs = require('fs');
const edits = [];

function patch(file, pairs) {
  let s = fs.readFileSync(file, 'utf8');
  for (const [from, to] of pairs) {
    if (!s.includes(from)) { edits.push(`!! ${file}: 未匹配 -> ${from.slice(0, 60).replace(/\n/g, '\\n')}`); continue; }
    s = s.split(from).join(to);
    edits.push(`ok ${file}`);
  }
  fs.writeFileSync(file, s);
}

// 1) ConfluenceRainbow：去掉 isLoaded 守卫
patch('src/main/java/net/build/crossbound/compat/ConfluenceRainbow.java', [
  [`        tried = true;
        if (!ModList.get().isLoaded("confluence")) {
            return null;
        }
        try {`, `        tried = true;
        try {`],
]);

// 2) RainbowTooltip：去掉 isLoaded 守卫与 try/catch 兜底
patch('src/main/java/net/build/crossbound/client/RainbowTooltip.java', [
  [`        // 1) 本模组里维基标注 rainbow 的两件（即使没装汇流也保持彩色）
        if (stack.is(CrossboundModItems.TREASURE_BAG_DESERTS_COURGE.get())
                || stack.is(CrossboundModItems.OCEAN_CREST.get())) {
            return true;
        }
        // 2) 任何稀有度名是 rainbow / expert / master 的物品
        if (!ModList.get().isLoaded("confluence")) return false;
        try {
            return Direct.isRainbowTier(ModRarity.getRarity(stack));
        } catch (Throwable t) {
            return false;
        }`,
   `        // 1) 本模组里维基标注 rainbow 的两件
        if (stack.is(CrossboundModItems.TREASURE_BAG_DESERTS_COURGE.get())
                || stack.is(CrossboundModItems.OCEAN_CREST.get())) {
            return true;
        }
        // 2) 任何稀有度名是 rainbow / expert / master 的物品
        return Direct.isRainbowTier(ModRarity.getRarity(stack));`],
]);

// 3) LoreDrops：去掉 isLoaded 守卫
patch('src/main/java/net/build/crossbound/event/LoreDrops.java', [
  [`		if (!ModList.get().isLoaded("confluence")) {
			return;
		}
`, ``],
]);

// 4) DesertScourgeEntity：字体不再判断是否装了汇流
patch('src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java', [
  [`		if (net.minecraftforge.fml.ModList.get().isLoaded("confluence")) {
			style = style.withFont(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("confluence", "palat"));
		}`, `		style = style.withFont(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("confluence", "palat"));`],
]);

console.log(edits.join('\n'));
