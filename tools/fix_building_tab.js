const fs = require('fs');
const P = 'src/main/java/net/build/crossbound/init/CrossboundModTabs.java';
let s = fs.readFileSync(P, 'utf8');
const from = `	public static final RegistryObject<CreativeModeTab> BUILDING_BLOCKS = tab("building_blocks", () -> new ItemStack(CrossboundModBlocks.DESERT_SCOURGE_RELIC.get()),
			List.of(CrossboundModBlocks.DESERT_SCOURGE_RELIC));`;
const to = `	public static final RegistryObject<CreativeModeTab> BUILDING_BLOCKS = tab("building_blocks",
			() -> new ItemStack(CrossboundModBlocks.DESERT_SCOURGE_RELIC.get().asItem()),
			List.of(() -> CrossboundModBlocks.DESERT_SCOURGE_RELIC.get().asItem()));`;
if (!s.includes(from)) { console.log('!! 未匹配'); process.exit(1); }
fs.writeFileSync(P, s.replace(from, to));
console.log('建筑分页已支持方块物品');
