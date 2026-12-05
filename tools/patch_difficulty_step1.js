const fs = require('fs');

const p = 'src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java';
let s = fs.readFileSync(p, 'utf8');
const before = s;

// 1) 旧的 difficultyScale / baseHealth(Difficulty) 三件套 → 新的难度层
const startIdx = s.indexOf('\t/** 难度倍率：');
const endIdx = s.indexOf('\t/** 冲撞倍率：');
if (startIdx < 0 || endIdx < 0) throw new Error('difficulty block not found');
const replacement = [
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
    '',
    ''
].join('\n');
s = s.slice(0, startIdx) + replacement + s.slice(endIdx);

// 2) 调用点去掉参数
s = s.split('baseHealth(gameDifficulty)').join('baseHealth()');
s = s.split('baseAttackDamage(gameDifficulty)').join('baseAttackDamage()');
s = s.split('baseArmor(gameDifficulty)').join('baseArmor()');
s = s.split('sandBlastDamage(this.level().getDifficulty())').join('sandBlastDamage()');

// 3) 体节数走难度层
const segStart = s.indexOf('\tpublic int segmentCount() {');
if (segStart < 0) throw new Error('segmentCount not found');
const segEnd = s.indexOf('\n\t}', segStart);
s = s.slice(0, segStart)
    + '\tpublic int segmentCount() {\n\t\treturn net.build.crossbound.compat.CrossboundDifficulty.segments(this.level());'
    + s.slice(segEnd);

// 4) 删掉不再使用的局部变量
s = s.split('\t\tDifficulty gameDifficulty = difficulty.getDifficulty();\n').join('');

if (s === before) throw new Error('nothing changed');
fs.writeFileSync(p, s);
console.log('patched', p);
