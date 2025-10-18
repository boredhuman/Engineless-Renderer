package dev.boredhuman;

import dev.boredhuman.commands.ICommand;

import java.util.List;

public interface Renderer {
	boolean init(long glfwWindow, int width, int height);

	void resize(int width, int height);

	List<ICommand> exchange(List<ICommand> commands);

	void present(long window);
}
