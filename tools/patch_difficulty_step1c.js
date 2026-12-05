const fs = require('fs');

const p1 = 'src/main/java/net/build/crossbound/compat/CrossboundDifficulty.java';
let s = fs.readFileSync(p1, 'utf8');

if (!s.includes('public static boolean hardTier')) {
    const anchor = '    // ---- 配置读写';
    if (!s.includes(anchor)) throw new Error('anchor missing');
    const block = [
        '    /**',
        '     * 「高难档」判据：原来代码里写 {@code level.getDifficulty() == HARD}，',
        '     * 现在统一走难度层——复仇及以上算高难（大师/死亡/传奇/恶意自然也算）。',
        '     */',
        '    public static boolean hardTier(Level level) {',
        '        Mode m = mode(level);',
        '        return m == Mode.REVENGEANCE || m == Mode.MASTER || m == Mode.DEATH',
        '                || m == Mode.LEGENDARY || m == Mode.MALICE;',
        '    }',
        '',
        '    // ---- 配置读写'
    ].join('\n');
    s = s.replace(anchor, block);
    fs.writeFileSync(p1, s);
    console.log('added hardTier');
} else {
    console.log('hardTier already exists');
}

const edits = [
    ['src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java',
        'int base = this.level().getDifficulty() == Difficulty.HARD ? 18 : 12;',
        'int base = net.build.crossbound.compat.CrossboundDifficulty.hardTier(this.level()) ? 18 : 12;'],
    ['src/main/java/net/build/crossbound/loot/TreasureBagLoot.java',
        'String suffix = level.getDifficulty() == Difficulty.HARD ? HARD_SUFFIX : "";',
        'String suffix = net.build.crossbound.compat.CrossboundDifficulty.hardTier(level) ? HARD_SUFFIX : "";'],
    ['src/main/java/net/build/crossbound/procedures/TreasurebagdesertscourgeYouJiKongQiShiShiTiDeWeiZhiProcedure.java',
        'if (world.getDifficulty() == Difficulty.HARD) {',
        'if (net.build.crossbound.compat.CrossboundDifficulty.hardTier(world)) {']
];

for (const [file, from, to] of edits) {
    let t = fs.readFileSync(file, 'utf8');
    if (!t.includes(from)) {
        console.log('SKIP (pattern missing):', file);
        continue;
    }
    t = t.replace(from, to);
    fs.writeFileSync(file, t);
    console.log('patched', file);
}
