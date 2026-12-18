package android.media;
public abstract class Image {
 public abstract int getDataSpace(); public abstract int getWidth();
 public abstract int getHeight();
 public abstract Plane[] getPlanes();
 public static abstract class Plane {
  public abstract int getRowStride();
  public abstract int getPixelStride();
  public abstract java.nio.ByteBuffer getBuffer();
 }
}

