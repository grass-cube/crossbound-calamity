const fs = require('fs');
const P = 'src/main/java/net/build/crossbound/client/renderer/DesertScourgeRelicRenderer.java';
const lines = fs.readFileSync(P, 'utf8').split('\n');

// 找到 spawnFallbackSparks 的 javadoc 起始行，连同方法一起删到文件末尾前
const start = lines.findIndex(l => l.includes('没有 ParticleStorm 时的兜底'));
if (start < 0) { console.log('!! 没找到兜底方法起始'); process.exit(1); }
const keep = lines.slice(0, start);          // 去掉方法前的空行也一并处理
while (keep.length && keep[keep.length - 1].trim() === '') keep.pop();
keep.push('}');
let s = keep.join('\n') + '\n';

// 去掉 isLoaded 常量与不再使用的 import
s = s.replace('\tprivate static final boolean HAS_PARTICLESTORM = ModList.get().isLoaded("particlestorm");\n', '');
s = s.replace('import net.minecraftforge.fml.ModList;\n', '');
s = s.replace('import net.minecraft.core.particles.ParticleTypes;\n', '');
s = s.replace('import net.minecraft.util.RandomSource;\n', '');
s = s.replace('import net.minecraft.world.level.Level;\n', '');
// 类注释里那段「没装 ParticleStorm 的近似替代」也改掉
s = s.replace(` * 粒子：动画里带 {@code particle_effects}（crossbound:relic_spark），只要装了 ParticleStorm
 * 就会由它接管（它的 mixin 直接拦 GeckoLib 的粒子关键帧），和汇流的效果一模一样。
 * 没装 ParticleStorm 时用原版粒子做个近似替代，免得完全没效果。`,
` * 粒子：动画里带 {@code particle_effects}（crossbound:relic_spark），由《汇流来世》自带的
 * ParticleStorm 接管（它的 mixin 直接拦 GeckoLib 的粒子关键帧），与汇流圣物完全一致。`);

fs.writeFileSync(P, s);
console.log('已删除 spawnFallbackSparks 与相关 import；剩余行数', s.split('\n').length);
