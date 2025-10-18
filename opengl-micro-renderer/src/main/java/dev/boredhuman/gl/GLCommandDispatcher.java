package dev.boredhuman.gl;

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
import dev.boredhuman.types.CommandTypes;
import dev.boredhuman.types.ResourceTypes;

import java.util.List;

public class GLCommandDispatcher {
	private final GLRenderer renderer;

	public GLCommandDispatcher(GLRenderer renderer) {
		this.renderer = renderer;
	}

	public void processCommands(List<ICommand> commands) {
		GLRenderer renderer = this.renderer;

		for (ICommand command : commands) {
			switch (command.type()) {
				case CommandTypes.UPDATE_BUFFER:
					renderer.bufferManager.update((UpdateBufferCommand) command);
					break;
				case CommandTypes.UPDATE_TEXTURE:
					renderer.textureManager.updateTexture((UpdateTextureCommand) command);
					break;
				case CommandTypes.UPDATE_SAMPLER:
					renderer.samplerManager.add((UpdateSamplerCommand) command);
					break;
				case CommandTypes.UPDATE_ATTRIBUTE_DEFINITION:
					renderer.attributeDefinitionManager.add(((UpdateAttributeDefinitionCommand) command));
					break;
				case CommandTypes.CREATE_PROGRAM:
					renderer.programManager.createProgram((CreateProgramCommand) command);
					break;
				case CommandTypes.UPDATE_UNIFORMS:
					renderer.programManager.updateUniforms((UpdateUniformsCommand) command);
					break;
				case CommandTypes.DELETE_RESOURCE:
					this.processDeleteCommand((DeleteCommand) command);
					break;
				case CommandTypes.CREATE_PIPELINE:
					renderer.pipelineManager.add((CreateRenderPipelineStateCommand) command);
					break;
				case CommandTypes.DRAW:
					renderer.drawHandler.draw((DrawCommand) command);
					break;
				case CommandTypes.CLEAR_TEXTURE:
					renderer.textureManager.clear((ClearTextureCommand) command);
					break;
				case CommandTypes.GET_TEXTURE:
					renderer.textureManager.processGetTextureCommand((GetTextureCommand) command);
					break;
				case CommandTypes.COPY_TEXTURE:
					renderer.textureManager.processCopyTextureCommand((CopyTextureCommand) command);
					break;
				case CommandTypes.DATA:
					renderer.dataManager.addClientData((DataCommand) command);
					break;
				default:
					throw new RuntimeException("Unsupported command type: " + command.type());
			}
		}
	}

	private void processDeleteCommand(DeleteCommand deleteCommand) {
		GLRenderer renderer = this.renderer;
		int resourceIdentifier = deleteCommand.resourceIdentifier;

		switch (deleteCommand.resourceType) {
			case ResourceTypes.BUFFER:
				renderer.bufferManager.delete(resourceIdentifier);
				break;
			case ResourceTypes.TEXTURE:
				renderer.textureManager.deleteTexture(resourceIdentifier);
				break;
			case ResourceTypes.ATTRIBUTE_DEFINITION:
				renderer.attributeDefinitionManager.delete(resourceIdentifier);
				break;
			case ResourceTypes.PROGRAM:
				renderer.programManager.deleteProgram(resourceIdentifier);
				break;
			case ResourceTypes.PIPELINE:
				renderer.pipelineManager.delete(resourceIdentifier);
				break;
			case ResourceTypes.SAMPLER:
				renderer.samplerManager.delete(resourceIdentifier);
				break;
			default:
				throw new RuntimeException(String.format("Unsupported resource deletion type %d\n", deleteCommand.resourceType));
		}
	}
}
