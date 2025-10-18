package dev.boredhuman.renderer.state;

import dev.boredhuman.TextureUtil;
import dev.boredhuman.UnsafeProvider;
import dev.boredhuman.commands.UpdateTextureCommand;
import dev.boredhuman.renderer.Converter;
import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.renderer.Limits;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.objects.TextureImage;
import dev.boredhuman.renderer.objects.TextureUnit;
import dev.boredhuman.renderer.objects.TextureObject;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

public class TextureState {
	public static int TEXTURE_IDS = 1;
	public static final Map<Integer, TextureObject> TEXTURE_MAP = new HashMap<>();
	// WebGL 2.0 Might only have 8 texture units opengl 3.2 specs says atleast 48
	public static final TextureUnit[] TEXTURE_UNITS = IntStream.range(0, 16).mapToObj(i -> new TextureUnit()).toArray(TextureUnit[]::new);
	public static int NON_ZERO_UNITS = 0;
	public static int ACTIVE_TEXTURE_UNIT = 0;
	public static final TextureObject PROXY_TEXTURE_2D = new TextureObject();

	public static int createTexture() {
		int id = TextureState.TEXTURE_IDS++;

		TextureState.TEXTURE_MAP.put(id, new TextureObject());

		return id;
	}

	public static void setActiveTextureUnit(int unit) {
		TextureState.ACTIVE_TEXTURE_UNIT = unit - GLConstants.GL_TEXTURE0;
	}

	public static void bindTexture2d(int texture) {
		TextureState.TEXTURE_UNITS[TextureState.ACTIVE_TEXTURE_UNIT].binding2D = texture;
		if (texture != 0) {
			TextureState.NON_ZERO_UNITS |= (1 << TextureState.ACTIVE_TEXTURE_UNIT);
		} else {
			TextureState.NON_ZERO_UNITS &= ~(1 << TextureState.ACTIVE_TEXTURE_UNIT);
		}
	}

	public static void deleteTexture(int texture) {
		TextureState.TEXTURE_MAP.remove(texture);
	}

	public static TextureObject getTexture(int target) {
		if (target != GLConstants.GL_TEXTURE_2D && target != GLConstants.GL_PROXY_TEXTURE_2D) {
			throw new RuntimeException(String.format("Unsupported texture target %d\n", target));
		}

		if (target == GLConstants.GL_PROXY_TEXTURE_2D) {
			return TextureState.PROXY_TEXTURE_2D;
		} else {
			return TextureState.TEXTURE_UNITS[TextureState.ACTIVE_TEXTURE_UNIT].getTextureBinding2D();
		}
	}

	public static int getBoundTextureId() {
		return TextureState.TEXTURE_UNITS[TextureState.ACTIVE_TEXTURE_UNIT].binding2D;
	}

	public static TextureObject getTextureUnitBinding2D(int unit) {
		return TextureState.TEXTURE_UNITS[unit].getTextureBinding2D();
	}

	public static void upload(int target, int level, int internalFormat, int x, int y, int width, int height, int format, int type, long pixels, boolean mutation) {
		if (width == 0 || height == 0) {
			return;
		}

		TextureObject textureObject = TextureState.getTexture(target);

		if (internalFormat != -1) {
			textureObject.internalFormat = internalFormat;
		}

		if (!mutation) {
			TextureImage textureImage = new TextureImage();
			textureImage.width = width > Limits.GL_MAX_TEXTURE_SIZE ? 0 : width;
			textureImage.height = height > Limits.GL_MAX_TEXTURE_SIZE ? 0 : height;
			textureObject.images[level] = textureImage;
		}

		if (target == GLConstants.GL_PROXY_TEXTURE_2D && pixels == 0) {
			return;
		}

		if (target != GLConstants.GL_TEXTURE_2D) {
			throw new RuntimeException(String.format("Unsupported upload target %d\n", target));
		}

		if (pixels == 0L) {
			UpdateTextureCommand updateTextureCommand = new UpdateTextureCommand();
			updateTextureCommand.identifier = TextureState.getBoundTextureId();
			updateTextureCommand.dataIdentifier = 0;
			updateTextureCommand.level = level;
			updateTextureCommand.x = x;
			updateTextureCommand.y = y;
			updateTextureCommand.width = width;
			updateTextureCommand.height = height;
			updateTextureCommand.format = Converter.convertToTextureFormat(format, type);
			updateTextureCommand.isMutation = mutation;

			Renderer.addCommand(updateTextureCommand);

			return;
		}

		if (format != GLConstants.GL_RGBA) {
			throw new RuntimeException(String.format("Unsupported texture format %d\n", type));
		}
		if (type != GLConstants.GL_UNSIGNED_BYTE) {
			throw new RuntimeException(String.format("Unsupported texture type %d\n", type));
		}

		int pixelSize = TextureUtil.formatComponentCount(format) * TextureUtil.typeSize(type);
		int totalSize = width * height * pixelSize;

		long pixelsDst = UnsafeProvider.allocateMemory(totalSize);

		int rowLength = PixelTransferState.UNPACK_ROW_LENGTH == 0 ? width : PixelTransferState.UNPACK_ROW_LENGTH;
		int srcRowSizeBytes = rowLength * pixelSize;
		int skipPixels = rowLength * PixelTransferState.UNPACK_SKIP_ROWS + PixelTransferState.UNPACK_SKIP_PIXELS;
		int srcOffset = skipPixels * pixelSize;
		int dstRowSizeBytes = width * pixelSize;

		// check if memory is contiguous
		if (rowLength != width) {
			long readAddr = pixels + srcOffset;
			long writeAddress = pixelsDst;
			// copy row by row to make a gapless buffer
			for (int i = 0; i < height; i++) {
				UnsafeProvider.UNSAFE.copyMemory(readAddr, writeAddress, dstRowSizeBytes);
				readAddr += srcRowSizeBytes;
				writeAddress += dstRowSizeBytes;
			}
		} else {
			UnsafeProvider.UNSAFE.copyMemory(pixels + srcOffset, pixelsDst, totalSize);
		}

		int dataIdentifier = DataManager.add(pixelsDst, totalSize);

		UpdateTextureCommand updateTextureCommand = new UpdateTextureCommand();
		updateTextureCommand.identifier = TextureState.getBoundTextureId();
		updateTextureCommand.dataIdentifier = dataIdentifier;
		updateTextureCommand.level = level;
		updateTextureCommand.x = x;
		updateTextureCommand.y = y;
		updateTextureCommand.width = width;
		updateTextureCommand.height = height;
		updateTextureCommand.format = Converter.convertToTextureFormat(format, type);
		updateTextureCommand.isMutation = mutation;

		Renderer.addCommand(updateTextureCommand);
	}

	public static int[] getTextures() {
		int size = 32 - Integer.numberOfLeadingZeros(Integer.highestOneBit(TextureState.NON_ZERO_UNITS));
		int[] textures = new int[size];

		for (int i = 0; i < size; i++) {
			textures[i] = TextureState.TEXTURE_UNITS[i].binding2D;
		}

		return textures;
	}

	public static int[] getSamplers() {
		int size = 32 - Integer.numberOfLeadingZeros(Integer.highestOneBit(TextureState.NON_ZERO_UNITS));
		int[] samplers = new int[size];

		for (int i = 0; i < size; i++) {
			samplers[i] = SamplerState.prepareSampler(i);
		}

		return samplers;
	}
}