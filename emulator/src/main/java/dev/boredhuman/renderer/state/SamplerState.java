package dev.boredhuman.renderer.state;

import dev.boredhuman.commands.DeleteCommand;
import dev.boredhuman.commands.UpdateSamplerCommand;
import dev.boredhuman.renderer.ObjectIdentifier;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.objects.TextureObject;
import dev.boredhuman.types.ResourceTypes;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class SamplerState {
	private static int SAMPLER_ID = 10;
	private static final Map<SamplerObject, SamplerAndId> LIVE_SAMPLER_STATES = new LinkedHashMap<>(16, 0.75F, true);

	public static int prepareSampler(int index) {
		TextureObject textureObject = TextureState.TEXTURE_UNITS[index].getTextureBinding2D();
		if (textureObject == null) {
			return 0;
		}

		SamplerObject samplerObject = textureObject.samplerObject;

		// fast path
		if (samplerObject.identifier != null && samplerObject.identifier.isValid()) {
			return samplerObject.identifier.get();
		}

		SamplerAndId samplerAndId = SamplerState.LIVE_SAMPLER_STATES.get(samplerObject);
		if (samplerAndId != null) {
			samplerAndId.samplerObject.lastUsed = Renderer.FRAME_COMPLETE_TIME;
			samplerObject.identifier = samplerAndId.samplerObject.identifier;
			return samplerAndId.identifier.get();
		}

		samplerAndId = new SamplerAndId(samplerObject.copy(), new ObjectIdentifier(SamplerState.SAMPLER_ID++));
		samplerAndId.samplerObject.identifier = samplerAndId.identifier;

		// bind the sampler identifier to setup the fast path
		samplerObject.identifier = samplerAndId.identifier;

		SamplerState.LIVE_SAMPLER_STATES.put(samplerAndId.samplerObject, samplerAndId);

		UpdateSamplerCommand updateSamplerCommand = new UpdateSamplerCommand();

		updateSamplerCommand.identifier = samplerAndId.identifier.get();
		samplerObject.get(updateSamplerCommand);

		Renderer.addCommand(updateSamplerCommand);

		samplerAndId.samplerObject.lastUsed = Renderer.FRAME_COMPLETE_TIME;
		return samplerAndId.identifier.get();
	}

	public static void cleanup() {
		Iterator<Map.Entry<SamplerObject, SamplerAndId>> samplerIt = SamplerState.LIVE_SAMPLER_STATES.entrySet().iterator();

		long currentFrame = Renderer.FRAME_COMPLETE_TIME;

		while (samplerIt.hasNext()) {
			Map.Entry<SamplerObject, SamplerAndId> samplerAndIdEntry = samplerIt.next();
			SamplerAndId samplerAndId = samplerAndIdEntry.getValue();

			if (currentFrame - samplerAndId.samplerObject.lastUsed > Renderer.CACHE_LIFETIME) {
				samplerIt.remove();

				DeleteCommand deleteCommand = new DeleteCommand();
				deleteCommand.resourceType = ResourceTypes.SAMPLER;
				deleteCommand.resourceIdentifier = samplerAndId.identifier.get();
				Renderer.addCommand(deleteCommand);

				// invalidate the identifier so old id's aren't used
				samplerAndId.identifier.invalidate();
			} else {
				break;
			}
		}
	}

	private static class SamplerAndId {
		final SamplerObject samplerObject;
		final ObjectIdentifier identifier;

		public SamplerAndId(SamplerObject samplerObject, ObjectIdentifier identifier) {
			this.samplerObject = samplerObject;
			this.identifier = identifier;
		}
	}
}
