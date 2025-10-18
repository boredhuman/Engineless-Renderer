package org.lwjgl.stb;

import dev.boredhuman.BufferHelper;
import dev.boredhuman.MemoryObjectManager;
import dev.boredhuman.UnsafeProvider;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.DirectColorModel;
import java.awt.image.WritableRaster;
import java.io.ByteArrayOutputStream;
import java.nio.ByteOrder;
import java.util.Hashtable;

public class STBImageWrite {
	public static int nstbi_write_png_to_func(long funcAddress, long context, int width, int height, int comp, long data, int rowStride) {
		STBIWriteCallbackI func = MemoryObjectManager.retrieve(funcAddress);

		rowStride = rowStride != 0 ? rowStride : width * comp;
		long src = data;
		int rowSizeBytes = width * comp;
		int sizeBytes = rowSizeBytes * height;
		boolean needsCompacting = rowStride != width * comp;

		// compactify the png
		if (needsCompacting) {
			long dst = UnsafeProvider.allocateMemory(sizeBytes);
			long dstWrite = dst;

			for (int y = 0; y < height; y++) {
				UnsafeProvider.UNSAFE.copyMemory(src, dstWrite, sizeBytes);
				src += rowStride;
				dstWrite += rowSizeBytes;
			}

			src = dst;
		}

		int[] copy = new int[width * height];
		BufferHelper.createBuffer(BufferHelper.BYTE_BUFFER, src, sizeBytes).order(ByteOrder.nativeOrder()).asIntBuffer().get(copy);

		if (needsCompacting) {
			UnsafeProvider.freeMemory(src);
		}

		BufferedImage bufferedImage;
		if (ByteOrder.nativeOrder() == ByteOrder.BIG_ENDIAN) {
			DirectColorModel colorModel = new DirectColorModel(32, 0xFF000000, 0xFF0000, 0xFF00, 0xFF);
			WritableRaster raster = colorModel.createCompatibleWritableRaster(width, height);

			bufferedImage = new BufferedImage(colorModel, raster, false, new Hashtable<>());
		} else {
			bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		}

		bufferedImage.setRGB(0, 0, width, height, copy, 0, width);

		ByteArrayOutputStream bos = new ByteArrayOutputStream();

		try {
			ImageIO.write(bufferedImage, "png", bos);
		} catch (Throwable err) {
			err.printStackTrace();
		}

		long pngSize = bos.size();
		long pngBuffer = UnsafeProvider.allocateMemory(pngSize);

		BufferHelper.createBuffer(BufferHelper.BYTE_BUFFER, pngBuffer, (int) pngSize).order(ByteOrder.nativeOrder()).put(bos.toByteArray());

		func.invoke(context, pngBuffer, (int) pngSize);

		UnsafeProvider.freeMemory(pngBuffer);

		return 1;
	}
}
