package org.lwjgl.opengl;

import dev.boredhuman.UnsafeProvider;
import dev.boredhuman.commands.UpdateBufferCommand;
import dev.boredhuman.renderer.Converter;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.objects.BufferObject;
import dev.boredhuman.renderer.state.BufferState;
import dev.boredhuman.renderer.state.DataManager;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public class GL15 extends GL14 {

	public static void glBufferData(int target, ByteBuffer data, int usage) {
		BufferState.bufferData(target, data, usage);
	}

	public static int glGenBuffers() {
		return BufferState.makeBuffer();
	}

	public static ByteBuffer glMapBuffer(int target, int access) {
		BufferObject bufferObject = BufferState.getBuffer(target);

		bufferObject.mapping = UnsafeProvider.allocateMemory(bufferObject.size);
		bufferObject.mappingAccess = access;

		return MemoryUtil.memByteBuffer(bufferObject.mapping, (int) bufferObject.size);
	}

	public static void glBufferData(int target, long size, int usage) {
		BufferObject buffer = BufferState.getBuffer(target);

		buffer.size = size;
		buffer.usage = usage;
	}

	public static void glBindBuffer(int target, int buffer) {
		BufferState.bind(target, buffer);
	}

	public static void glDeleteBuffers(int bufferId) {
		BufferState.deleteBuffer(bufferId);
	}

	public static boolean glUnmapBuffer(int target) {
		BufferObject bufferObject = BufferState.getBuffer(target);

		UpdateBufferCommand updateBufferCommand = new UpdateBufferCommand();
		long address = bufferObject.mapping;

		updateBufferCommand.dataIdentifier = DataManager.add(address, bufferObject.size);
		updateBufferCommand.identifier = BufferState.getBufferIdentifier(target);
		updateBufferCommand.usage = Converter.convertToBufferUsage(bufferObject.usage);

		Renderer.addCommand(updateBufferCommand);

		bufferObject.mapping = 0L;

		return true;
	}

}
