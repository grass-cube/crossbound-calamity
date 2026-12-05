const fs = require('fs');
const P = 'src/main/java/net/build/crossbound/init/CrossboundModTabs.java';
const lines = fs.readFileSync(P, 'utf8').split('\n');
const i = lines.findIndex(l => l.includes('BUILDING_BLOCKS = tab("building_blocks"'));
if (i < 0) { console.log('!! 找不到 BUILDING_BLOCKS 行'); process.exit(1); }
console.log('原行:', JSON.stringify(lines[i]), JSON.stringify(lines[i + 1]));
lines[i] = '\tpublic static final RegistryObject<CreativeModeTab> BUILDING_BLOCKS = tab("building_blocks",';
lines[i + 1] = '\t\t\t() -> new ItemStack(CrossboundModBlocks.DESERT_SCOURGE_RELIC.get().asItem()),';
lines.splice(i + 2, 0, '\t\t\tList.of(() -> CrossboundModBlocks.DESERT_SCOURGE_RELIC.get().asItem()));');
fs.writeFileSync(P, lines.join('\n'));
console.log('已替换');
