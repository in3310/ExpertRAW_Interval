"""Run from the repository root with an uncompressed S22+ DngCreator sample."""
import struct
import subprocess
import sys
import tempfile
from pathlib import Path

import rawpy
import numpy as np

driver = """
package trail;
import java.io.*;
class LensTrial {
 public static void main(String[] args)throws Exception{
  for(int i=0;i<8;i++){
   try(FileInputStream src=new FileInputStream(args[0]);
       FileOutputStream dst=new FileOutputStream(args[1]+"/"+i+".dng")){
    LosslessDng data=new LosslessDng(src.available()/2);
    LensHeader filter=new LensHeader(data,(i&1)!=0,(i&2)!=0);
    byte[] chunk=new byte[8191];
    int n;
    while((n=src.read(chunk))>0)filter.write(chunk,0,n);
    filter.finish();filter.close();
    if(i<4)data.writeTo(dst);
    else data.save(dst,data.i32(data.tag(256,4,1)+8),data.i32(data.tag(257,4,1)+8));
   }
  }
 }
}
"""

def tags(path):
    data = path.read_bytes()
    assert data[:4] == b"II*\0"
    entries = struct.unpack_from("<H", data, 8)[0]
    result = {}
    for index in range(entries):
        key, kind, count, value = struct.unpack_from("<HHII", data, 10+12*index)
        result[key] = data[value:value+count] if kind == 7 else value
    return result

def run(src, folder):
    original = tags(src)
    assert original[259] == 1 and 51009 in original and 51022 in original
    with rawpy.imread(str(src)) as raw:
        pixels = raw.raw_image.copy()
    subprocess.run(["java", "-cp", str(folder), "trail.LensTrial", str(src), str(folder)], check=True)
    for mask in range(8):
        path = folder / f"{mask}.dng"
        actual = tags(path)
        assert actual[259] == (7 if mask & 4 else 1)
        for bit, tag in [(1, 51009), (2, 51022)]:
            assert actual.get(tag) == (original[tag] if mask & bit else None)
        if mask == 3:
            assert path.read_bytes() == src.read_bytes()
        with rawpy.imread(str(path)) as raw:
            assert np.array_equal(raw.raw_image, pixels), mask
    print(src.name, pixels.shape, "8/8 OK")

if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit("Specify at least one uncompressed S22+ DNG")
    with tempfile.TemporaryDirectory() as tmp:
        folder = Path(tmp)
        java = folder / "LensTrial.java"
        java.write_text(driver, encoding="utf-8")
        subprocess.run(["java", "-jar", "work/ecj.jar", "-1.7", "-proc:none", "-d", tmp,
                        "outputs/LosslessDng.java", str(java)], check=True)
        for name in sys.argv[1:]:
            run(Path(name), folder)
