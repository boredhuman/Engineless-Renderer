package dev.boredhuman.external;

import dev.boredhuman.commands.ClearTextureCommand;
import dev.boredhuman.commands.CopyTextureCommand;
import dev.boredhuman.commands.CreateProgramCommand;
import dev.boredhuman.commands.CreateRenderPipelineStateCommand;
import dev.boredhuman.commands.DataCommand;
import dev.boredhuman.commands.DeleteCommand;
import dev.boredhuman.commands.DrawCommand;
import dev.boredhuman.commands.GetTextureCommand;
import dev.boredhuman.commands.ICommand;
import dev.boredhuman.commands.UpdateAttributeDefinitionCommand;
import dev.boredhuman.commands.UpdateBufferCommand;
import dev.boredhuman.commands.UpdateSamplerCommand;
import dev.boredhuman.commands.UpdateTextureCommand;
import dev.boredhuman.commands.UpdateUniformsCommand;
import dev.boredhuman.types.AttributeIndexDefinition;
import dev.boredhuman.types.CommandTypes;
import dev.boredhuman.types.ProgramAttribute;
import dev.boredhuman.types.UniformDefinition;
import dev.boredhuman.types.UniformUpdate;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Pointer;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class NativeCommandDispatcher {
	private final List<ICommand> clientBoundCommands = new ArrayList<>();
	private final List<Runnable> dynamicInserts = new ArrayList<>();
	private long nativeBuffer;
	private long commandBuffer;
	private int commandsSize;
	private int commandsCapacity;
	private long offset;
	private long capacity;

	public NativeCommandDispatcher() {
		this.capacity = 1024 * 10;
		this.nativeBuffer = MemoryUtil.nmemAlloc(this.capacity);
		this.commandBuffer = MemoryUtil.nmemAlloc(1024L * Pointer.POINTER_SIZE);
		this.commandsCapacity = 1024;
	}

	private void ensure(int sizeBytes) {
		long remaining = this.capacity - this.offset;
		if (sizeBytes <= remaining) {
			return;
		}

		long oldAddress = this.nativeBuffer;
		this.nativeBuffer = MemoryUtil.nmemRealloc(this.nativeBuffer, this.capacity * 2);
		this.capacity *= 2;

		// existing block has just grown
		if (oldAddress == this.nativeBuffer) {
			return;
		}

		long delta = this.nativeBuffer - oldAddress;
		if (Pointer.POINTER_SIZE == 4) {
			for (int i = 0, len = this.commandsCapacity; i < len; i++) {
				long address = MemoryUtil.memGetInt(this.commandBuffer + 4L * i);
				MemoryUtil.memPutInt(this.commandBuffer + 4L * i, (int) (address + delta));
			}
		} else {
			for (int i = 0, len = this.commandsCapacity; i < len; i++) {
				long address = MemoryUtil.memGetLong(this.commandBuffer + 8L * i);
				MemoryUtil.memPutLong(this.commandBuffer + 8L * i, address + delta);
			}
		}
	}

	private void align(int alignment) {
		long rem = this.offset % alignment;
		if (rem != 0) {
			this.offset += (alignment - rem);
		}
	}

	private void zeroByte() {
		MemoryUtil.memPutByte(this.nativeBuffer + this.offset, (byte) 0);
		this.offset += 1;
	}

	private void putInt(int value) {
		MemoryUtil.memPutInt(this.nativeBuffer + this.offset, value);
		this.offset += 4;
	}

	private void putFloat(float value) {
		MemoryUtil.memPutFloat(this.nativeBuffer + this.offset, value);
		this.offset += 4;
	}

	private void putLong(long value) {
		this.align(8);
		MemoryUtil.memPutLong(this.nativeBuffer + this.offset, value);
		this.offset += 8;
	}

	private void putBytes(byte[] bytes) {
		for (int i = 0, len = bytes.length; i < len; i++) {
			byte data = bytes[i];
			MemoryUtil.memPutByte(this.nativeBuffer + this.offset + i, data);
		}
		this.offset += bytes.length;
	}

	private void pushCommand() {
		if (this.commandsSize >= this.commandsCapacity) {
			this.commandsCapacity *= 2;
			this.commandBuffer = MemoryUtil.nmemRealloc(this.commandBuffer, (long) this.commandsCapacity * Pointer.POINTER_SIZE);
		}

		long commandIndex = this.commandsSize++;
		if (Pointer.POINTER_SIZE == 4) {
			MemoryUtil.memPutInt(this.commandBuffer + Pointer.POINTER_SIZE * commandIndex, (int) (this.nativeBuffer + this.offset));
		} else {
			MemoryUtil.memPutLong(this.commandBuffer + Pointer.POINTER_SIZE * commandIndex, this.nativeBuffer + this.offset);
		}
	}

	private void commandsFinish() {
		if (this.commandsSize >= this.commandsCapacity) {
			this.commandsCapacity *= 2;
			this.commandBuffer = MemoryUtil.nmemRealloc(this.commandBuffer, (long) this.commandsCapacity * Pointer.POINTER_SIZE);
		}

		long commandIndex = this.commandsSize++;
		if (Pointer.POINTER_SIZE == 4) {
			MemoryUtil.memPutInt(this.commandBuffer + Pointer.POINTER_SIZE * commandIndex, 0);
		} else {
			MemoryUtil.memPutLong(this.commandBuffer + Pointer.POINTER_SIZE * commandIndex, 0L);
		}
	}

	private void putPointer(long dst, long ptr) {
		if (Pointer.POINTER_SIZE == 4) {
			MemoryUtil.memPutInt(dst, (int) ptr);
		} else {
			MemoryUtil.memPutLong(dst, ptr);
		}
	}

	private void pushDynamic(Runnable dynamicInsert) {
		this.align(Pointer.POINTER_SIZE);
		this.ensure(Pointer.POINTER_SIZE);

		long dst = this.offset;
		this.offset += Pointer.POINTER_SIZE;

		this.dynamicInserts.add(() -> {
			this.putPointer(this.nativeBuffer + dst, this.nativeBuffer + this.offset);
			dynamicInsert.run();
		});
	}

	private void flushDynamic() {
		for (int i = 0; i < this.dynamicInserts.size(); i++) {
			Runnable dynamicInsert = this.dynamicInserts.get(i);
			dynamicInsert.run();
		}

		this.dynamicInserts.clear();
	}

	public long serialize(List<ICommand> commands) {
		for (int i = 0, len = commands.size(); i < len; i++) {
			ICommand command = commands.get(i);
			// align all commands to 8, encase it contains pointers
			this.align(8);

			this.pushCommand();
			this.ensure(4);
			this.putInt(command.type());

			switch (command.type()) {
				case CommandTypes.UPDATE_BUFFER: {
					UpdateBufferCommand cmd = (UpdateBufferCommand) command;
					this.ensure(3 * 4 + 8);

					this.putInt(cmd.identifier);
					this.putInt(cmd.dataIdentifier);
					this.putInt(cmd.usage);
					this.putLong(cmd.size);
				}
				break;
				case CommandTypes.UPDATE_TEXTURE: {
					UpdateTextureCommand cmd = (UpdateTextureCommand) command;
					this.ensure(9 * 4);

					this.putInt(cmd.identifier);
					this.putInt(cmd.dataIdentifier);
					this.putInt(cmd.level);
					this.putInt(cmd.x);
					this.putInt(cmd.y);
					this.putInt(cmd.width);
					this.putInt(cmd.height);
					this.putInt(cmd.format);
					this.putInt(cmd.isMutation ? 1 : 0);
				}
				break;
				case CommandTypes.COPY_TEXTURE: {
					CopyTextureCommand cmd = (CopyTextureCommand) command;
					this.ensure(11 * 4);

					this.putInt(cmd.srcTextureIdentifier);
					this.putInt(cmd.dstTextureIdentifier);
					this.putInt(cmd.srcX0);
					this.putInt(cmd.srcY0);
					this.putInt(cmd.srcX1);
					this.putInt(cmd.srcY1);
					this.putInt(cmd.dstX0);
					this.putInt(cmd.dstY0);
					this.putInt(cmd.dstX1);
					this.putInt(cmd.dstY1);
					this.putInt(cmd.filter);
				}
				break;
				case CommandTypes.UPDATE_SAMPLER: {
					UpdateSamplerCommand cmd = (UpdateSamplerCommand) command;
					this.ensure(8 * 4);

					this.putInt(cmd.identifier);
					this.putInt(cmd.minFilter);
					this.putInt(cmd.magFilter);
					this.putInt(cmd.wrapS);
					this.putInt(cmd.wrapT);
					this.putFloat(cmd.minLOD);
					this.putFloat(cmd.maxLOD);
					this.putInt(cmd.maxLevel);
				}
				break;
				case CommandTypes.UPDATE_ATTRIBUTE_DEFINITION: {
					UpdateAttributeDefinitionCommand cmd = (UpdateAttributeDefinitionCommand) command;

					this.ensure(2 * 4);
					this.putInt(cmd.identifier);
					this.putInt(cmd.bufferIndices.length);
					this.pushDynamic(() -> {
						this.ensure(cmd.bufferIndices.length * 4);
						for (int bufferIndex : cmd.bufferIndices) {
							this.putInt(bufferIndex);
						}
					});

					this.ensure(4);
					this.putInt(cmd.strides.length);
					this.pushDynamic(() -> {
						this.ensure(cmd.strides.length * 4);
						for (int stride : cmd.strides) {
							this.putInt(stride);
						}
					});

					this.ensure(4);
					this.putInt(cmd.attributeDefinitions.size());
					this.pushDynamic(() -> {
						for (AttributeIndexDefinition attribDef : cmd.attributeDefinitions) {
							this.ensure(6 * 4 + 8);

							this.putInt(attribDef.index);
							this.putInt(attribDef.size);
							this.putInt(attribDef.type);
							this.putInt(attribDef.normalized ? 1 : 0);
							this.putLong(attribDef.offset);
							this.putInt(attribDef.integerType ? 1 : 0);
							this.putInt(attribDef.bufferIndex);
						}
					});
				}
				break;
				case CommandTypes.CREATE_PROGRAM: {
					CreateProgramCommand cmd = (CreateProgramCommand) command;

					this.ensure(2 * 4);
					this.putInt(cmd.identifier);
					this.putInt(cmd.uniforms.size());
					this.pushDynamic(() -> {
						for (UniformDefinition uniformDefinition : cmd.uniforms) {
							this.ensure(3 * 4);

							this.putInt(uniformDefinition.identifier);
							this.putInt(uniformDefinition.uniformType);
							this.putInt(uniformDefinition.pipelineStages);
							this.pushDynamic(() -> {
								byte[] uniformNameBytes = uniformDefinition.name.getBytes(StandardCharsets.US_ASCII);
								this.ensure(uniformNameBytes.length + 1);
								this.writeASCII(uniformNameBytes);
							});
						}
					});

					this.ensure(4);
					this.putInt(cmd.attributes.size());
					this.pushDynamic(() -> {
						for (ProgramAttribute attribute : cmd.attributes) {
							this.ensure(4);

							this.putInt(attribute.location);
							this.pushDynamic(() -> {
								byte[] attributeNameBytes = attribute.name.getBytes(StandardCharsets.US_ASCII);
								this.ensure(attributeNameBytes.length + 1);
								this.writeASCII(attributeNameBytes);
							});
						}
					});

					this.pushDynamic(() -> {
						byte[] vertexSourceBytes = cmd.vertexSource.getBytes(StandardCharsets.US_ASCII);
						this.ensure(vertexSourceBytes.length + 1);
						this.writeASCII(vertexSourceBytes);
					});

					this.pushDynamic(() -> {
						byte[] fragmentSourceBytes = cmd.fragmentSource.getBytes(StandardCharsets.US_ASCII);
						this.ensure(fragmentSourceBytes.length + 1);
						this.writeASCII(fragmentSourceBytes);
					});
				}
				break;
				case CommandTypes.UPDATE_UNIFORMS: {
					UpdateUniformsCommand cmd = (UpdateUniformsCommand) command;
					this.ensure(2 * 4);

					this.putInt(cmd.programIdentifier);
					this.putInt(cmd.updates.size());
					this.pushDynamic(() -> {
						for (UniformUpdate update : cmd.updates) {
							this.ensure(2 * 4 + update.data.length);

							this.putInt(update.identifier);
							this.putInt(update.uniformType);
							this.pushDynamic(() -> this.putBytes(update.data));
						}
					});
				}
				break;
				case CommandTypes.DELETE_RESOURCE: {
					DeleteCommand cmd = (DeleteCommand) command;
					this.ensure(2 * 4);

					this.putInt(cmd.resourceIdentifier);
					this.putInt(cmd.resourceType);
				}
				break;
				case CommandTypes.CREATE_PIPELINE: {
					CreateRenderPipelineStateCommand cmd = (CreateRenderPipelineStateCommand) command;
					this.ensure(19 * 4);

					this.putInt(cmd.pipelineIdentifier);
					this.putInt(cmd.flags);
					this.putInt(cmd.viewportX);
					this.putInt(cmd.viewportY);
					this.putInt(cmd.viewPortWidth);
					this.putInt(cmd.viewPortHeight);
					this.putInt(cmd.blendEquation);
					this.putInt(cmd.srcColor);
					this.putInt(cmd.dstColor);
					this.putInt(cmd.srcAlpha);
					this.putInt(cmd.dstAlpha);
					this.putInt(cmd.scissorX);
					this.putInt(cmd.scissorY);
					this.putInt(cmd.scissorWidth);
					this.putInt(cmd.scissorHeight);
					this.putInt(cmd.depthFunc);
					this.putInt(cmd.logicOp);
					this.putFloat(cmd.depthBiasConstantFactor);
					this.putFloat(cmd.depthBiasSlopeFactor);
				}
				break;
				case CommandTypes.DRAW: {
					DrawCommand cmd = (DrawCommand) command;
					this.ensure(10 * 4);

					this.putInt(cmd.topology);
					this.putInt(cmd.count);
					this.putInt(cmd.first);
					this.putInt(cmd.elementType);
					this.putInt(cmd.colorTexture);
					this.putInt(cmd.depthTexture);
					this.putInt(cmd.program);
					this.putInt(cmd.renderPipeline);
					this.putInt(cmd.attributesDefinition);
					this.putInt(cmd.elementBufferIdentifier);

					this.ensure(4);
					this.putInt(cmd.buffers.length);
					this.pushDynamic(() -> {
						this.ensure(cmd.buffers.length * 4);
						for (int buffer : cmd.buffers) {
							this.putInt(buffer);
						}
					});

					this.ensure(4);
					this.putInt(cmd.textures.length);
					this.pushDynamic(() -> {
						this.ensure(cmd.textures.length * 4);
						for (int texture : cmd.textures) {
							this.putInt(texture);
						}
					});

					this.ensure(4);
					this.putInt(cmd.samplers.length);
					this.pushDynamic(() -> {
						this.ensure(cmd.samplers.length * 4);
						for (int sampler : cmd.samplers) {
							this.putInt(sampler);
						}
					});
				}
				break;
				case CommandTypes.CLEAR_TEXTURE: {
					ClearTextureCommand cmd = (ClearTextureCommand) command;
					this.ensure(8 * 4);

					this.putInt(cmd.textureIdentifier);
					this.putInt(cmd.textureType);
					this.putFloat(cmd.red);
					this.putFloat(cmd.green);
					this.putFloat(cmd.blue);
					this.putFloat(cmd.alpha);
					this.putFloat(cmd.depth);
					this.putInt(cmd.stencil);
				}
				break;
				case CommandTypes.GET_TEXTURE: {
					GetTextureCommand cmd = (GetTextureCommand) command;
					this.ensure(6 * 4);

					this.putInt(cmd.textureIdentifier);
					this.putInt(cmd.x);
					this.putInt(cmd.y);
					this.putInt(cmd.width);
					this.putInt(cmd.height);
					this.putInt(cmd.imageDstDataIdentifier);
				}
				break;
				case CommandTypes.DATA: {
					DataCommand cmd = (DataCommand) command;
					this.ensure(4 + 2 * 8);

					this.putInt(cmd.identifier);
					this.putLong(cmd.size);
					this.putLong(cmd.data);
				}
			}

			this.flushDynamic();
		}

		this.commandsFinish();

		this.offset = 0;
		this.commandsSize = 0;
		return this.commandBuffer;
	}

	public void writeASCII(byte[] stringBytes) {
		try {
			this.putBytes(stringBytes);
			this.zeroByte();
			// keep atleast 4 byte alignment
			this.align(4);
		} catch (Throwable err) {
			throw new RuntimeException(err);
		}
	}

	public List<ICommand> readbackDeletions(long sizePointer) {
		long size = MemoryUtil.memGetLong(sizePointer);
		long start = MemoryUtil.memGetLong(sizePointer + 8L);

		List<ICommand> commands = this.clientBoundCommands;
		for (long i = 0; i < size; i++) {
			long structBegin = start + i * 12L;

			DeleteCommand deleteCommand = new DeleteCommand();
			int commandType = MemoryUtil.memGetInt(structBegin);
			if (commandType != CommandTypes.DELETE_RESOURCE) {
				throw new RuntimeException("Expected delete command type instead got: " + commandType);
			}

			deleteCommand.resourceIdentifier = MemoryUtil.memGetInt(structBegin + 4L);
			deleteCommand.resourceType = MemoryUtil.memGetInt(structBegin + 8L);

			commands.add(deleteCommand);
		}

		return commands;
	}
}
