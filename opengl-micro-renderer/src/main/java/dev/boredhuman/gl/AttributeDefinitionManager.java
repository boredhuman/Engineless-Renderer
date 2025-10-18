package dev.boredhuman.gl;

import dev.boredhuman.commands.UpdateAttributeDefinitionCommand;
import dev.boredhuman.types.AttributeIndexDefinition;
import dev.boredhuman.util.RendererUtil;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL45;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttributeDefinitionManager {
	public final Map<Integer, AttributeInfo> attributeDefinitionsMap = new HashMap<>();
	private final GLRenderer glRenderer;

	public AttributeDefinitionManager(GLRenderer glRenderer) {
		this.glRenderer = glRenderer;
	}

	public void add(UpdateAttributeDefinitionCommand command) {
		int vao = GL30.glGenVertexArrays();
		AttributeInfo attributeInfo = new AttributeInfo(vao, command.attributeDefinitions, command.bufferIndices, command.strides);
		this.attributeDefinitionsMap.put(command.identifier, attributeInfo);
	}

	public void delete(int identifier) {
		GL30.glDeleteVertexArrays(this.attributeDefinitionsMap.get(identifier).handle);
	}

	public void setup(int identifier, int[] buffers) {
		AttributeInfo attributeInfo = this.attributeDefinitionsMap.get(identifier);

		int vao = attributeInfo.handle;
		GL30.glBindVertexArray(vao);

		List<AttributeIndexDefinition> attributeDefinitions = attributeInfo.attributeDefinitions;

		if (!attributeInfo.initialized) {
			attributeInfo.initialized = true;

			for (int attributeIndex = 0, attributeCount = attributeDefinitions.size(); attributeIndex < attributeCount; attributeIndex++) {
				AttributeIndexDefinition attribute = attributeDefinitions.get(attributeIndex);
				GL20.glEnableVertexAttribArray(attribute.index);

				if (GL.getCapabilities().OpenGL45) {
					GL45.glVertexArrayAttribBinding(vao, attribute.index, attribute.bufferIndex);
					if (attribute.integerType) {
						GL45.glVertexArrayAttribIFormat(vao, attribute.index, attribute.size, RendererUtil.getType(attribute.type), (int) attribute.offset);
					} else {
						GL45.glVertexArrayAttribFormat(vao, attribute.index, attribute.size, RendererUtil.getType(attribute.type), attribute.normalized, (int) attribute.offset);
					}
				}
			}
		}

		int boundBuffer = -1;

		int[] strides = attributeInfo.strides;

		if (GL.getCapabilities().OpenGL45) {
			int[] bindingIndices = attributeInfo.bindingIndices;

			for (int i = 0, len = bindingIndices.length; i < len; i++) {
				int bufferIndex = bindingIndices[i];
				int stride = strides[i];
				GL45.glVertexArrayVertexBuffer(vao, i, this.glRenderer.bufferManager.getBuffer(buffers[bufferIndex]), 0, stride);
			}
		} else {
			for (int attributeIndex = 0, attributeCount = attributeDefinitions.size(); attributeIndex < attributeCount; attributeIndex++) {
				AttributeIndexDefinition attribute = attributeDefinitions.get(attributeIndex);

				int buffer = buffers[attribute.bufferIndex];
				int stride = strides[attribute.bufferIndex];

				int bufferHandle = this.glRenderer.bufferManager.getBuffer(buffer);

				if (boundBuffer != bufferHandle) {
					GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, bufferHandle);
				}

				int type = RendererUtil.getType(attribute.type);
				if (attribute.integerType) {
					GL30.glVertexAttribIPointer(attribute.index, attribute.size, type, stride, attribute.offset);
				} else {
					GL20.glVertexAttribPointer(attribute.index, attribute.size, type, attribute.normalized, stride, attribute.offset);
				}
			}
		}
	}

	public static class AttributeInfo {
		public final int handle;
		public final List<AttributeIndexDefinition> attributeDefinitions;
		public final int[] bindingIndices;
		public final int[] strides;
		public boolean initialized = false;

		public AttributeInfo(int handle, List<AttributeIndexDefinition> attributeDefinitions, int[] bindingIndices, int[] strides) {
			this.handle = handle;
			this.attributeDefinitions = attributeDefinitions;
			this.bindingIndices = bindingIndices;
			this.strides = strides;
		}
	}
}
