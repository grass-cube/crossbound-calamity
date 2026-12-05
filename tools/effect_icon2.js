// 32x32 效果图 -> 抠掉近黑底 -> 16x16 -> 居中 18x18
const fs=require('fs'), zlib=require('zlib');
const SRC=process.argv[2], DST=process.argv[3];
function readPNG(p){const b=fs.readFileSync(p);let i=8,W=0,H=0,bd=0,ct=0;const idat=[];
  while(i<b.length){const len=b.readUInt32BE(i),t=b.toString('ascii',i+4,i+8),d=b.slice(i+8,i+8+len);
    if(t==='IHDR'){W=d.readUInt32BE(0);H=d.readUInt32BE(4);bd=d[8];ct=d[9];} if(t==='IDAT')idat.push(d); i+=12+len;}
  const raw=zlib.inflateSync(Buffer.concat(idat));
  const ch=ct===6?4:ct===2?3:ct===4?2:1,bpp=(ch*bd)/8,st=W*bpp;
  const img=Buffer.alloc(W*H*bpp);
  for(let y=0;y<H;y++){const ft=raw[y*(st+1)],src=raw.slice(y*(st+1)+1,(y+1)*(st+1)),
    prev=y?img.slice((y-1)*st,y*st):Buffer.alloc(st),cur=img.slice(y*st,(y+1)*st);
    for(let x=0;x<st;x++){const a=x>=bpp?cur[x-bpp]:0,bb=prev[x],c=x>=bpp?prev[x-bpp]:0;let v=src[x];
      if(ft===1)v+=a;else if(ft===2)v+=bb;else if(ft===3)v+=(a+bb)>>1;
      else if(ft===4){const p=a+bb-c,pa=Math.abs(p-a),pb=Math.abs(p-bb),pc=Math.abs(p-c);v+=(pa<=pb&&pa<=pc)?a:(pb<=pc?bb:c);}
      cur[x]=v&255;}}
  const rgba=Buffer.alloc(W*H*4);
  for(let k=0;k<W*H;k++){const s=k*bpp,d=k*4;
    if(ch===4){rgba[d]=img[s];rgba[d+1]=img[s+1];rgba[d+2]=img[s+2];rgba[d+3]=img[s+3];}
    else if(ch===3){rgba[d]=img[s];rgba[d+1]=img[s+1];rgba[d+2]=img[s+2];rgba[d+3]=255;}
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

const im=readPNG(SRC);
// 1) 抠底：按亮度给 alpha（<28 全透明，>90 全不透明），同时把暗像素往亮处提亮
const keyed=Buffer.alloc(im.W*im.H*4);
for(let k=0;k<im.W*im.H;k++){
  const r=im.rgba[k*4],g=im.rgba[k*4+1],b=im.rgba[k*4+2];
  const lum=0.299*r+0.587*g+0.114*b;
  const a=Math.max(0, Math.min(1, (lum-28)/62));
  keyed[k*4]=r; keyed[k*4+1]=g; keyed[k*4+2]=b; keyed[k*4+3]=Math.round(a*255);
}
// 2) 2x2 面积平均（带 alpha 权重）到 16x16
const S=im.W/16, small=Buffer.alloc(16*16*4);
for(let y=0;y<16;y++)for(let x=0;x<16;x++){
  let r=0,g=0,b=0,a=0,n=0;
  for(let dy=0;dy<S;dy++)for(let dx=0;dx<S;dx++){
    const s4=(((y*S+dy)*im.W)+(x*S+dx))*4, al=keyed[s4+3];
    r+=keyed[s4]*al; g+=keyed[s4+1]*al; b+=keyed[s4+2]*al; a+=al; n++;
  }
  const d4=(y*16+x)*4;
  if(a>0){ small[d4]=Math.round(r/a); small[d4+1]=Math.round(g/a); small[d4+2]=Math.round(b/a); }
  small[d4+3]=Math.round(a/n);
}
// 3) 放进 18x18 居中
const N=18, out=Buffer.alloc(N*N*4);
for(let y=0;y<16;y++)for(let x=0;x<16;x++){
  const s4=(y*16+x)*4, d4=((y+1)*N+(x+1))*4;
  out[d4]=small[s4];out[d4+1]=small[s4+1];out[d4+2]=small[s4+2];out[d4+3]=small[s4+3];
}
write(DST,N,N,out);
let a0=0; for(let k=0;k<N*N;k++) if(out[k*4+3]<8) a0++;
console.log('ok, transparent px', a0, '/', N*N);
