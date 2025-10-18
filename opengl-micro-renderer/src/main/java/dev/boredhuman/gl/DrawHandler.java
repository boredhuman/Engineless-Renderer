package dev.boredhuman.gl;

import dev.boredhuman.commands.DrawCommand;
import dev.boredhuman.util.RendererUtil;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;

public class DrawHandler {
	private final GLRenderer glRenderer;

	public DrawHandler(GLRenderer glRenderer) {
		this.glRenderer = glRenderer;
	}

	public void draw(DrawCommand command) {
		int elementType = RendererUtil.getType(command.elementType);
		long offset = RendererUtil.primitiveSize(elementType) * (long) command.first;

		GLRenderer glRenderer = this.glRenderer;

		glRenderer.pipelineManager.apply(command.renderPipeline);

		// setup render target
		glRenderer.framebufferManager.bind(command.colorTexture, command.depthTexture);

		// setup buffers
		glRenderer.attributeDefinitionManager.setup(command.attributesDefinition, command.buffers);
		int elementBuffer = this.glRenderer.bufferManager.getBuffer(command.elementBufferIdentifier);
		GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, elementBuffer);

		// setup textures
		int[] textures = command.textures;
		int[] samplers = command.samplers;
		for (int i = 0, len = textures.length; i < len; i++) {
			glRenderer.textureManager.bindWithSampler(i, textures[i], samplers[i]);
		}

		GL20.glUseProgram(this.glRenderer.programManager.getHandle(command.program));
		GL11.glDrawElements(RendererUtil.getTopology(command.topology), command.count, elementType, offset);
	}
}
