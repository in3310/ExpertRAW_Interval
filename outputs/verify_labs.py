"""Check Samsung Labs single-strip linear DNG using FFmpeg with libjxl."""
import struct, subprocess, sys, tempfile
from pathlib import Path

def verify(path):
    data = path.read_bytes()
    order = {b"II":"<", b"MM":">"}[data[:2]]
    def read(fmt, pos):
        return struct.unpack_from(order + fmt, data, pos)
    assert read("H", 2) == (42,)
    pos = read("I", 4)[0]
    tags = {}
    for i in range(read("H", pos)[0]):
        x = pos + 2 + i*12
        tag, kind, n, val = read("HHII", x)
        if tag in (256,257,258,259,262,273,279,50706):
            fmt = {1:"B",3:"H",4:"I"}[kind]
            tags[tag] = read(str(n)+fmt, x+8 if n*struct.calcsize(fmt)<=4 else val)
    assert tags[50706][0]==1 and tags[258]==(16,16,16)
    assert tags[259]==(52546,) and tags[262]==(34892,)
    start, = tags[273]
    size, = tags[279]
    w,h = tags[256][0],tags[257][0]
    assert start+size <= len(data)
    with tempfile.TemporaryDirectory() as tmp:
        src = Path(tmp)/"image.jxl"
        src.write_bytes(data[start:start+size])
        pixels = subprocess.check_output(["ffmpeg","-v","error","-xerror","-i",str(src),
             "-frames:v","1","-pix_fmt","rgb48le","-f","rawvideo","-"])
        assert len(pixels)==w*h*6 and len(set(pixels[::122]))>1
    print(path.name, w,h, "RGB16 decoded",len(pixels))

for name in sys.argv[1:]:
    verify(Path(name))
