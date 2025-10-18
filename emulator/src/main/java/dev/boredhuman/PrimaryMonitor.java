package dev.boredhuman;

import dev.boredhuman.commands.ICommand;
import dev.boredhuman.commands.UpdateClientCommand;
import dev.boredhuman.renderer.EmptyCommandHandler;
import dev.boredhuman.types.client.MonitorState;
import org.lwjgl.glfw.GLFWVidMode;
import sun.misc.Unsafe;

import java.util.Collections;
import java.util.List;

public class PrimaryMonitor {
	public static final PrimaryMonitor INSTANCE = new PrimaryMonitor();

	public final int width;
	public final int height;
	public final long handle;
	public final int redBits = 8;
	public final int greenBits = 8;
	public final int blueBits = 8;
	public final int refreshRate = 60;
	public final GLFWVidMode.Buffer modes;
	public final GLFWVidMode currentMode;

	public PrimaryMonitor() {
		if (ICommandHandler.COMMAND_HANDLER_REFERENCE.commandHandler == null) {
			System.out.println("Using empty command handler");
			ICommandHandler.COMMAND_HANDLER_REFERENCE.commandHandler = new EmptyCommandHandler();
		}

		List<ICommand> exchange = ICommandHandler.COMMAND_HANDLER_REFERENCE.commandHandler.exchange(Collections.emptyList());
		UpdateClientCommand updateHardwareInfo = (UpdateClientCommand) exchange.get(0);
		MonitorState monitorState = (MonitorState) updateHardwareInfo.clientData;

		this.width = monitorState.monitorWidth;
		this.height = monitorState.monitorHeight;
		this.handle = MemoryObjectManager.store(this);

		this.modes = new GLFWVidMode.Buffer(1);
		long address = this.modes.address();
		this.currentMode = new GLFWVidMode(address);

		Unsafe unsafe = UnsafeProvider.UNSAFE;
		unsafe.putInt(address, this.width);
		unsafe.putInt(address + 4L, this.height);
		unsafe.putInt(address + 8L, this.redBits);
		unsafe.putInt(address + 12L, this.greenBits);
		unsafe.putInt(address + 16L, this.blueBits);
		unsafe.putInt(address + 20L, this.refreshRate);
	}
}
