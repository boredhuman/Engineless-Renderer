package dev.boredhuman.launcher;

import dev.boredhuman.AssetFetcher;

import java.io.File;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;
import java.util.stream.Stream;

public class SimpleLauncher extends URLClassLoader {

	private static URL findEmulatorJar() {
		try {
			Class<?> klass = Class.forName("dev.boredhuman.renderer.Renderer", false, SimpleLauncher.class.getClassLoader());
			return klass.getProtectionDomain().getCodeSource().getLocation();
		} catch (Throwable err) {
			throw new RuntimeException("Failed to find emulator jar", err);
		}
	}

	public static void boot() {
		SimpleLauncher.findEmulatorJar();

		List<File> files = AssetFetcher.download("1.17");

		URL[] urls = Stream.concat(files.stream().filter(f -> !f.getName().contains("lwjgl")).map(f -> {
			try {
				return f.toURI().toURL();
			} catch (MalformedURLException e) {
				throw new RuntimeException(e);
			}
		}), Stream.of(SimpleLauncher.findEmulatorJar())).toArray(URL[]::new);

		SimpleLauncher classLoader = new SimpleLauncher(urls);

		Thread.currentThread().setContextClassLoader(classLoader);

		try {
			Class<?> klass = Class.forName("net.minecraft.client.main.Main", true, classLoader);
			Method main = klass.getDeclaredMethod("main", String[].class);

			main.invoke(null, (Object) new String[] {
				"--username", "DevUser",
				"--uuid", "00000000-0000-0000-0000-000000000000",
				"--accessToken", "0",
				"--userType", "legacy",
				"--userProperties", "{}",
				"--version", "1.17",
				"--gameDir", new File("run").getAbsolutePath()
			});
		} catch (Throwable err) {
			throw new RuntimeException(err);
		}
	}

	public SimpleLauncher(URL[] urls) {
		super(urls);
	}

	@Override
	protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
		Class<?> klass = this.findLoadedClass(name);

		if (klass == null) {
			try {
				klass = this.findClass(name);
			} catch (Throwable ignored) {
				klass = super.loadClass(name, resolve);
			}
		}

		if (resolve) {
			this.resolveClass(klass);
		}

		return klass;
	}
}
