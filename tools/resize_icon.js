const fs=require('fs'), zlib=require('zlib');

function readPNG(p){
  const b=fs.readFileSync(p);
  let i=8, W=0,H=0, bd=0, ct=0; const idat=[];
  while(i<b.length){
    const len=b.readUInt32BE(i); const type=b.toString('ascii',i+4,i+8); const data=b.slice(i+8,i+8+len);
    if(type==='IHDR'){W=data.readUInt32BE(0);H=data.readUInt32BE(4);bd=data[8];ct=data[9];}
    if(type==='IDAT') idat.push(data);
    i+=12+len;
  }
  const raw=zlib.inflateSync(Buffer.concat(idat));
  const ch = ct===6?4:ct===2?3:ct===4?2:1;
  const bpp=(ch*bd)/8, stride=W*bpp;
  const img=Buffer.alloc(W*H*bpp);
  for(let y=0;y<H;y++){
    const ft=raw[y*(stride+1)]; const src=raw.slice(y*(stride+1)+1,(y+1)*(stride+1));
    const prev = y>0? img.slice((y-1)*stride, y*stride) : Buffer.alloc(stride);
    const cur = img.slice(y*stride,(y+1)*stride);
    for(let x=0;x<stride;x++){
      const a = x>=bpp? cur[x-bpp]:0, b2=prev[x], c = x>=bpp? prev[x-bpp]:0;
      let v=src[x];
      if(ft===1) v+=a; else if(ft===2) v+=b2; else if(ft===3) v+=(a+b2)>>1;
      else if(ft===4){ const p=a+b2-c, pa=Math.abs(p-a), pb=Math.abs(p-b2), pc=Math.abs(p-c); v += (pa<=pb&&pa<=pc)?a:(pb<=pc?b2:c); }
      cur[x]=v&255;
    }
  }
  const rgba=Buffer.alloc(W*H*4);
  for(let i2=0;i2<W*H;i2++){
    const s=i2*bpp, d=i2*4;
    if(ch===4){rgba[d]=img[s];rgba[d+1]=img[s+1];rgba[d+2]=img[s+2];rgba[d+3]=img[s+3];}
    else if(ch===3){rgba[d]=img[s];rgba[d+1]=img[s+1];rgba[d+2]=img[s+2];rgba[d+3]=255;}
    else if(ch===2){rgba[d]=rgba[d+1]=rgba[d+2]=img[s];rgba[d+3]=img[s+1];}
  }
  return {W,H,rgba};
}

function chunk(type, body){
  const len=Buffer.alloc(4); len.writeUInt32BE(body.length);
  const t=Buffer.from(type,'ascii');
  let c=~0; for(const b of Buffer.concat([t,body])){ c^=b; for(let k=0;k<8;k++) c=(c>>>1)^(0xEDB88320&-(c&1)); }
  const crc=Buffer.alloc(4); crc.writeUInt32BE((~c)>>>0);
  return Buffer.concat([len,t,body,crc]);
}
function writePNG(p, W, H, rgba){
  const raw=Buffer.alloc((W*4+1)*H);
  for(let y=0;y<H;y++){ raw[y*(W*4+1)]=0; rgba.copy(raw, y*(W*4+1)+1, y*W*4, (y+1)*W*4); }
  const ihdr=Buffer.alloc(13); ihdr.writeUInt32BE(W,0); ihdr.writeUInt32BE(H,4); ihdr[8]=8; ihdr[9]=6;
  fs.writeFileSync(p, Buffer.concat([Buffer.from([137,80,78,71,13,10,26,10]), chunk('IHDR',ihdr), chunk('IDAT', zlib.deflateSync(raw,{level:9})), chunk('IEND', Buffer.alloc(0))]));
}

// bbox of alpha
function bbox(im){
  let x0=im.W,y0=im.H,x1=-1,y1=-1;
  for(let y=0;y<im.H;y++)for(let x=0;x<im.W;x++){
    if(im.rgba[(y*im.W+x)*4+3]>8){ if(x<x0)x0=x; if(x>x1)x1=x; if(y<y0)y0=y; if(y>y1)y1=y; }
  }
  return {x0,y0,x1,y1,w:x1-x0+1,h:y1-y0+1};
}

// aspect-fit into 16x16, nearest, centered, no clipping
function fit(srcPath, dstPath){
  const im=readPNG(srcPath);
  const bb=bbox(im);
  const s=Math.min(16/bb.w, 16/bb.h);
  const w=Math.max(1,Math.round(bb.w*s)), h=Math.max(1,Math.round(bb.h*s));
  const ox=Math.floor((16-w)/2), oy=Math.floor((16-h)/2);
  const out=Buffer.alloc(16*16*4);
  for(let y=0;y<h;y++)for(let x=0;x<w;x++){
    const sx=bb.x0+Math.min(bb.w-1, Math.floor(x/s));
    const sy=bb.y0+Math.min(bb.h-1, Math.floor(y/s));
    const s4=(sy*im.W+sx)*4, d4=((oy+y)*16+(ox+x))*4;
    out[d4]=im.rgba[s4]; out[d4+1]=im.rgba[s4+1]; out[d4+2]=im.rgba[s4+2]; out[d4+3]=im.rgba[s4+3];
  }
  writePNG(dstPath, 16, 16, out);
  console.log(dstPath, 'src', im.W+'x'+im.H, 'bbox', bb.w+'x'+bb.h, '->', w+'x'+h, 'at', ox+','+oy);
}

fit(process.argv[2], process.argv[3]);
