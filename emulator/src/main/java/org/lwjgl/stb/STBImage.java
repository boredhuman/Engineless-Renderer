package org.lwjgl.stb;

import dev.boredhuman.BufferHelper;
import dev.boredhuman.UnsafeProvider;
import dev.boredhuman.renderer.Profiler;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import sun.misc.Unsafe;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;
import java.nio.ByteBuffer;
import java.util.Iterator;

public class STBImage {
	public static String stbi_failure_reason() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void stbi_image_free(ByteBuffer buffer) {
		UnsafeProvider.freeMemory(BufferHelper.getBaseAddress(buffer));
	}

	public static void nstbi_image_free(long address) {
		UnsafeProvider.freeMemory(address);
	}

	public static ByteBuffer stbi_load_from_memory(ByteBuffer data, IntBuffer widthRef, IntBuffer heightRef, IntBuffer channelsRef, int desiredChannelCount) {
		if (desiredChannelCount != 4) {
			throw new RuntimeException(String.format("channel count %d not supported\n", desiredChannelCount));
		}

		Profiler.imageSrcCopyStart();
		byte[] buf = new byte[data.remaining()];
		int position = data.position();
		data.get(buf);
		data.position(position);
		Profiler.imageSrcCopyEnd();

		ByteArrayInputStream bis = new ByteArrayInputStream(buf);

		try {
			Profiler.imageDecodeStart();
			BufferedImage image = ImageIO.read(bis);
			Profiler.imageDecodeEnd();

			int width = image.getWidth();
			int height = image.getHeight();

			widthRef.put(widthRef.position(), image.getWidth());
			heightRef.put(heightRef.position(), image.getHeight());
			channelsRef.put(4);

			Unsafe unsafe = UnsafeProvider.UNSAFE;
			long totalSize = width * height * 4L;
			Profiler.allocStart();
			long memory = UnsafeProvider.allocateMemory(totalSize);
			Profiler.allocEnd();

			Profiler.imageCopyStart();
			int[] pixelData = image.getRGB(0, 0, width, height, null, 0, width);

			for (int x = 0; x < width; x++) {
				for (int y = 0; y < height; y++) {
					int pixelOffset = y * width + x;
					int pixel = pixelData[pixelOffset];

					byte alpha = (byte) (pixel >> 24);
					byte red = (byte) (pixel >> 16);
					byte green = (byte) (pixel >> 8);
					byte blue = (byte) pixel;

					long offset = memory + pixelOffset * 4L;

					unsafe.putByte(offset, red);
					unsafe.putByte(offset + 1, green);
					unsafe.putByte(offset + 2, blue);
					unsafe.putByte(offset + 3, alpha);
				}
			}
			Profiler.imageCopyEnd();

			return MemoryUtil.memByteBuffer(memory, (int) totalSize);
		} catch (Throwable err) {
			throw new RuntimeException("Crashed reading image", err);
		}
	}

	public static boolean stbi_info_from_callbacks(STBIIOCallbacks callback, long userData, IntBuffer widthRef, IntBuffer heightRef, IntBuffer channelsRef) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			// System.out.println("getting image info");
			ByteBuffer swapBuffer = stack.malloc(4096);
			long swapBufferAddress = BufferHelper.getBaseAddress(swapBuffer);

			Iterator<ImageReader> iter = ImageIO.getImageReadersBySuffix("png");
			while (iter.hasNext()) {
				ImageReader reader = iter.next();
				try {
					MemoryCacheImageInputStream stream = new MemoryCacheImageInputStream(new InputStream() {
						@Override
						public int read() {
							int read = callback.readCallback.invoke(userData, swapBufferAddress, 1);

							int readByte = swapBuffer.get(0) & 0xFF;

							if (read == 0) {
								return -1;
							}
							return readByte;
						}

						@Override
						public int read(byte[] b, int off, int len) {
							int readLength = Math.min(4096, len);
							int read = callback.readCallback.invoke(userData, swapBufferAddress, readLength);

							swapBuffer.get(b, off, read);
							swapBuffer.position(0);

							if (read == 0) {
								return -1;
							}
							return read;
						}

						@Override
						public long skip(long n) {
							if (n > Integer.MAX_VALUE) {
								throw new RuntimeException("Supported skipping more than 2GB");
							}
							callback.skipCallback.invoke(userData, (int) n);
							return n;
						}
					});

					reader.setInput(stream);

					int width = reader.getWidth(reader.getMinIndex());
					int height = reader.getHeight(reader.getMinIndex());

					widthRef.put(widthRef.position(), width);
					heightRef.put(heightRef.position(), height);

					ImageTypeSpecifier imageTypes = reader.getImageTypes(reader.getMinIndex()).next();
					channelsRef.put(channelsRef.position(), imageTypes.getSampleModel().getNumBands());

					return true;
				} catch (IOException ignored) {

				} finally {
					reader.dispose();
				}
			}

			System.out.println("Failed to read image meta");
			return false;
		}
	}
}
