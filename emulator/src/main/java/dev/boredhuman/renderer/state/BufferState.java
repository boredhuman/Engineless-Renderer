package dev.boredhuman.renderer.state;

import dev.boredhuman.UnsafeProvider;
import dev.boredhuman.commands.DeleteCommand;
import dev.boredhuman.commands.UpdateBufferCommand;
import dev.boredhuman.renderer.Converter;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.objects.BufferObject;
import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.types.ResourceTypes;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public class BufferState {
	public static final Map<Integer, BufferObject> BUFFER_OBJECTS = new HashMap<>();
	public static int BUFFER_IDS = 1;

	public static int ARRAY_BUFFER_BINDING = 0;
	public static int ELEMENT_BUFFER_BINDING = 9;

	public static int makeBuffer() {
		int id = BufferState.BUFFER_IDS++;

		BufferState.BUFFER_OBJECTS.put(id, new BufferObject());

		return id;
	}

	public static void deleteBuffer(int bufferId) {
		BufferObject bufferObject = BufferState.BUFFER_OBJECTS.remove(bufferId);

		if (bufferObject.size == 0) {
			return;
		}

		DeleteCommand deleteCommand = new DeleteCommand();
		deleteCommand.resourceIdentifier = bufferId;
		deleteCommand.resourceType = ResourceTypes.BUFFER;

		Renderer.addCommand(deleteCommand);
	}

	public static BufferObject getBuffer(int target) {
		if (target == GLConstants.GL_ARRAY_BUFFER) {
			return BufferState.BUFFER_OBJECTS.get(BufferState.ARRAY_BUFFER_BINDING);
		} else if (target == GLConstants.GL_ELEMENT_BUFFER) {
			return BufferState.BUFFER_OBJECTS.get(BufferState.ELEMENT_BUFFER_BINDING);
		} else {
			throw new RuntimeException(String.format("Unsupported buffer target %d\n", target));
		}
	}

	public static void bufferData(int target, ByteBuffer data, int usage) {
		BufferObject buffer = BufferState.getBuffer(target);

		int size = data.remaining();

		if (size == 0) {
			if (buffer.liveIdentifier == -1) {
				return;
			}

			DeleteCommand deleteCommand = new DeleteCommand();
			deleteCommand.resourceType = ResourceTypes.BUFFER;
			deleteCommand.resourceIdentifier = buffer.liveIdentifier;
			buffer.liveIdentifier = -1;
			Renderer.addCommand(deleteCommand);

			return;
		}

		buffer.liveIdentifier = BufferState.getBufferIdentifier(target);

		long srcAddress = MemoryUtil.memAddress(data);
		long copyAddress = UnsafeProvider.allocateMemory(size);
		UnsafeProvider.UNSAFE.copyMemory(srcAddress, copyAddress, size);

		UpdateBufferCommand updateBufferCommand = new UpdateBufferCommand();
		updateBufferCommand.dataIdentifier = DataManager.add(copyAddress, size);
		updateBufferCommand.identifier = BufferState.getBufferIdentifier(target);
		updateBufferCommand.usage = Converter.convertToBufferUsage(usage);

		Renderer.addCommand(updateBufferCommand);

		buffer.usage = usage;
	}

	public static int getBufferIdentifier(int target) {
		if (target == GLConstants.GL_ARRAY_BUFFER) {
			return BufferState.ARRAY_BUFFER_BINDING;
		} else if (target == GLConstants.GL_ELEMENT_BUFFER) {
			return BufferState.ELEMENT_BUFFER_BINDING;
		} else {
			throw new RuntimeException(String.format("Unsupported buffer target %d\n", target));
		}
	}

	public static void bind(int target, int buffer) {
		switch (target) {
			case GLConstants.GL_ARRAY_BUFFER:
				BufferState.ARRAY_BUFFER_BINDING = buffer;
				break;
			case GLConstants.GL_ELEMENT_BUFFER:
				VertexArrayState.boundElementBuffer(buffer);
				BufferState.ELEMENT_BUFFER_BINDING = buffer;
				break;
			default:
				throw new RuntimeException(String.format("Unsupported target %d\n", target));
		}
	}
}
