const fs = require('fs');
const files = [
  ['src/main/resources/assets/crossbound/lang/zh_cn.json', {
    'item.crossbound.stormjaw_staff.desc': '右键召唤幼年风暴蚁狮为你作战，按住 Shift 右键召回',
    'message.crossbound.stormjaw_full': '召唤位已满，按住 Shift 右键可召回'
  }],
  ['src/main/resources/assets/crossbound/lang/en_us.json', {
    'item.crossbound.stormjaw_staff.desc': 'Right-click to summon a Baby Stormlion. Hold Shift and right-click to dismiss.',
    'message.crossbound.stormjaw_full': 'No minion slots left. Hold Shift and right-click to dismiss.'
  }]
];
for (const [file, table] of files) {
  const json = JSON.parse(fs.readFileSync(file, 'utf8'));
  for (const [k, v] of Object.entries(table)) json[k] = v;
  fs.writeFileSync(file, JSON.stringify(json, null, 2) + '\n', 'utf8');
  console.log(file, 'ok');
}
