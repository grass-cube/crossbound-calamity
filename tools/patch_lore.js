const fs = require('fs');
const p = 'src/main/java/net/build/crossbound/event/LoreDrops.java';
let s = fs.readFileSync(p, 'utf8');
const before = s;

// 1) 补 import
if (!s.includes('import net.build.crossbound.world.LoreKillsData;')) {
  s = s.replace('import net.build.crossbound.init.CrossboundModItems;',
    'import net.build.crossbound.init.CrossboundModItems;\nimport net.build.crossbound.world.LoreKillsData;');
}

// 2) 类注释改成说明用 SavedData
s = s.replace(' * <p>灾厄里 Lore 物品是「每个玩家第一次击败该 Boss 时掉一份」，所以这里按玩家存标记\n * （放在 {@code player.getPersistentData()}，随玩家存档），已有标记就不再掉。</p>',
  ' * <p>灾厄里 Lore 物品是「每个玩家第一次击败该 Boss 时掉一份」，所以这里按玩家存标记。\n' +
  ' * 标记放在世界存档级的 {@link LoreKillsData}（SavedData，写到 &lt;world&gt;/data/），\n' +
  ' * 而不是 {@code player.getPersistentData()} —— 后者实测重启游戏后会丢，导致首次击杀被重新计算。</p>');

// 3) 主体逻辑：PersistentData -> SavedData
const oldBlock = [
  '\t\tString flag = FLAG + id.getPath();',
  '\t\tCompoundTag data = killer.getPersistentData();',
  '\t\tif (data.getBoolean(flag)) {',
  '\t\t\treturn;',
  '\t\t}',
  '\t\tdata.putBoolean(flag, true);'
].join('\n');

const newBlock = [
  '\t\tif (!(dead.level() instanceof net.minecraft.server.level.ServerLevel serverLevel)) {',
  '\t\t\treturn;',
  '\t\t}',
  '\t\tLoreKillsData data = LoreKillsData.get(serverLevel.getServer());',
  '\t\tif (data.has(killer.getUUID(), id.toString())) {',
  '\t\t\treturn;',
  '\t\t}',
  '\t\tdata.mark(killer.getUUID(), id.toString());'
].join('\n');

if (!s.includes(oldBlock)) {
  console.log('MISS old block');
  process.exit(1);
}
s = s.replace(oldBlock, newBlock);

// 4) FLAG 常量与 CompoundTag 导入不再需要
s = s.replace('\tprivate static final String FLAG = "crossbound_lore_";\n\n', '');
s = s.replace('import net.minecraft.nbt.CompoundTag;\n', '');

fs.writeFileSync(p, s);
console.log('patched:', s.includes('LoreKillsData.get'), '| no persistentData:', !s.includes('getPersistentData'), '| changed:', s !== before);
