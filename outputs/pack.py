def label(m):
 m=bytearray(m)
 def read(i):return struct.unpack_from('<I',m,i)[0]
 def put(i,v):struct.pack_into('<I',m,i,v)
 n,start,size=read(16),read(28),read(12)
 assert read(20)==0 and not read(24)&256
 def string(j):
  k=8+start+read(36+j*4)
  return m[k+2:k+2+2*struct.unpack_from('<H',m,k)[0]].decode('utf-16le')
 pos=8+size
 found=False
 while pos<len(m):
  if read(pos)&65535==258 and string(read(pos+20)) in ('application','activity','intent-filter'):
   for k in range(pos+36,pos+36+20*(read(pos+28)&65535),20):
    if string(read(k+4))=='label' and read(k+16)==0x7f130393:
     put(k+8,n);put(k+12,0x03000008);put(k+16,n);found=True
  pos+=read(pos+4)
 assert found
 title='Interval'
 data=(chr(len(title))+title+'\0').encode('utf-16le')
 data+=bytes(-len(data)%4)
 m[8+size:8+size]=data
 m[8+start:8+start]=struct.pack('<I',size-start)
 put(4,len(m));put(12,size+4+len(data));put(16,n+1);put(28,start+4)
 return bytes(m)

import zipfile as z,struct,re
from pathlib import Path
def manifest(m):
 old='com.samsung.android.app.galaxyraw'
 for suffix in ('','.FileProvider','.CapsuleProvider','.androidx-startup','.core2.data.READ','.core2.data.WRITE','.core2.processor.work.REQUEST_WORK','.permission.READ_IMAGE_VIDEO_INFO','.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'):
  s=old+suffix
  key=(chr(len(s))+s+'\0').encode('utf-16le')
  assert key in m,s
  m=m.replace(key,key.replace('galaxyraw'.encode('utf-16le'),'trailshot'.encode('utf-16le')))
 return m
with z.ZipFile('outputs/ExpertRAW.apk') as src,z.ZipFile('work/interval-base.apk','w') as dst:
 def add(name,data,compression=0):
  i=z.ZipInfo(name)
  i.compress_type=compression
  if compression==0:
   align=16384 if name.endswith('.so') else 4
   n=(-(dst.fp.tell()+30+len(name.encode())+4))%align
   i.extra=struct.pack('<HH',0xcafe,n)+bytes(n)
  dst.writestr(i,data)
 for i in src.infolist():
  name=i.filename
  if re.match('META-INF/[^/]+[.](RSA|SF|MF|DSA|EC)$',name):continue
  data=src.read(i)
  if name=='AndroidManifest.xml':data=label(manifest(data))
  if name=='classes3.dex':data=Path('work/build/build/apk/classes.dex').read_bytes()
  add(name,data,i.compress_type)
 add('classes4.dex',Path('work/classes4.dex').read_bytes())




