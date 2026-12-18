"""Set minSdk 35 on the unsigned build and verify the signed release."""
import struct, zipfile, re, sys
from pathlib import Path
base=Path('work/interval-base.apk')
def lower(data):
    buf=bytearray(data)
    def u(k):return struct.unpack_from('<I',buf,k)[0]
    def name(idx):
        k=8+u(28)+u(36+idx*4)
        return buf[k+2:k+2+2*(u(k)&65535)].decode('utf-16le')
    assert not u(24)&256
    p=8+u(12)
    seen={}
    while p<len(buf):
        if u(p)&65535==258 and name(u(p+20))=='uses-sdk':
            for k in range(p+36,p+36+20*(u(p+28)&65535),20):
                attr=name(u(k+4))
                if attr in ('minSdkVersion','targetSdkVersion'):
                    assert u(k+12)==0x10000008 and u(k+16)==36
                    seen[attr]=k+16
        assert u(p+4)>0
        p+=u(p+4)
    assert len(seen)==2
    struct.pack_into('<I',buf,seen['minSdkVersion'],35)
    return bytes(buf)
def entries(z):
    return [n for n in z.namelist() if not re.match(r'META-INF/[^/]+[.](RSA|SF|MF|DSA|EC)$',n)]
with zipfile.ZipFile(base) as src:
    verify='--verify' in sys.argv
    with zipfile.ZipFile('work/signed/trail-signed.apk' if verify else 'work/trail.apk','r' if verify else 'w') as dst:
        if verify:assert set(entries(src))==set(entries(dst))
        for n in entries(src):
            data=src.read(n)
            if n=='AndroidManifest.xml':data=lower(data)
            if verify:
                assert dst.read(n)==data,n
                continue
            i=zipfile.ZipInfo(n)
            i.compress_type=src.getinfo(n).compress_type
            if not i.compress_type:
                align=16384 if n.endswith('.so') else 4
                pad=(-(dst.fp.tell()+34+len(n.encode())))%align
                i.extra=struct.pack('<HH',0xcafe,pad)+bytes(pad)
            dst.writestr(i,data)
        print('verified' if verify else 'packed',len(entries(src)))
