const fs = require('fs');
const P = 'src/main/resources/META-INF/mods.toml';
let s = fs.readFileSync(P, 'utf8');
const eol = s.includes('\r\n') ? '\r\n' : '\n';
console.log('换行符:', eol === '\r\n' ? 'CRLF' : 'LF');

// 1) 汇流收紧版本
s = s.replace(/\[\[dependencies\.crossbound\]\]\s*\r?\n\s*modId="confluence"\s*\r?\n\s*mandatory=true\s*\r?\n\s*versionRange="\[0,\)"/,
  `[[dependencies.crossbound]]${eol}    modId="confluence"${eol}    mandatory=true${eol}    versionRange="[1.2.11,)"`);

// 2) 删掉重复块（curios_api 不存在；geckolib 已有 mandatory=true）
const dup = new RegExp(
  String.raw`\[\[dependencies\.crossbound\]\]\s*\r?\n\s*modId="curios_api"[\s\S]*?side="BOTH"\s*\r?\n` +
  String.raw`\[\[dependencies\.crossbound\]\]\s*\r?\n\s*modId="geckolib"\s*\r?\n\s*mandatory=false[\s\S]*?side="BOTH"\s*\r?\n`
);
const before = s.length;
s = s.replace(dup, '');
console.log('删除重复块字节:', before - s.length);

fs.writeFileSync(P, s);
