const fs = require('fs');
const P = 'src/main/resources/META-INF/mods.toml';
let s = fs.readFileSync(P, 'utf8');

// 1) 汇流来世收紧到 1.20.1 的 1.2.11+（我们对着 1.2.11/1.2.12 验过）
s = s.replace(`[[dependencies.crossbound]]
    modId="confluence"
    mandatory=true
    versionRange="[0,)"`,
`[[dependencies.crossbound]]
    modId="confluence"
    mandatory=true
    versionRange="[1.2.11,)"`);

// 2) 删掉与上面冲突的重复块（curios_api 这个 mod 根本不存在；geckolib 已有 mandatory=true 的那条）
s = s.replace(`[[dependencies.crossbound]]
    modId="curios_api"
    mandatory=false
    versionRange="[0,)"
    ordering="NONE"
    side="BOTH"
[[dependencies.crossbound]]
    modId="geckolib"
    mandatory=false
    versionRange="[0,)"
    ordering="NONE"
    side="BOTH"
`, '');

fs.writeFileSync(P, s);
console.log('mods.toml 已清理');
