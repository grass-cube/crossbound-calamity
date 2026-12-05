const fs = require('fs');

// 1) 法杖稀有度（价钱 2000 铜 = 20 银已有）
let p = 'src/main/java/net/build/crossbound/item/StormjawStaffItem.java';
let s = fs.readFileSync(p, 'utf8');
const a = 'super(ConfluenceCompat.value(new Item.Properties().stacksTo(1), 2000),';
const b = 'super(ConfluenceCompat.value(ConfluenceCompat.rarity(new Item.Properties().stacksTo(1), "pink"), 2000),';
if (s.includes(a)) { s = s.replace(a, b); fs.writeFileSync(p, s, 'utf8'); console.log('staff rarity ok'); }
else console.log('staff rarity MISS');

// 2) 召唤物显示名 key：summon.<ns>.<path>
for (const [file, text] of [
  ['src/main/resources/assets/crossbound/lang/zh_cn.json', '幼年风暴蚁狮'],
  ['src/main/resources/assets/crossbound/lang/en_us.json', 'Baby Stormlion']
]) {
  const json = JSON.parse(fs.readFileSync(file, 'utf8'));
  json['summon.crossbound.baby_stormlion'] = text;
  fs.writeFileSync(file, JSON.stringify(json, null, 2) + '\n', 'utf8');
  console.log('lang ok', file);
}
