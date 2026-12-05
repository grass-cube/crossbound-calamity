// 海蛇尾飞行速度再翻倍：追击加速度 0.08 -> 0.16、悬停加速度 0.04 -> 0.08
// drag 保持 0.80（终端速度 = 加速度 / (1 - drag)，只翻加速度，冲撞后的滑行手感不变）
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

const base = 'src/main/java/net/build/crossbound/entity/goal/';

patch(base + 'BrittleStarAttackGoal.java', [
  ['this.minion.addVelocity(delta.normalize().scale(0.08D));', 'this.minion.addVelocity(delta.normalize().scale(0.16D));']
]);

patch(base + 'BrittleStarIdleGoal.java', [
  ['delta.normalize().scale(0.04D * Math.min', 'delta.normalize().scale(0.08D * Math.min']
]);
