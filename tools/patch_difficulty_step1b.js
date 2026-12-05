const fs = require('fs');

// ---- 1) 风暴蚁狮：改成走灾难难度层 ----
const p = 'src/main/java/net/build/crossbound/entity/StormlionEntity.java';
let s = fs.readFileSync(p, 'utf8');

const oldScale = [
    '\t/**',
    '\t * 难度倍率：普通 1.0、困难 2.0（泰拉专家对敌怪是翻倍）。',
    '\t */',
    '\tpublic static double difficultyScale(net.minecraft.world.Difficulty difficulty) {',
    '\t\tif (difficulty == net.minecraft.world.Difficulty.HARD) return 2.0D;',
    '\t\treturn 1.0D;',
    '\t}'
].join('\n');

if (!s.includes(oldScale)) throw new Error('stormlion difficultyScale block not found');

s = s.replace(oldScale, [
    '\t/** 灾厄难度层里「小怪」的倍率（专家翻倍起步，见 CrossboundDifficulty） */',
    '\tpublic double mobHealthScale() {',
    '\t\treturn net.build.crossbound.compat.CrossboundDifficulty.mobHealth(this.level());',
    '\t}',
    '',
    '\tpublic double mobDamageScale() {',
    '\t\treturn net.build.crossbound.compat.CrossboundDifficulty.mobDamage(this.level());',
    '\t}'
].join('\n'));

// finalizeSpawn 里原来用单个 scale 同时缩放血和攻，拆成两个
s = s.split('\t\tdouble scale = difficultyScale(difficulty.getDifficulty());').join(
    '\t\tdouble healthScale = mobHealthScale();\n\t\tdouble damageScale = mobDamageScale();');
s = s.split('double health = BASE_HEALTH * scale;').join('double health = BASE_HEALTH * healthScale;');
s = s.split('this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(BASE_ATTACK * scale);').join(
    'this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(BASE_ATTACK * damageScale);');

if (s.includes('difficultyScale(difficulty.getDifficulty())')) throw new Error('stormlion call site left');
fs.writeFileSync(p, s);
console.log('patched', p);

// ---- 2) 难度配置的定时重载（服务端 tick） ----
const ticker = [
    'package net.build.crossbound.compat;',
    '',
    'import net.minecraftforge.event.TickEvent;',
    'import net.minecraftforge.eventbus.api.SubscribeEvent;',
    'import net.minecraftforge.fml.common.Mod;',
    '',
    '/** 每 5 秒看一次 config/crossbound-difficulty.json 是否被改过。 */',
    '@Mod.EventBusSubscriber(modid = "crossbound", bus = Mod.EventBusSubscriber.Bus.FORGE)',
    'public final class DifficultyTicker {',
    '',
    '    private DifficultyTicker() {',
    '    }',
    '',
    '    @SubscribeEvent',
    '    public static void onServerTick(TickEvent.ServerTickEvent event) {',
    '        if (event.phase != TickEvent.Phase.END) {',
    '            return;',
    '        }',
    '        CrossboundDifficulty.tick();',
    '    }',
    '}',
    ''
].join('\n');
fs.writeFileSync('src/main/java/net/build/crossbound/compat/DifficultyTicker.java', ticker);
console.log('created DifficultyTicker');
