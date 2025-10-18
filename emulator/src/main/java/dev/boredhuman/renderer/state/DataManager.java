package dev.boredhuman.renderer.state;

import dev.boredhuman.UnsafeProvider;
import dev.boredhuman.commands.DataCommand;
import dev.boredhuman.renderer.Renderer;

import java.util.HashMap;
import java.util.Map;

public class DataManager {
	public static final Map<Integer, Long> DATA_OBJECTS = new HashMap<>();
	public static int IDENTIFIER = 1;
	public static int LAST_FREE = 0;

	public static int add(long data, long size) {
		DataCommand dataCommand = DataManager.createDataCommand(data, size);

		DataManager.DATA_OBJECTS.put(dataCommand.identifier, dataCommand.data);

		Renderer.addCommand(dataCommand);

		return dataCommand.identifier;
	}

	public static DataCommand createDataCommand(long data, long size) {
		DataCommand dataCommand = new DataCommand();
		dataCommand.data = data;
		dataCommand.size = size;
		dataCommand.identifier = DataManager.IDENTIFIER++;

		return dataCommand;
	}

	public static void free(int identifier) {
		Long address = DataManager.DATA_OBJECTS.remove(identifier);

		if (address == null) {
			throw new RuntimeException(String.format("Tried to free non existent data object %d\n", identifier));
		}

		UnsafeProvider.freeMemory(address);
		DataManager.LAST_FREE = identifier;
	}
}
