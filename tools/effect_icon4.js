// 18x18 效果图标：只把「与边缘连通的近黑区域」抠成透明（洪水填充），保留图形内部的深色描边
const fs=require('fs'), zlib=require('zlib');
const SRC=process.argv[2], DST=process.argv[3];
function readPNG(p){const b=fs.readFileSync(p);let i=8,W=0,H=0,bd=0,ct=0;const idat=[];
  while(i<b.length){const len=b.readUInt32BE(i),t=b.toString('ascii',i+4,i+8),d=b.slice(i+8,i+8+len);
    if(t==='IHDR'){W=d.readUInt32BE(0);H=d.readUInt32BE(4);bd=d[8];ct=d[9];} if(t==='IDAT')idat.push(d); i+=12+len;}
  const raw=zlib.inflateSync(Buffer.concat(idat));
  const bpp=(ct===6?4:ct===2?3:ct===4?2:1)*(bd/8), st=W*bpp;
  const img=Buffer.alloc(W*H*bpp);
  for(let y=0;y<H;y++){const ft=raw[y*(st+1)],src=raw.slice(y*(st+1)+1,(y+1)*(st+1)),
    prev=y?img.slice((y-1)*st,y*st):Buffer.alloc(st),cur=img.slice(y*st,(y+1)*st);
    for(let x=0;x<st;x++){const a=x>=bpp?cur[x-bpp]:0,bb=prev[x],c=x>=bpp?prev[x-bpp]:0;let v=src[x];
      if(ft===1)v+=a;else if(ft===2)v+=bb;else if(ft===3)v+=(a+bb)>>1;
      else if(ft===4){const p=a+bb-c,pa=Math.abs(p-a),pb=Math.abs(p-bb),pc=Math.abs(p-c);v+=(pa<=pb&&pa<=pc)?a:(pb<=pc?bb:c);}
      cur[x]=v&255;}}
  const rgba=Buffer.alloc(W*H*4);
  for(let k=0;k<W*H;k++){const s=k*bpp,d=k*4;
    if(bpp===4){rgba[d]=img[s];rgba[d+1]=img[s+1];rgba[d+2]=img[s+2];rgba[d+3]=img[s+3];}
    else if(bpp===3){rgba[d]=img[s];rgba[d+1]=img[s+1];rgba[d+2]=img[s+2];rgba[d+3]=255;}
    else {rgba[d]=rgba[d+1]=rgba[d+2]=img[s];rgba[d+3]=img[s+1];}}
  return {W,H,rgba};
}
function chunk(t,b2){const l=Buffer.alloc(4);l.writeUInt32BE(b2.length);const ty=Buffer.from(t,'ascii');
  let c=~0;for(const x of Buffer.concat([ty,b2])){c^=x;for(let k=0;k<8;k++)c=(c>>>1)^(0xEDB88320&-(c&1));}
  const cr=Buffer.alloc(4);cr.writeUInt32BE((~c)>>>0);return Buffer.concat([l,ty,b2,cr]);}
function write(p,W,H,rgba){const raw=Buffer.alloc((W*4+1)*H);
  for(let y=0;y<H;y++){raw[y*(W*4+1)]=0;rgba.copy(raw,y*(W*4+1)+1,y*W*4,(y+1)*W*4);}
  const ih=Buffer.alloc(13);ih.writeUInt32BE(W,0);ih.writeUInt32BE(H,4);ih[8]=8;ih[9]=6;
  fs.writeFileSync(p,Buffer.concat([Buffer.from([137,80,78,71,13,10,26,10]),chunk('IHDR',ih),chunk('IDAT',zlib.deflateSync(raw,{level:9})),chunk('IEND',Buffer.alloc(0))]));}

const im=readPNG(SRC), W=im.W, H=im.H;
const lum=k=>0.299*im.rgba[k*4]+0.587*im.rgba[k*4+1]+0.114*im.rgba[k*4+2];
const BG=60;                       // 低于此亮度视为「可能背景」
const seen=new Uint8Array(W*H);
const q=[];
const push=(x,y)=>{const k=y*W+x; if(!seen[k]){seen[k]=1; q.push(k);} };
for(let x=0;x<W;x++){ if(lum(x)<BG) push(x,0); if(lum((H-1)*W+x)<BG) push(x,H-1); }
for(let y=0;y<H;y++){ if(lum(y*W)<BG) push(0,y); if(lum(y*W+W-1)<BG) push(W-1,y); }
while(q.length){
  const k=q.pop(); const x=k%W, y=(k-x)/W;
  const nb=[[x-1,y],[x+1,y],[x,y-1],[x,y+1]];
  for(const [nx,ny] of nb){ if(nx<0||ny<0||nx>=W||ny>=H) continue; const nk=ny*W+nx;
    if(seen[nk]) continue; if(lum(nk)<BG){ seen[nk]=1; q.push(nk); } }
}
let cleared=0;
const out=Buffer.from(im.rgba);
for(let k=0;k<W*H;k++){ if(seen[k]){ out[k*4+3]=0; cleared++; } }
write(DST,W,H,out);
console.log('flood-filled background px:', cleared, '/', W*H);
