const fs = require('fs');
function edit(p, pairs) {
  let s = fs.readFileSync(p, 'utf8');
  for (const [a, b] of pairs) {
    if (!s.includes(a)) { console.log('MISS in', p, '->', a.slice(0, 60)); continue; }
    s = s.split(a).join(b);
  }
  fs.writeFileSync(p, s, 'utf8');
  console.log('patched', p);
}

edit('src/main/java/net/build/crossbound/client/renderer/BabyStormlionMinionRenderer.java', [
  ['private static final float SCALE = 0.45F;', 'private static final float SCALE = 0.30F;'],
  ['模型是 31×19×48 单位（≈1.9×1.2×3.0 格），原尺寸太大，这里统一缩到 0.45。',
   '模型是 31×19×48 单位（≈1.9×1.2×3.0 格），原尺寸太大，这里统一缩到 0.30（≈0.6×0.35×0.9 格）。']
]);

edit('src/main/java/net/build/crossbound/entity/BabyStormlionMinion.java', [
  ['import org.confluence.mod.common.summoner.minion.GroundMinion;',
   'import org.confluence.mod.common.summoner.minion.GroundMinion;\nimport org.confluence.mod.common.summoner.minion.MinionSlotType;'],
  ['\t\tthis.setSlotCost(1);', '\t\tthis.setSlotType(MinionSlotType.Minion);\n\t\tthis.setSlotCost(1);'],
  ['\t\t// 模型 31×19×48 单位（≈1.9×1.2×3.0 格），但渲染按 0.45 缩放，碰撞箱按缩放后的体积给\n\t\treturn new AABB(-0.45D, 0.0D, -0.7D, 0.45D, 0.55D, 0.7D);',
   '\t\t// 模型 31×19×48 单位（≈1.9×1.2×3.0 格），渲染按 0.30 缩放，碰撞箱按缩放后的体积给\n\t\treturn new AABB(-0.3D, 0.0D, -0.45D, 0.3D, 0.38D, 0.45D);']
]);

edit('src/main/java/net/build/crossbound/item/StormjawStaffItem.java', [
  ['import net.minecraft.sounds.SoundEvents;\n', ''],
  ['\t\t\t\t() -> SoundEvents.SAND_BREAK,', '\t\t\t\t() -> net.build.crossbound.init.CrossboundModSounds.STORMLION_DEATH.get(),']
]);
