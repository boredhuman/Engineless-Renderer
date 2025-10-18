package dev.boredhuman;

public class ApplicationMain {
	public static void main(String[] args) {
		String libName = args.length > 0 ? args[0] : null;
		Application application = new Application(libName);
		application.run();
	}
}
