package dev.boredhuman.renderer.objects;

import dev.boredhuman.commands.CreateProgramCommand;
import dev.boredhuman.commands.UpdateUniformsCommand;
import dev.boredhuman.renderer.Converter;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.state.ProgramState;
import dev.boredhuman.renderer.uniforms.AbstractUniform;
import dev.boredhuman.renderer.uniforms.UniformUtil;
import dev.boredhuman.types.PipelineStages;
import dev.boredhuman.types.ProgramAttribute;
import dev.boredhuman.types.UniformDefinition;
import dev.boredhuman.types.UniformUpdate;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProgramObject {
	// matches // coments and /**/ comments
	public static final String COMMENTS_PATTERN = "(?s)//.*?$|/\\*.*?\\*/";
	// matches uniform type name[size];
	public static final Pattern UNIFORM_PATTERN = Pattern.compile("uniform\\s+(?<type>\\w+)\\s+(?<name>\\w+)(?<array>\\s*\\[\\s*[^]]+\\s*])?\\s*;");

	public int uniformId;
	public ShaderObject vertexShader;
	public ShaderObject fragmentShader;
	public final Map<CharSequence, Integer> attributeLocations = new HashMap<>();
	public final Map<String, Integer> uniformNameMap = new HashMap<>();
	public final Map<Integer, UniformObject> uniforms = new HashMap<>();
	private AbstractUniform[] allUniformsHandle;
	private int maybeDirtyMasks = 0;
	public boolean live;

	public void link() {
		this.computeUniforms(this.vertexShader.source, PipelineStages.VERTEX);
		this.computeUniforms(this.fragmentShader.source, PipelineStages.FRAGMENT);

		this.allUniformsHandle = this.uniforms.values().stream().map(e -> e.handle).toArray(AbstractUniform[]::new);
		for (int i = 0, len = this.allUniformsHandle.length; i < len; i++) {
			this.allUniformsHandle[i].index = i;
			this.maybeDirtyMasks |= (1 << i);
		}
		if (this.allUniformsHandle.length > 31) {
			throw new RuntimeException("Add support for more than 32 uniforms");
		}
	}

	@SuppressWarnings("unchecked")
	public <T extends AbstractUniform> T getUniformForUpdate(int location) {
		ProgramObject programObject = ProgramState.getBoundProgram();

		T uniform =  (T) programObject.uniforms.get(location).handle;
		this.markDirty(uniform);
		return uniform;
	}

	public void markDirty(AbstractUniform uniform) {
		this.maybeDirtyMasks |= (1 << uniform.index);
	}

	public int getAttributeLocation(CharSequence name) {
		Integer location = this.attributeLocations.get(name);

		if (location != null) {
			return location;
		} else {
			Collection<Integer> usedLocations = this.attributeLocations.values();
			if (usedLocations.isEmpty()) {
				this.attributeLocations.put(name, 0);
				return 0;
			} else {
				int index = 0;
				boolean found = false;
				while (!found) {
					if (!usedLocations.contains(index)) {
						found = true;
					} else {
						index++;
					}
				}

				this.attributeLocations.put(name, index);
				return index;
			}
		}
	}

	public void computeUniforms(String shaderSource, int pipelineStage) {
		String commentsRemoved = shaderSource.replaceAll(ProgramObject.COMMENTS_PATTERN, "");

		Matcher matcher = ProgramObject.UNIFORM_PATTERN.matcher(commentsRemoved);

		while (matcher.find()) {
			String name = matcher.group("name");
			// shared uniforms
			Integer existingIdentifier = this.uniformNameMap.get(name);
			if (existingIdentifier != null) {
				UniformObject existingUniform = this.uniforms.get(existingIdentifier);
				existingUniform.pipelineStages |= pipelineStage;
				continue;
			}

			String type = matcher.group("type");
			String array = matcher.group("array");

			if (array != null) {
				array = array.trim();
				if (!array.isEmpty()) {
					throw new RuntimeException(String.format("Array uniforms not supported %s\n", array));
				}
			}

			int id = this.uniformId++;
			AbstractUniform handle = UniformUtil.getUniform(type);
			handle.setidentifier(id);
			UniformObject uniformObject = new UniformObject(name, type, id, pipelineStage, handle);

			this.uniformNameMap.put(uniformObject.name, uniformObject.identifier);
			this.uniforms.put(uniformObject.identifier, uniformObject);
		}
	}

	public void create() {
		CreateProgramCommand createProgramCommand = new CreateProgramCommand();
		createProgramCommand.vertexSource = this.vertexShader.source;
		createProgramCommand.fragmentSource = this.fragmentShader.source;
		createProgramCommand.identifier = ProgramState.BOUND_PROGRAM;

		List<ProgramAttribute> programAttributes = new ArrayList<>();

		for (Map.Entry<CharSequence, Integer> attributeNameLocation : this.attributeLocations.entrySet()) {
			ProgramAttribute programAttribute = new ProgramAttribute();
			programAttribute.name = attributeNameLocation.getKey().toString();
			programAttribute.location = attributeNameLocation.getValue();

			programAttributes.add(programAttribute);
		}

		createProgramCommand.attributes = programAttributes;

		List<UniformDefinition> uniformDefinitions = new ArrayList<>();

		for (Map.Entry<Integer, UniformObject> identifierUniform : this.uniforms.entrySet()) {
			UniformObject uniformObject = identifierUniform.getValue();

			UniformDefinition uniformDefinition = new UniformDefinition();
			uniformDefinition.identifier = uniformObject.identifier;
			uniformDefinition.name = uniformObject.name;
			uniformDefinition.uniformType = Converter.convertToUniformConstant(uniformObject.type);
			uniformDefinition.pipelineStages = uniformObject.pipelineStages;

			uniformDefinitions.add(uniformDefinition);
		}

		createProgramCommand.uniforms = uniformDefinitions;

		Renderer.addCommand(createProgramCommand);
	}

	public void prepareUniforms() {
		List<UniformUpdate> uniformUpdates = null;

		int maybeDirty = this.maybeDirtyMasks;
		for (int i = 0, len = Integer.bitCount(maybeDirty); i < len; i++) {
			int currentSelection = Integer.lowestOneBit(maybeDirty);
			int index = Integer.numberOfTrailingZeros(currentSelection);

			maybeDirty &= ~currentSelection;

			AbstractUniform uniform = this.allUniformsHandle[index];

			if (uniform.isDirty()) {
				UniformUpdate uniformUpdate = new UniformUpdate();
				uniformUpdate.identifier = uniform.identifier;
				uniformUpdate.uniformType = uniform.uniformType();
				uniform.copy(uniformUpdate);
				uniform.update();

				if (uniformUpdates == null) {
					uniformUpdates = new ArrayList<>(len);
				}

				uniformUpdates.add(uniformUpdate);
			}
		}
		this.maybeDirtyMasks = 0;

		if (uniformUpdates == null) {
			return;
		}

		UpdateUniformsCommand updateUniformsCommand = new UpdateUniformsCommand();
		updateUniformsCommand.programIdentifier = ProgramState.BOUND_PROGRAM;
		updateUniformsCommand.updates = uniformUpdates;

		Renderer.addCommand(updateUniformsCommand);
	}
}
