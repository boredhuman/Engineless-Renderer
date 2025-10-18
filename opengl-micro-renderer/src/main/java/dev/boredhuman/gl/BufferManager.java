package dev.boredhuman.gl;

import dev.boredhuman.commands.DataCommand;
import dev.boredhuman.commands.UpdateBufferCommand;
import dev.boredhuman.types.BufferUsage;
import org.lwjgl.opengl.GL15;

import java.util.HashMap;
import java.util.Map;

public class BufferManager {
	private final Map<Integer, Integer> bufferObjects = new HashMap<>();
	private final GLRenderer glRenderer;

	public BufferManager(GLRenderer glRenderer) {
		this.glRenderer = glRenderer;
	}

	public void update(UpdateBufferCommand command) {
		Integer buffer = this.bufferObjects.get(command.identifier);
		if (buffer == null) {
			buffer = GL15.glGenBuffers();

			this.bufferObjects.put(command.identifier, buffer);
		}

		DataCommand data = this.glRenderer.dataManager.getClientData(command.dataIdentifier);

		GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, buffer);
		GL15.nglBufferData(GL15.GL_ARRAY_BUFFER, data.size, data.data, BufferManager.getUsage(command.usage));
		GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);

		this.glRenderer.dataManager.freeClientData(command.dataIdentifier);
	}

	public int getBuffer(int identifier) {
		return this.bufferObjects.get(identifier);
	}

	public static int getUsage(int usage) {
		if (usage == BufferUsage.DYNAMIC_DRAW) {
			return GL15.GL_DYNAMIC_DRAW;
		} else if (usage == BufferUsage.STATIC_DRAW) {
			return GL15.GL_STATIC_DRAW;
		} else {
			throw new RuntimeException(String.format("Unsupported usage %d\n", usage));
		}
	}

	public void delete(int identifier) {
		Integer buffer = this.bufferObjects.get(identifier);

		if (buffer == null) {
			throw new RuntimeException(String.format("Bad buffer delete %s\n", identifier));
		}

		GL15.glDeleteBuffers(buffer);
	}
}
