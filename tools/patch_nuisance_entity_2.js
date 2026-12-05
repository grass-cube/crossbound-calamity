// 沙漠祸害独立实体：注册、渲染、字幕过滤、boss 血条字段
const fs = require('fs');

function patch(file, pairs) {
  let s = fs.readFileSync(file, 'utf8');
  for (const [from, to, tag] of pairs) {
    if (!s.includes(from)) { console.log('MISS  ' + tag); continue; }
    s = s.split(from).join(to);
    console.log('OK    ' + tag);
  }
  fs.writeFileSync(file, s);
}

// 1) bossInfo 转 protected，子类才能隐藏
patch('src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java', [
  [`	private final ServerBossEvent bossInfo = new ServerBossEvent(`,
   `	protected final ServerBossEvent bossInfo = new ServerBossEvent(`,
   'bossInfo 改 protected']
]);

// 2) 出场字幕过滤掉祸害
patch('src/main/java/net/build/crossbound/client/BossTitleOverlay.java', [
  [`				mc.player.getBoundingBox().inflate(128.0D), e -> e.isAlive() && !e.isInvisible());`,
   `				mc.player.getBoundingBox().inflate(128.0D), e -> e.isAlive() && !e.isInvisible() && !e.isNuisance());`,
   '字幕过滤祸害']
]);

// 3) 注册实体类型
patch('src/main/java/net/build/crossbound/CrossboundMod.java', [
  [`		CrossboundExtraMinions.REGISTRY.register(bus);`,
   `		CrossboundExtraMinions.REGISTRY.register(bus);
		CrossboundNuisanceEntities.REGISTRY.register(bus);`,
   '注册祸害实体']
]);
