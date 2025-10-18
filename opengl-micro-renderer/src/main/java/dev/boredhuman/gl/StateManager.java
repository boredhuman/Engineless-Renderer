package dev.boredhuman.gl;

public interface StateManager {
	void bindTextureToUnit(int unit, int texture);

	void bindTextureToFramebuffer(int target, int framebuffer, int attachment, int texture, int level);

	void bindFramebuffer(int target, int framebuffer);

	int createTexture2D();

	int createFramebuffer();

	void updateTexture(int texture, int level, int internalFormat, int x, int y, int width, int height, int format, int type, long pixels, boolean isMutation);

	void clearColor(int framebuffer, float red, float green, float blue, float alpha);

	void clearDepth(int framebuffer, float depth);

	void clearStencil(int framebuffer, int stencil);

	void readPixels(int framebuffer, int texture, int x, int y, int width, int height, long dst);

	void textureParameterf(int texture, int pname, float value);

	void textureParameteri(int texture, int pname, int value);
	
	void copyTexture(int srcFramebuffer, int srcX0, int srcY0, int srcX1, int srcY1, int dstFramebuffer, int dstX0, int dstY0, int dstX1, int dstY1, int filter, int mask);
}
