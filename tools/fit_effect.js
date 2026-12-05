const fs=require('fs'), zlib=require('zlib');
const SRC=process.argv[2], DST=process.argv[3], N=parseInt(process.argv[4]||'18',10);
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
function bbox(im){let x0=im.W,y0=im.H,x1=-1,y1=-1;
  for(let y=0;y<im.H;y++)for(let x=0;x<im.W;x++) if(im.rgba[(y*im.W+x)*4+3]>8){if(x<x0)x0=x;if(x>x1)x1=x;if(y<y0)y0=y;if(y>y1)y1=y;}
  return {x0,y0,w:x1-x0+1,h:y1-y0+1};}
const im=readPNG(SRC), bb=bbox(im);
const s=Math.min(N/bb.w, N/bb.h);
const w=Math.max(1,Math.round(bb.w*s)), h=Math.max(1,Math.round(bb.h*s));
const ox=Math.floor((N-w)/2), oy=Math.floor((N-h)/2);
const out=Buffer.alloc(N*N*4);
for(let y=0;y<h;y++)for(let x=0;x<w;x++){
  const sx=bb.x0+Math.min(bb.w-1,Math.floor(x/s)), sy=bb.y0+Math.min(bb.h-1,Math.floor(y/s));
  const s4=(sy*im.W+sx)*4, d4=((oy+y)*N+(ox+x))*4;
  out[d4]=im.rgba[s4];out[d4+1]=im.rgba[s4+1];out[d4+2]=im.rgba[s4+2];out[d4+3]=im.rgba[s4+3];
}
write(DST,N,N,out);
console.log(DST,'src',im.W+'x'+im.H,'bbox',bb.w+'x'+bb.h,'-> '+w+'x'+h,'at',ox+','+oy,'canvas '+N);
