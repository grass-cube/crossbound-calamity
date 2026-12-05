const fs = require('fs');
const P = 'src/main/java/net/build/crossbound/init/CrossboundModTabs.java';
let s = fs.readFileSync(P, 'utf8');

// 统一改成 Supplier<Item>，方块用 asItem() 包一层，绕开 RegistryObject<Block> 的泛型
s = s.replace(`	/** 建筑方块家具 */
	public static final RegistryObject<CreativeModeTab> BUILDING_BLOCKS = tab("building_blocks", () -> new ItemStack(CrossboundModBlocks.DESERT_SCURGE_RELIC.get()),
			List.of(CrossboundModBlocks.DESERT_SCURGE_RELIC));`,
`	/** 建筑方块家具 */
	public static final RegistryObject<CreativeModeTab> BUILDING_BLOCKS = tab("building_blocks", () -> new ItemStack(CrossboundModBlocks.DESERT_SCURGE_RELIC.get().asItem()),
			List.of(() -> CrossboundModBlocks.DESERT_SCURGE_RELIC.get().asItem()));`);

s = s.replace(`	private static RegistryObject<CreativeModeTab> tab(String id, Supplier<ItemStack> icon,
			List<RegistryObject<? extends Item>> items) {`,
`	private static RegistryObject<CreativeModeTab> tab(String id, Supplier<ItemStack> icon,
			List<Supplier<Item>> items) {`);

s = s.replace(`					for (RegistryObject<? extends Item> item : items) {
						output.accept(item.get());
					}`,
`					for (Supplier<Item> item : items) {
						output.accept(item.get());
					}`);

// 其余 List.of(...) 里的 RegistryObject<Item> 自动是 Supplier，无需改动
fs.writeFileSync(P, s);
console.log('已改为 Supplier<Item> 形式');
