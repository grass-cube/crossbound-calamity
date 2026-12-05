const fs = require('fs');
const files = [
  'src/main/java/net/build/crossbound/compat/ConfluenceRainbow.java',
  'src/main/java/net/build/crossbound/client/RainbowTooltip.java',
  'src/main/java/net/build/crossbound/event/LoreDrops.java',
];
for (const f of files) {
  let s = fs.readFileSync(f, 'utf8');
  // 只剩 import 一行在引用 → 删掉该 import
  const uses = s.split('\n').filter(l => l.includes('ModList') && !l.trim().startsWith('import'));
  if (uses.length === 0) {
    s = s.replace(/^import net\.minecraftforge\.fml\.ModList;\r?\n/m, '');
    fs.writeFileSync(f, s);
    console.log('清理 import:', f);
  } else {
    console.log('仍在使用，保留:', f, uses.length);
  }
}
