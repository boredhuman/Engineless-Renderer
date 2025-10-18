package dev.boredhuman.external;

import com.sun.jna.Function;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import dev.boredhuman.Renderer;
import dev.boredhuman.commands.ICommand;
import org.lwjgl.glfw.GLFWNativeWin32;

import java.util.List;

public class NativeRenderer implements Renderer {
	private final Function initFunction;
	private final Function resizeFunction;
	private final Function exchangeFunction;
	private final Function presentFunction;
	private final NativeCommandDispatcher nativeCommandDispatcher = new NativeCommandDispatcher();

	public NativeRenderer(String libraryName) {
		NativeLibrary library = NativeLibrary.getInstance(libraryName);
		this.initFunction = library.getFunction("init");
		this.resizeFunction = library.getFunction("resize");
		this.exchangeFunction = library.getFunction("exchange");
		this.presentFunction = library.getFunction("present");
	}

	@Override
	public boolean init(long glfwWindow, int width, int height) {
		long hwnd = GLFWNativeWin32.glfwGetWin32Window(glfwWindow);
		return this.initFunction.invokeInt(new Object[] { Pointer.createConstant(hwnd), width, height }) != 0;
	}

	@Override
	public void resize(int width, int height) {
		this.resizeFunction.invokeVoid(new Object[] { width, height });
	}

	@Override
	public List<ICommand> exchange(List<ICommand> commands) {
		long commandsOut = this.nativeCommandDispatcher.serialize(commands);
		Pointer deleteSizePointer = this.exchangeFunction.invokePointer(new Object[] { commandsOut });
		return this.nativeCommandDispatcher.readbackDeletions(Pointer.nativeValue(deleteSizePointer));
	}

	@Override
	public void present(long window) {
		this.presentFunction.invokeVoid(null);
	}
}
