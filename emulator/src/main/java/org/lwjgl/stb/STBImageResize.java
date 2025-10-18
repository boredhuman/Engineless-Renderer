package org.lwjgl.stb;

import dev.boredhuman.UnsafeProvider;
import sun.misc.Unsafe;

public class STBImageResize {
	public static int nstbir_resize_uint8(long inputPixels, int inputWidth, int inputHeight, int inputStrideBytes, long outputPixels, int outputWidth, int outputHeight,
		int outputStrideBytes, int numChannels) {
		// TODO: add filtering
		if (numChannels != 4) {
			throw new RuntimeException(String.format("Unsupported channel count %d\n", numChannels));
		}

		float scaleX = inputWidth / (float) outputWidth;
		float scaleY = inputHeight / (float) outputHeight;

		inputStrideBytes = inputStrideBytes != 0 ? inputStrideBytes : inputWidth * numChannels;
		outputStrideBytes = outputStrideBytes != 0 ? outputStrideBytes : outputWidth * numChannels;

		Unsafe unsafe = UnsafeProvider.UNSAFE;

		for (int x = 0; x < outputWidth; x++) {
			for (int y = 0; y < outputHeight; y++) {
				int srcX = Math.min(Math.max(Math.round(x * scaleX), 0), inputWidth - 1);
				int srcY = Math.min(Math.max(Math.round(y * scaleY), 0), inputHeight - 1);

				long srcPixel = inputPixels + ((long) srcY * inputStrideBytes) + ((long) srcX * numChannels);
				long dstPixel = outputPixels + ((long) y * outputStrideBytes) + ((long) x * numChannels);

				unsafe.putInt(dstPixel, unsafe.getInt(srcPixel));
			}
		}

		return 1;
	}

}
