const fs = require('fs');
const P = 'src/main/java/net/build/crossbound/ParticleStormBootstrap.java';
let s = fs.readFileSync(P, 'utf8');
const from = `		if (!ModList.get().isLoaded("particlestorm"))
			return;
`;
if (!s.includes(from)) { console.log('!! 未匹配'); process.exit(1); }
s = s.replace(from, '');
s = s.replace(/^import net\.minecraftforge\.fml\.ModList;\r?\n/m, '');
// 类注释里补一句为什么可以直接反射
s = s.replace(' * 通过反射操作，避免对 ParticleStorm 产生编译期依赖（它被打包在《汇流来世》里）。',
              ' * ParticleStorm 由《汇流来世》以 jarjar 形式内置（本模组把它当前置），这里仍然用反射，\n * 是因为它的类不在我们的 compileOnly 依赖里、签名也可能随版本变动；反射失败只丢日志不影响启动。');
fs.writeFileSync(P, s);
console.log('已去掉 particlestorm 的 isLoaded 守卫');
