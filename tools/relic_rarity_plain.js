const fs = require('fs');
const P = 'src/main/java/net/build/crossbound/item/DesertScourgeRelicItem.java';
let s = fs.readFileSync(P, 'utf8');

const from = `	public DesertScourgeRelicItem(net.minecraft.world.level.block.Block block) {
		super(block, ConfluenceCompat.value(
				ConfluenceCompat.rarity(new Item.Properties().rarity(Rarity.RARE).fireResistant(), "red"), 10000));
	}`;
const to = `	public DesertScourgeRelicItem(net.minecraft.world.level.block.Block block) {
		// 与汇流的圣物物品完全一致：只有 Property() 本体 + 数据表定价，不挂任何稀有度。
		// 依据：RelicBlock$BItem 的构造字节码是 new Item$Properties() 直接交给 BlockItem，
		// 而 confluence 的 data_maps/item/value.json 里 11 件圣物统一是 10000（= 1 金）。
		super(block, ConfluenceCompat.value(new Item.Properties().fireResistant(), 10000));
	}`;

if (!s.includes(from)) { console.log('!! 未匹配'); process.exit(1); }
s = s.replace(from, to);

// Rarity 这个 import 若已无人使用则删掉
const stillUsesRarity = s.split('\n').some(l => l.includes('Rarity') && !l.trim().startsWith('import'));
if (!stillUsesRarity) s = s.replace(/^import net\.minecraft\.world\.item\.Rarity;\r?\n/m, '');

fs.writeFileSync(P, s);
console.log('圣物稀有度已去掉（与汇流一致：无稀有度 → 白名）');
