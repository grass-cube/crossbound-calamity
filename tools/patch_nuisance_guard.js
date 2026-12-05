// 沙漠祸害不能掉 Boss 奖励：
// 1) die() 里跳过「已被打败」播报与体节处理以外的收尾（本体逻辑不变）
// 2) BossLootHandler 跳过祸害
// 3) LoreDrops 跳过祸害
// 4) beginSplit 里去掉对 baby 的 finalizeSpawn（它会把血量/位置重置成 Boss 的，还会广播「已苏醒」）
const fs = require('fs');

function patch(file, pairs) {
  let s = fs.readFileSync(file, 'utf8');
  for (const [from, to, tag] of pairs) {
    if (!s.includes(from)) { console.log('MISS  ' + tag + ' @ ' + file); continue; }
    s = s.split(from).join(to);
    console.log('OK    ' + tag);
  }
  fs.writeFileSync(file, s);
}

// ---- 1) 分裂时不要再走 finalizeSpawn ----
patch('src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java', [[
`			baby.moveTo(x, target.getY() - 3.0, z, this.random.nextFloat() * 360.0F, 0.0F);
			baby.setNuisance(true);
			baby.setTarget(target);
			if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
				baby.finalizeSpawn(serverLevel, this.level().getCurrentDifficultyAt(baby.blockPosition()),
						net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
			}
			baby.setNuisance(true);
			baby.setTarget(target);`,
`			baby.setNuisance(true);
			baby.moveTo(x, target.getY() - 3.0, z, this.random.nextFloat() * 360.0F, 0.0F);
			baby.setTarget(target);`,
  '分裂不再 finalizeSpawn'
]]);

// ---- 2) die 里祸害不播报 ----
patch('src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java', [[
`		this.bodySegments.clear();
		this.broadcastBossMessage("%s已被打败！");`,
`		this.bodySegments.clear();
		if (this.nuisance) return;
		this.broadcastBossMessage("%s已被打败！");`,
  '祸害死亡不播报'
]]);

// ---- 3) 宝藏袋只给本体 ----
patch('src/main/java/net/build/crossbound/BossLootHandler.java', [[
`        if (!(event.getEntity() instanceof DesertScourgeEntity boss)) return;`,
`        if (!(event.getEntity() instanceof DesertScourgeEntity boss)) return;
        if (boss.isNuisance()) return; // 沙漠祸害不是 Boss，不掉宝藏袋`,
  'BossLootHandler 跳过祸害'
]]);

// ---- 4) 传颂之物只给本体 ----
let lore = fs.readFileSync('src/main/java/net/build/crossbound/event/LoreDrops.java', 'utf8');
if (lore.includes('DesertScourgeEntity')) {
  console.log('LoreDrops 已引用实体类，检查是否需要守卫');
} else {
  console.log('NOTE  LoreDrops 按实体类型 id 查表，祸害同类型 → 需要独立守卫');
}
