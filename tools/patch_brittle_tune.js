// 海蛇尾数值微调：冲撞速度 ×2、追击加速度 ×2、悬停加速度 ×2、再生时间减半
const fs = require('fs');

function patch(file, pairs) {
  let s = fs.readFileSync(file, 'utf8');
  for (const [from, to] of pairs) {
    if (!s.includes(from)) {
      console.log('MISS  ' + file + ' :: ' + from);
      continue;
    }
    s = s.split(from).join(to);
    console.log('OK    ' + file + ' :: ' + from + ' -> ' + to);
  }
  fs.writeFileSync(file, s);
}

const base = 'src/main/java/net/build/crossbound/entity/';

// 再生时间 40 -> 20
patch(base + 'BrittleStarMinion.java', [
  ['public static final int REGEN_TICKS = 40;', 'public static final int REGEN_TICKS = 20;']
]);

// 冲撞速度 0.8 -> 1.6；追击加速度 0.04 -> 0.08
patch(base + 'goal/BrittleStarAttackGoal.java', [
  ['delta.normalize()).scale(0.8D)', 'delta.normalize()).scale(1.6D)'],
  ['this.minion.addVelocity(delta.normalize().scale(0.04D));', 'this.minion.addVelocity(delta.normalize().scale(0.08D));'],
  ['速度爆发（0.8/tick）', '速度爆发（1.6/tick）']
]);

// 悬停加速度 0.02 -> 0.04
patch(base + 'goal/BrittleStarIdleGoal.java', [
  ['delta.normalize().scale(0.02D * Math.min', 'delta.normalize().scale(0.04D * Math.min']
]);
