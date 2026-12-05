const fs=require('fs');
const edits=[
 ['src/main/java/net/build/crossbound/item/DesertmedallionItem.java',
  '.stacksTo(64).rarity(Rarity.RARE)',
  '.stacksTo(64)'],
 ['src/main/java/net/build/crossbound/item/OceanCrestItem.java',
  '.stacksTo(1).rarity(Rarity.COMMON)',
  '.stacksTo(1)'],
 ['src/main/java/net/build/crossbound/item/TreasurebagdesertscourgeItem.java',
  '.stacksTo(64).rarity(Rarity.RARE).fireResistant()',
  '.stacksTo(64)'],
];
for(const [p,a,b] of edits){
  let s=fs.readFileSync(p,'utf8');
  if(!s.includes(a)){ console.log('MISS', p, a); continue; }
  s=s.replace(a,b);
  if(!s.includes('Rarity.')) s=s.replace(/^import net\.minecraft\.world\.item\.Rarity;\r?\n/m,'');
  fs.writeFileSync(p,s);
  console.log('OK', p, 'vanilla rarity left:', s.includes('Rarity.'));
}
