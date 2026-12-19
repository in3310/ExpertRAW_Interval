import zipfile,struct,hashlib,zlib
with zipfile.ZipFile('work/signed/trail-signed.apk') as z,zipfile.ZipFile('outputs/ExpertRAW.apk') as original:
 assert z.testzip() is None
 for i in z.infolist():
  if i.filename.endswith('.so') or i.filename=='resources.arsc':
   z.fp.seek(i.header_offset+26)
   offset=i.header_offset+30+sum(struct.unpack('<HH',z.fp.read(4)))
   assert not i.compress_type and offset%(16384 if i.filename.endswith('.so') else 4)==0,(i.filename,offset)
   assert i.CRC==original.getinfo(i.filename).CRC
 for j in (3,4):
  d=z.read('classes%d.dex'%j)
  assert d[12:32]==hashlib.sha1(d[32:]).digest() and zlib.adler32(d[12:])==int.from_bytes(d[8:12],'little')
  assert b'Ltrail/Interval;' in d
  assert (b'Ltrail/LosslessPreference;' if j==3 else b'Ltrail/LosslessDng;') in d
 print('OK')
