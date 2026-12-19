package trail;
import java.io.*;

// Only accepts the single-IFD, contiguous 16-bit Bayer layout from DngCreator.
// Never alter the original buffer: unknown layouts and larger streams fall back.
final class LosslessDng extends ByteArrayOutputStream {
 LosslessDng(int pixels){super(pixels*2+65536);}
 int u16(int p){return (buf[p]&255)|((buf[p+1]&255)<<8);}
 int i32(int p){return u16(p)|(u16(p+2)<<16);}
 int tag(int id,int type,int n)throws IOException{
  int p=i32(4),end=p+2+12*u16(p);
  for(p+=2;p<end;p+=12)if(u16(p)==id&&u16(p+2)==type&&i32(p+4)==n)return p;
  throw new IOException("unexpected TIFF tag "+id);
 }
 byte[] encoded;
 int pos,bits,used;
 void put(int x)throws IOException{
  if(pos>=encoded.length)throw new IOException("no size reduction");
  encoded[pos++]=(byte)x;
 }
 void word(int v)throws IOException{put(v>>>8);put(v);}
 void emit(int value,int length)throws IOException{
  bits=(bits<<length)|value;
  used+=length;
  while(used>=8){
   used-=8;
   int b=(bits>>>used)&255;
   put(b);
   if(b==255)put(0);
  }
 }
 void patch(int p,int value){
  for(int i=0;i<4;i++)encoded[p+i]=(byte)(value>>>(8*i));
 }
 void encode(int w,int h)throws IOException{
  if(count<8||i32(0)!=0x002a4949||i32(4)!=8||w<2||w%2!=0||w>65535||h<2||h>65535
    ||i32(10+12*u16(8))!=0||i32(tag(256,4,1)+8)!=w||i32(tag(257,4,1)+8)!=h
    ||u16(tag(258,3,1)+8)!=16||u16(tag(262,3,1)+8)!=32803)throw new IOException("unsupported CFA");
  int comp=tag(259,3,1),rows=tag(278,4,1),offset=tag(273,4,h),size=tag(279,4,h);
  int offsets=i32(offset+8),sizes=i32(size+8),start=i32(offsets);
  if(u16(comp+8)!=1||i32(rows+8)!=1||start<14+12*u16(8)||start+2L*w*h!=count)
   throw new IOException("unexpected strips");
  for(int y=0;y<h;y++)if(i32(offsets+4*y)!=start+2*w*y||i32(sizes+4*y)!=w*2)
   throw new IOException("non-contiguous rows");
  encoded=new byte[count-1];
  System.arraycopy(buf,0,encoded,0,start);
  pos=start;
  // ISO 10918 SOF3. Two interleaved components predict same-colour neighbours.
  word(0xffd8);word(0xffc4);word(36);put(0);
  for(int i=1;i<=16;i++)put(i==4?14:i==5?3:0);
  for(int i=0;i<=16;i++)put(i);
  word(0xffc3);word(14);put(16);word(h);word(w/2);put(2);
  for(int i=1;i<=2;i++){put(i);put(0x11);put(0);}
  word(0xffda);word(10);put(2);word(0x100);word(0x200);put(1);put(0);put(0);
  for(int y=0,p=start;y<h;y++)for(int x=0;x<w;x++,p+=2){
   int pred=x>=2?u16(p-4):y>0?u16(p-2*w):32768;
   int diff=(short)(u16(p)-pred);
   int n=32-Integer.numberOfLeadingZeros(Math.abs(diff));
   if(n<14)emit(n,4);else emit(n+14,5);
   // Category 16 denotes exactly -32768 and carries no amplitude bits.
   if(n>0&&n<16)emit(diff<0?diff+(1<<n)-1:diff,n);
  }
  if(used!=0)emit((1<<(8-used))-1,8-used);
  word(0xffd9);
  patch(comp+8,7);patch(rows+8,h);
  patch(offset+4,1);patch(offset+8,start);
  patch(size+4,1);patch(size+8,pos-start);
 }
 long save(OutputStream out,int w,int h)throws IOException{
  try{encode(w,h);}
  catch(IOException|IndexOutOfBoundsException unsupported){writeTo(out);return count;}
  out.write(encoded,0,pos);
  return pos;
 }
}
