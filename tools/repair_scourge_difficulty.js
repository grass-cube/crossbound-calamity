const fs = require('fs');
const p = 'src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java';
let s = fs.readFileSync(p, 'utf8');

// --- 0) 先确认损坏点还在 ---
if (!s.includes('undefined：平时 1.5')) throw new Error('unexpected: charge comment not damaged?');

// --- 1) 在 BASE_ARMOR 之后补回被那次错误命令吞掉的难度方法 ---
const anchor = '\tpublic static final double BASE_ARMOR = 2.0D;\n';
if (!s.includes(anchor)) throw new Error('BASE_ARMOR anchor missing');
const methods = [
    '',
    '\t/** 灾厄难度层：见 compat/CrossboundDifficulty（七档，AUTO 跟随 MC 难度） */',
    '\tpublic static double difficultyScale(Difficulty difficulty) {',
    '\t\treturn 1.0D;',
    '\t}',
    '',
    '\tpublic double baseHealth() {',
    '\t\treturn BASE_HEALTH * net.build.crossbound.compat.CrossboundDifficulty.bossHealth(this.level());',
    '\t}',
    '',
    '\tpublic double baseAttackDamage() {',
    '\t\treturn BASE_ATTACK * net.build.crossbound.compat.CrossboundDifficulty.bossDamage(this.level());',
    '\t}',
    '',
    '\tpublic double baseArmor() {',
    '\t\treturn BASE_ARMOR;',
    '\t}',
    '',
    '\t/** 沙弹伤害 = 头部接触伤害 × 0.5（维基 20 对 40） */',
    '\tpublic double sandBlastDamage() {',
    '\t\treturn Math.round(baseAttackDamage() * 0.5D * 10.0D) / 10.0D;',
    '\t}',
    ''
].join('\n');
s = s.replace(anchor, anchor + methods);

// --- 2) 修复被吞掉的注释头 ---
s = s.replace('undefined：平时 1.5', '/** 冲撞倍率：平时 1.5');

// --- 3) 修复 segmentCount ---
const segBroken = '\t/** 体节数量：简单 16 / 普通 20 / 困难 24（灾厄原版 16/19/22/25） */\nundefined\n';
if (!s.includes(segBroken)) throw new Error('segmentCount damage pattern missing');
s = s.replace(segBroken,
    '\t/** 体节数量：走灾厄难度层（经典 17 / 专家 20 / 复仇 20 / 大师 23 / 死亡 26） */\n'
    + '\tpublic int segmentCount() {\n'
    + '\t\treturn net.build.crossbound.compat.CrossboundDifficulty.segments(this.level());\n'
    + '\t}\n');

// --- 4) 调用点去掉参数 ---
s = s.split('baseHealth(gameDifficulty)').join('baseHealth()');
s = s.split('baseAttackDamage(gameDifficulty)').join('baseAttackDamage()');
s = s.split('baseArmor(gameDifficulty)').join('baseArmor()');
s = s.split('sandBlastDamage(this.level().getDifficulty())').join('sandBlastDamage()');

// --- 5) 删掉不再使用的局部变量 ---
s = s.split('\t\tDifficulty gameDifficulty = difficulty.getDifficulty();\n').join('');

if (s.includes('undefined')) throw new Error('still has undefined token');
fs.writeFileSync(p, s);
console.log('repaired', p);
