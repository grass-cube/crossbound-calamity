const fs = require('fs');

const ZH = {
  nature_blocks: '跨世之灾|自然方块',
  building_blocks: '跨世之灾|建筑方块家具',
  devices: '跨世之灾|器械',
  materials: '跨世之灾|材料',
  misc: '跨世之灾|杂项',
  potions_food: '跨世之灾|药水与食物',
  tools: '跨世之灾|工具',
  accessories: '跨世之灾|饰品',
  armor: '跨世之灾|盔甲',
  warrior_weapons: '跨世之灾|战士武器',
  ranger_weapons: '跨世之灾|射手武器',
  mage_weapons: '跨世之灾|法师武器',
  summoner_weapons: '跨世之灾|召唤师武器',
  rogue_weapons: '跨世之灾|盗贼武器',
  creatures: '跨世之灾|生物',
};
const EN = {
  nature_blocks: 'Crossbound|Natural Blocks',
  building_blocks: 'Crossbound|Building Blocks',
  devices: 'Crossbound|Devices',
  materials: 'Crossbound|Materials',
  misc: 'Crossbound|Miscellaneous',
  potions_food: 'Crossbound|Potions & Food',
  tools: 'Crossbound|Tools',
  accessories: 'Crossbound|Accessories',
  armor: 'Crossbound|Armor',
  warrior_weapons: 'Crossbound|Melee Weapons',
  ranger_weapons: 'Crossbound|Ranged Weapons',
  mage_weapons: 'Crossbound|Magic Weapons',
  summoner_weapons: 'Crossbound|Summon Weapons',
  rogue_weapons: 'Crossbound|Rogue Weapons',
  creatures: 'Crossbound|Creatures',
};

function apply(path, map) {
  const raw = fs.readFileSync(path, 'utf8');
  const json = JSON.parse(raw);
  delete json['item_group.crossbound.hmzc'];
  for (const [id, name] of Object.entries(map)) json['item_group.crossbound.' + id] = name;
  // 保持原有 key 顺序：先写回，再按字母序整理 item_group 之外的部分不变
  fs.writeFileSync(path, JSON.stringify(json, null, 2) + '\n');
  console.log(path, '已写入', Object.keys(map).length, '个分页名');
}

apply('src/main/resources/assets/crossbound/lang/zh_cn.json', ZH);
apply('src/main/resources/assets/crossbound/lang/en_us.json', EN);
