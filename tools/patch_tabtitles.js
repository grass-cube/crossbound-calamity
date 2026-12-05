const fs = require('fs');
const files = [
  'src/main/resources/assets/crossbound/lang/zh_cn.json',
  'src/main/resources/assets/crossbound/lang/en_us.json',
];
for (const f of files) {
  const j = JSON.parse(fs.readFileSync(f, 'utf8'));
  let n = 0;
  for (const k of Object.keys(j)) {
    if (!k.startsWith('creativetab.crossbound.')) continue;
    const v = j[k];
    // 汇流的写法是「汇流来世 | 盔甲」——分页名两侧各一个空格；我们原来没有空格，
    // 竖线的字身留白让它在中文之间看起来像两个空格。
    if (v.includes('|') && !v.includes(' | ')) {
      j[k] = v.replace('|', ' | ');
      n++;
    }
  }
  fs.writeFileSync(f, JSON.stringify(j, null, 2) + '\n');
  console.log(f, 'updated', n);
}
