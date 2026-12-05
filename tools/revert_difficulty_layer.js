const fs = require('fs');

function edit(file, pairs) {
    let s = fs.readFileSync(file, 'utf8');
    for (const [from, to] of pairs) {
        if (!s.includes(from)) throw new Error('pattern missing in ' + file + ':\n' + from);
        s = s.split(from).join(to);
    }
    fs.writeFileSync(file, s);
    console.log('patched', file);
}

// ---------- 1) 删掉难度层两个类 ----------
for (const f of ['src/main/java/net/build/crossbound/compat/CrossboundDifficulty.java',
                 'src/main/java/net/build/crossbound/compat/DifficultyTicker.java']) {
    if (fs.existsSync(f)) { fs.unlinkSync(f); console.log('deleted', f); }
}

// ---------- 2) 荒漠灾虫：恢复三档 ----------
edit('src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java', [
    // 方法组
    ['\t/** 灾厄难度层：见 compat/CrossboundDifficulty（七档，AUTO 跟随 MC 难度） */\n'
     + '\tpublic static double difficultyScale(Difficulty difficulty) {\n'
     + '\t\treturn 1.0D;\n'
     + '\t}\n\n'
     + '\tpublic double baseHealth() {\n'
     + '\t\treturn BASE_HEALTH * net.build.crossbound.compat.CrossboundDifficulty.bossHealth(this.level());\n'
     + '\t}\n\n'
     + '\tpublic double baseAttackDamage() {\n'
     + '\t\treturn BASE_ATTACK * net.build.crossbound.compat.CrossboundDifficulty.bossDamage(this.level());\n'
     + '\t}\n\n'
     + '\tpublic double baseArmor() {\n'
     + '\t\treturn BASE_ARMOR;\n'
     + '\t}\n\n'
     + '\t/** 沙弹伤害 = 头部接触伤害 × 0.5（维基 20 对 40） */\n'
     + '\tpublic double sandBlastDamage() {\n'
     + '\t\treturn Math.round(baseAttackDamage() * 0.5D * 10.0D) / 10.0D;\n'
     + '\t}',

     '\t/** 难度倍率：普通 1.0、困难 1.6（灾厄维基专家 6400/4000 = 1.6） */\n'
     + '\tpublic static double difficultyScale(Difficulty difficulty) {\n'
     + '\t\treturn switch (difficulty) {\n'
     + '\t\t\tcase PEACEFUL, EASY, NORMAL -> 1.0D;\n'
     + '\t\t\tcase HARD -> 1.6D;\n'
     + '\t\t};\n'
     + '\t}\n\n'
     + '\tpublic static double baseHealth(Difficulty difficulty) {\n'
     + '\t\treturn BASE_HEALTH * difficultyScale(difficulty);\n'
     + '\t}\n\n'
     + '\tpublic static double baseAttackDamage(Difficulty difficulty) {\n'
     + '\t\treturn BASE_ATTACK * difficultyScale(difficulty);\n'
     + '\t}\n\n'
     + '\tpublic static double baseArmor(Difficulty difficulty) {\n'
     + '\t\treturn BASE_ARMOR;\n'
     + '\t}\n\n'
     + '\t/** 沙弹伤害 = 头部接触伤害 × 0.5（维基 20 对 40） */\n'
     + '\tpublic static double sandBlastDamage(Difficulty difficulty) {\n'
     + '\t\treturn Math.round(baseAttackDamage(difficulty) * 0.5D * 10.0D) / 10.0D;\n'
     + '\t}'],

    // 缩进被吞的注释头
    ['/** 冲撞倍率：平时 1.5', '\t/** 冲撞倍率：平时 1.5'],

    // segmentCount
    ['\t/** 体节数量：走灾厄难度层（经典 17 / 专家 20 / 复仇 20 / 大师 23 / 死亡 26） */\n'
     + '\tpublic int segmentCount() {\n'
     + '\t\treturn net.build.crossbound.compat.CrossboundDifficulty.segments(this.level());\n'
     + '\t}',

     '\t/** 体节数量：简单 16 / 普通 20 / 困难 24（灾厄原版 16/19/22/25） */\n'
     + '\tpublic int segmentCount() {\n'
     + '\t\treturn switch (this.level().getDifficulty()) {\n'
     + '\t\t\tcase PEACEFUL, EASY -> 17;\n'
     + '\t\t\tcase NORMAL -> 20;\n'
     + '\t\t\tcase HARD -> 23;\n'
     + '\t\t};\n'
     + '\t}'],

    // finalizeSpawn 里补回局部变量
    ['\t\tSpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);\n',
     '\t\tSpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);\n'
     + '\t\tDifficulty gameDifficulty = difficulty.getDifficulty();\n'],

    // 三处调用点补参数
    ['baseHealth() * multiplayerFactor(playerCount)', 'baseHealth(gameDifficulty) * multiplayerFactor(playerCount)'],
    ['baseAttackDamage()', 'baseAttackDamage(gameDifficulty)'],
    ['baseArmor()', 'baseArmor(gameDifficulty)'],

    // 两处沙弹
    ['sandBlastDamage()', 'sandBlastDamage(this.level().getDifficulty())'],

    // 齐射发数：回到原始判据
    ['int base = net.build.crossbound.compat.CrossboundDifficulty.hardTier(this.level()) ? 18 : 12;',
     'int base = this.level().getDifficulty() == Difficulty.HARD ? 18 : 12;']
]);

// ---------- 3) 风暴蚁狮：恢复单倍率 ----------
edit('src/main/java/net/build/crossbound/entity/StormlionEntity.java', [
    ['\t/** 灾厄难度层里「小怪」的倍率（专家翻倍起步，见 CrossboundDifficulty） */\n'
     + '\tpublic double mobHealthScale() {\n'
     + '\t\treturn net.build.crossbound.compat.CrossboundDifficulty.mobHealth(this.level());\n'
     + '\t}\n\n'
     + '\tpublic double mobDamageScale() {\n'
     + '\t\treturn net.build.crossbound.compat.CrossboundDifficulty.mobDamage(this.level());\n'
     + '\t}',

     '\t/**\n'
     + '\t * 难度倍率：普通 1.0、困难 2.0（泰拉专家对敌怪是翻倍）。\n'
     + '\t */\n'
     + '\tpublic static double difficultyScale(net.minecraft.world.Difficulty difficulty) {\n'
     + '\t\tif (difficulty == net.minecraft.world.Difficulty.HARD) return 2.0D;\n'
     + '\t\treturn 1.0D;\n'
     + '\t}'],

    ['\t\tdouble healthScale = mobHealthScale();\n\t\tdouble damageScale = mobDamageScale();\n\t\tdouble health = BASE_HEALTH * healthScale;',
     '\t\tdouble scale = difficultyScale(difficulty.getDifficulty());\n\t\tdouble health = BASE_HEALTH * scale;'],

    ['this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(BASE_ATTACK * damageScale);',
     'this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(BASE_ATTACK * scale);']
]);

// ---------- 4) 另两处 hardTier 回到原始判据 ----------
edit('src/main/java/net/build/crossbound/loot/TreasureBagLoot.java', [
    ['String suffix = net.build.crossbound.compat.CrossboundDifficulty.hardTier(level) ? HARD_SUFFIX : "";',
     'String suffix = level.getDifficulty() == Difficulty.HARD ? HARD_SUFFIX : "";']
]);

edit('src/main/java/net/build/crossbound/procedures/TreasurebagdesertscourgeYouJiKongQiShiShiTiDeWeiZhiProcedure.java', [
    ['if (world instanceof net.minecraft.world.level.Level _lv && net.build.crossbound.compat.CrossboundDifficulty.hardTier(_lv)) {',
     'if (world.getDifficulty() == Difficulty.HARD) {']
]);
