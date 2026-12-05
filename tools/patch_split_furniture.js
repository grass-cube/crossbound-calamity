const fs = require('fs');

// ---- 1) 在同一条链里插入 furniture 分页（建筑方块 → 家具 → 器械） ----
const p = 'src/main/java/net/build/crossbound/init/CrossboundModTabs.java';
let s = fs.readFileSync(p, 'utf8');

if (!s.includes('FURNITURE')) {
  // building_blocks 的 nextId 改成 furniture
  s = s.replace('tab("building_blocks", "devices",', 'tab("building_blocks", "furniture",');

  // 在 BUILDING_BLOCKS 声明之后插入 FURNITURE 声明
  const anchor = '\t/** 器械 */';
  const furniture = [
    '\t/** 家具 */',
    '\tpublic static final RegistryObject<CreativeModeTab> FURNITURE = tab("furniture", "devices",',
    '\t\t\t() -> new ItemStack(Items.CRAFTING_TABLE), List.of());',
    ''
  ].join('\n');
  if (!s.includes(anchor)) {
    console.log('MISS anchor 器械');
    process.exit(1);
  }
  s = s.replace(anchor, furniture + anchor);
  fs.writeFileSync(p, s);
  console.log('java patched');
} else {
  console.log('java already has FURNITURE');
}

// ---- 2) lang：建筑方块家具 拆成两页 ----
const langs = [
  'src/main/resources/assets/crossbound/lang/zh_cn.json',
  'src/main/resources/assets/crossbound/lang/en_us.json',
];
for (const f of langs) {
  const j = JSON.parse(fs.readFileSync(f, 'utf8'));
  const isZh = f.endsWith('zh_cn.json');
  j['creativetab.crossbound.building_blocks'] = isZh ? '跨世之灾 | 建筑方块' : 'Crossbound | Building Blocks';
  j['creativetab.crossbound.furniture'] = isZh ? '跨世之灾 | 家具' : 'Crossbound | Furniture';
  fs.writeFileSync(f, JSON.stringify(j, null, 2) + '\n');
  console.log(f, 'ok');
}
