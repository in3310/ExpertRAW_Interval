import struct,hashlib,sys
from pathlib import Path
seen=set()
assert len(sys.argv)>=2
for file in sys.argv[1:]:
 data=Path(file).read_bytes()
 order={b'II':'<',b'MM':'>'}[data[:2]]
 def read(fmt,pos):return struct.unpack_from(order+fmt,data,pos)
 assert read('H',2)==(42,)
 def tags(pos):
  out={}
  for i in range(read('H',pos)[0]):
   x=pos+2+i*12
   tag,kind,n,val=read('HHII',x)
   if kind not in (1,2,3,4,7):continue
   fmt={1:'B',2:'s',3:'H',4:'I',7:'B'}[kind]
   out[tag]=read(str(n)+fmt,x+8 if n*struct.calcsize(fmt)<=4 else val)
  return out
 t=tags(read('I',4)[0])
 assert 50706 in t
 print(file,'DNG',t[50706],t.get(306))
 if t.get(262)!=(32803,):t=tags(t[330][0])
 assert t[262]==(32803,) and t[258]==(16,) and t[259] in ((1,),(7,))
 w,h=t[256][0],t[257][0]
 if t[259]==(7,):
  import rawpy
  with rawpy.imread(file) as decoded:
   assert decoded.raw_image.shape==(h,w)
   raw=decoded.raw_image.astype(order+'u2').tobytes()
 else:
  raw=b''.join(data[o:o+n] for o,n in zip(t[273],t[279]))
 assert len(raw)==w*h*2 and len(set(raw[:100000]))>8
 sha=hashlib.sha256(raw).hexdigest()
 assert sha not in seen
 seen.add(sha)
 print(w,h,len(raw),sha)
