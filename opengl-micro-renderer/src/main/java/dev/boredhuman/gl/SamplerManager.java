package dev.boredhuman.gl;

import dev.boredhuman.commands.UpdateSamplerCommand;
import dev.boredhuman.types.FilterTypes;
import dev.boredhuman.types.WrapTypes;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.HashMap;
import java.util.Map;

public class SamplerManager {
	private final Map<Integer, SamplerInfo> samplerInfoMap = new HashMap<>();
	private final GLRenderer glRenderer;

	public SamplerManager(GLRenderer glRenderer) {
		this.glRenderer = glRenderer;
	}

	public void add(UpdateSamplerCommand command) {
		SamplerInfo samplerInfo = new SamplerInfo();

		samplerInfo.minFilter = SamplerManager.getFilter(command.minFilter);
		samplerInfo.magFilter = SamplerManager.getFilter(command.magFilter);
		samplerInfo.wrapS = SamplerManager.getWrap(command.wrapS);
		samplerInfo.wrapT = SamplerManager.getWrap(command.wrapT);
		samplerInfo.minLOD = command.minLOD;
		samplerInfo.maxLOD = command.maxLOD;
		samplerInfo.maxLevel = command.maxLevel;

		this.samplerInfoMap.put(command.identifier, samplerInfo);
	}

	public void setup(int texture, int sampler) {
		SamplerInfo samplerInfo = this.samplerInfoMap.get(sampler);

		StateManager stateManager = this.glRenderer.stateManager;
		stateManager.textureParameteri(texture, GL11.GL_TEXTURE_MIN_FILTER, samplerInfo.minFilter);
		stateManager.textureParameteri(texture, GL11.GL_TEXTURE_MAG_FILTER, samplerInfo.magFilter);
		stateManager.textureParameteri(texture, GL11.GL_TEXTURE_WRAP_S, samplerInfo.wrapS);
		stateManager.textureParameteri(texture, GL11.GL_TEXTURE_WRAP_T, samplerInfo.wrapT);
		stateManager.textureParameterf(texture, GL12.GL_TEXTURE_MIN_LOD, samplerInfo.minLOD);
		stateManager.textureParameterf(texture, GL12.GL_TEXTURE_MAX_LOD, samplerInfo.maxLOD);
		stateManager.textureParameteri(texture, GL12.GL_TEXTURE_MAX_LEVEL, samplerInfo.maxLevel);
	}

	public void delete(int identifier) {
		this.samplerInfoMap.remove(identifier);
	}

	public static class SamplerInfo {
		public int minFilter;
		public int magFilter;
		public int wrapS;
		public int wrapT;
		public float minLOD;
		public float maxLOD;
		public int maxLevel;
	}

	private static int getWrap(int wrap) {
		switch (wrap) {
			case WrapTypes.CLAMP_TO_EDGE:
				return GL11.GL_CLAMP;
			case WrapTypes.REPEAT:
				return GL11.GL_REPEAT;
			default:
				throw new RuntimeException(String.format("Unsupported wrap %d\n", wrap));
		}
	}

	public static int getFilter(int filter) {
		switch (filter) {
			case FilterTypes.LINEAR:
				return GL11.GL_LINEAR;
			case FilterTypes.NEAREST:
				return GL11.GL_NEAREST;
			case FilterTypes.NEAREST_MIP_LINEAR:
				return GL11.GL_NEAREST_MIPMAP_LINEAR;
			case FilterTypes.NEAREST_MIP_NEAREST:
				return GL11.GL_NEAREST_MIPMAP_NEAREST;
			case FilterTypes.LINEAR_MIP_LINEAR:
				return GL11.GL_LINEAR_MIPMAP_LINEAR;
			case FilterTypes.LINEAR_MIP_NEAREST:
				return GL11.GL_LINEAR_MIPMAP_NEAREST;
			default:
				throw new RuntimeException(String.format("Unsupported filter %d\n", filter));
		}
	}
}
