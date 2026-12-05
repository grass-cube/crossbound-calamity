const fs = require('fs');
const P = 'src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java';
let s = fs.readFileSync(P, 'utf8');
const from = `		for (DesertScourgeBodyEntity body : this.bodySegments) {
			body.dieLikeVanilla();
		}`;
const to = `		for (DesertScourgeBodyEntity body : this.bodySegments) {
			// 头部一死，体节立刻隐身（否则死亡动画会让二十多节在原地残留一会儿）。
			// 同时 dieLikeVanilla() 会把 head 置空，体节 tick 里那段接触伤害随即不再执行。
			body.setInvisible(true);
			body.dieLikeVanilla();
		}`;
if (!s.includes(from)) { console.log('!! 未匹配'); process.exit(1); }
s = s.replace(from, to);
fs.writeFileSync(P, s);
console.log('已在 die() 里加 setInvisible(true)');
