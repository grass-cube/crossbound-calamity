const fs=require('fs');
const p='src/main/java/net/build/crossbound/procedures/TreasurebagdesertscourgeYouJiKongQiShiShiTiDeWeiZhiProcedure.java';
let s=fs.readFileSync(p,'utf8');
const from='if (net.build.crossbound.compat.CrossboundDifficulty.hardTier(world)) {';
const to='if (world instanceof net.minecraft.world.level.Level _lv && net.build.crossbound.compat.CrossboundDifficulty.hardTier(_lv)) {';
if(!s.includes(from)) throw new Error('pattern missing');
fs.writeFileSync(p, s.replace(from,to));
console.log('fixed');
