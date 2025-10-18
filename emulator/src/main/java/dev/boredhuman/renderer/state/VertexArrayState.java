package dev.boredhuman.renderer.state;

import dev.boredhuman.commands.UpdateAttributeDefinitionCommand;
import dev.boredhuman.renderer.Converter;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.objects.VertexArrayObject;
import dev.boredhuman.types.AttributeIndexDefinition;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VertexArrayState {
	public static int VERTEX_ARRAY_STATE_IDS = 0;
	public static final Map<Integer, VertexArrayObject> VERTEX_ARRAY_MAP = new HashMap<>();
	public static int BOUND_VAO = 0;
	private static int LAST_VAO_ID;
	private static VertexArrayObject LAST_VAO;
	private static int ATTRIBUTE_DEFINITIONS_INDEX = 1;
	private static final Map<AttributesCacheKey, Integer> LIVE_DEFINITIONS = new HashMap<>();

	public static int createVertexArray() {
		int id = VertexArrayState.VERTEX_ARRAY_STATE_IDS++;

		VertexArrayState.VERTEX_ARRAY_MAP.put(id, new VertexArrayObject());

		return id;
	}

	public static void boundElementBuffer(int buffer) {
		VertexArrayObject boundVAO = VertexArrayState.getBoundVAO();
		if (boundVAO == null) {
			return;
		}
		boundVAO.elementBuffer = buffer;
	}

	public static void vertexAttribPointer(int index, int size, int type, boolean normalized, int stride, long pointer, boolean integer) {
		VertexArrayObject vertexArrayObject = VertexArrayState.getBoundVAO();

		VertexArrayObject.VertexAttribSlot slot = vertexArrayObject.getSlot(index);

		slot.size = size;
		slot.type = type;
		slot.normalized = normalized;
		slot.offset = pointer;
		slot.integer = integer;

		vertexArrayObject.shouldCheck |= slot.isDirty();
		int existingBuffer = vertexArrayObject.buffers[index];
		int existingStride = vertexArrayObject.strides[index];
		int buffer = BufferState.ARRAY_BUFFER_BINDING;

		vertexArrayObject.strides[index] = stride;
		vertexArrayObject.shouldCheckBuffers |= existingStride != stride;

		vertexArrayObject.buffers[index] = buffer;
		vertexArrayObject.shouldCheckBuffers |= existingBuffer != buffer;
	}

	public static void setVertexArrayEnabled(int index, boolean enabled) {
		VertexArrayObject boundVAO = VertexArrayState.getBoundVAO();
		if (enabled) {
			boundVAO.enableSlot(index);
		} else {
			boundVAO.disableSlot(index);
		}
	}

	public static void deleteVertexArray(int vertexArray) {
		VertexArrayState.VERTEX_ARRAY_MAP.remove(vertexArray);
	}

	public static void bindVertexArray(int vertexArray) {
		VertexArrayState.BOUND_VAO = vertexArray;
	}

	public static int prepare() {
		VertexArrayObject vao = VertexArrayState.getBoundVAO();

		if (!vao.shouldCheck && !vao.shouldCheckBuffers) {
			return vao.liveIdentifier;
		}

		int enabledSlotsBuffers = vao.enabledSlots;
		int[] buffers = vao.buffers;
		int[] bufferStrides = vao.strides;

		int[] uniqueBuffers = new int[Integer.bitCount(vao.enabledSlots)];
		int[] uniqueBuffersStride = new int[uniqueBuffers.length];

		int[] bindingPoints = new int[uniqueBuffers.length];
		int[] bufferIndices = new int[uniqueBuffers.length];
		int bindingIndex = 0;

		for (int i = 0, len = Integer.numberOfTrailingZeros(Integer.highestOneBit(enabledSlotsBuffers)) + 1; i < len; i++) {
			if ((enabledSlotsBuffers & (1 << i)) == 0) {
				continue;
			}

			int buffer = buffers[i];
			int stride = bufferStrides[i];

			boolean found = false;
			for (int j = 0; j < bindingIndex; j++) {
				if (uniqueBuffers[j] == buffer && uniqueBuffersStride[j] == stride) {
					bindingPoints[i] = j;
					found = true;
					break;
				}
			}

			if (!found) {
				bufferIndices[bindingIndex] = i;
				bindingPoints[i] = bindingIndex;

				uniqueBuffersStride[bindingIndex] = stride;
				uniqueBuffers[bindingIndex++] = buffer;
			}
		}

		int[] bufferIndicesCompact = Arrays.copyOf(bufferIndices, bindingIndex);
		int[] bufferStridesCompact = Arrays.copyOf(bufferStrides, bindingIndex);

		vao.shouldCheckBuffers = false;

		if (!vao.shouldCheck && Arrays.equals(vao.currentBufferIndices, bufferIndicesCompact) && Arrays.equals(vao.currentBufferStrides, bufferStridesCompact)) {
			return vao.liveIdentifier;
		}

		vao.currentBufferIndices = bufferIndicesCompact;
		vao.currentBufferStrides = bufferStridesCompact;

		vao.shouldCheck = false;

		List<AttributeIndexDefinition> attributeIndexDefinitionList = new ArrayList<>(Integer.bitCount(vao.enabledSlots));

		int enabledSlots = vao.enabledSlots;
		for (int i = 0, len = Integer.bitCount(enabledSlots); i < len; i++) {
			int currentSelection = Integer.lowestOneBit(enabledSlots);
			int index = Integer.numberOfTrailingZeros(currentSelection);

			enabledSlots &= ~currentSelection;

			VertexArrayObject.VertexAttribSlot slot = vao.getSlot(index);

			slot.swap();

			AttributeIndexDefinition attributeIndexDefinition = new AttributeIndexDefinition();

			attributeIndexDefinition.index = i;
			attributeIndexDefinition.size = slot.size;
			attributeIndexDefinition.type = Converter.convertPrimitiveType(slot.type);
			attributeIndexDefinition.normalized = slot.normalized;
			attributeIndexDefinition.integerType = slot.integer;
			attributeIndexDefinition.offset = slot.offset;
			attributeIndexDefinition.bufferIndex = bindingPoints[i];

			attributeIndexDefinitionList.add(attributeIndexDefinition);
		}

		AttributesCacheKey attributesCacheKey = new AttributesCacheKey(bufferIndicesCompact, bufferStridesCompact, attributeIndexDefinitionList);
		Integer existingDefinition = VertexArrayState.LIVE_DEFINITIONS.get(attributesCacheKey);

		if (existingDefinition != null) {
			vao.liveIdentifier = existingDefinition;
			return existingDefinition;
		}

		int definitionIdentifier = VertexArrayState.ATTRIBUTE_DEFINITIONS_INDEX++;
		vao.liveIdentifier = definitionIdentifier;

		VertexArrayState.LIVE_DEFINITIONS.put(attributesCacheKey, definitionIdentifier);

		UpdateAttributeDefinitionCommand updateAttributeDefinition = new UpdateAttributeDefinitionCommand();
		updateAttributeDefinition.bufferIndices = bufferIndicesCompact;
		updateAttributeDefinition.strides = bufferStridesCompact;
		updateAttributeDefinition.attributeDefinitions = attributeIndexDefinitionList;
		updateAttributeDefinition.identifier = definitionIdentifier;

		Renderer.addCommand(updateAttributeDefinition);

		return definitionIdentifier;
	}

	public static int getElementBuffer() {
		return VertexArrayState.getBoundVAO().elementBuffer;
	}

	public static int[] getBuffers() {
		return VertexArrayState.getBoundVAO().buffers;
	}

	public static VertexArrayObject getBoundVAO() {
		if (VertexArrayState.BOUND_VAO == VertexArrayState.LAST_VAO_ID) {
			return VertexArrayState.LAST_VAO;
		}

		VertexArrayState.LAST_VAO_ID = VertexArrayState.BOUND_VAO;

		return VertexArrayState.LAST_VAO = VertexArrayState.VERTEX_ARRAY_MAP.get(VertexArrayState.BOUND_VAO);
	}

	public static class AttributesCacheKey {
		final int[] bufferIndices;
		final int[] strides;
		final List<AttributeIndexDefinition> attributeIndexDefinitionList;

		public AttributesCacheKey(int[] bufferIndices, int[] strides, List<AttributeIndexDefinition> attributeIndexDefinitionList) {
			this.bufferIndices = bufferIndices;
			this.strides = strides;
			this.attributeIndexDefinitionList = attributeIndexDefinitionList;
		}

		public int hashAttribute(AttributeIndexDefinition attribute) {
			int result = attribute.index;
			result = 31 * result + attribute.size;
			result = 31 * result + attribute.type;
			result = 31 * result + Boolean.hashCode(attribute.normalized);
			result = 31 * result + Long.hashCode(attribute.offset);
			result = 31 * result + Boolean.hashCode(attribute.integerType);
			result = 31 * result + attribute.bufferIndex;
			return result;
		}

		private int hashAllAttributes() {
			int hashCode = 1;
			for (AttributeIndexDefinition e : this.attributeIndexDefinitionList) {
				hashCode = 31 * hashCode + (e == null ? 0 : e.hashCode());
			}
			return hashCode;
		}

		private boolean attributesEquals(List<AttributeIndexDefinition> others) {
			if (others.size() != this.attributeIndexDefinitionList.size()) {
				return false;
			}

			for (int i = 0, len = this.attributeIndexDefinitionList.size(); i < len; i++) {
				AttributeIndexDefinition thisAttrib = this.attributeIndexDefinitionList.get(i);
				AttributeIndexDefinition otherAttrib = others.get(i);

				if (thisAttrib.index != otherAttrib.index) {
					return false;
				}

				if (thisAttrib.size != otherAttrib.size) {
					return false;
				}

				if (thisAttrib.type != otherAttrib.type) {
					return false;
				}

				if (thisAttrib.normalized != otherAttrib.normalized) {
					return false;
				}

				if (thisAttrib.offset != otherAttrib.offset) {
					return false;
				}

				if (thisAttrib.integerType != otherAttrib.integerType) {
					return false;
				}

				if (thisAttrib.bufferIndex != otherAttrib.bufferIndex) {
					return false;
				}
			}

			return true;
		}

		@Override
		public boolean equals(Object obj) {
			if (!(obj instanceof AttributesCacheKey)) {
				return false;
			}

			AttributesCacheKey other = (AttributesCacheKey) obj;

			return Arrays.equals(this.bufferIndices, other.bufferIndices) && Arrays.equals(this.strides, other.strides) && this.attributesEquals(other.attributeIndexDefinitionList);
		}

		@Override
		public int hashCode() {
			int result = Arrays.hashCode(this.bufferIndices);
			result = 31 * result + Arrays.hashCode(this.strides);
			result = 31 * result + this.hashAllAttributes();
			return result;
		}
	}
}
