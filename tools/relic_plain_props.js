const fs = require('fs');
const P = 'src/main/java/net/build/crossbound/item/DesertScourgeRelicItem.java';
let s = fs.readFileSync(P, 'utf8');
const from = `		super(block, ConfluenceCompat.value(new Item.Properties().fireResistant(), 10000));`;
const to = `		super(block, ConfluenceCompat.value(new Item.Properties(), 10000));`;
if (!s.includes(from)) { console.log('!! 未匹配'); process.exit(1); }
s = s.replace(from, to);
s = s.replace('// 与汇流的圣物物品完全一致：只有 Property() 本体 + 数据表定价，不挂任何稀有度。',
              '// 与汇流的圣物物品完全一致：裸 Property() + 数据表定价，既无稀有度也无 fireResistant。');
fs.writeFileSync(P, s);
console.log('已去掉 fireResistant');
