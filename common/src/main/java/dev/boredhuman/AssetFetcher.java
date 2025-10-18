package dev.boredhuman;

import dev.boredhuman.types.Action;
import dev.boredhuman.types.LaunchData;
import dev.boredhuman.types.Library;
import dev.boredhuman.types.Version;
import dev.boredhuman.types.VersionInfo;
import dev.boredhuman.util.Downloader;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AssetFetcher {
	public static List<File> download(String targetVersion) {
		File holder = AssetFetcher.getVersionBaseDirectory(targetVersion);

		if (holder.exists()) {
			System.out.printf("Assets already downloaded for %s\n", targetVersion);
			File[] files = holder.listFiles();
			if (files == null) {
				throw new RuntimeException(String.format("Existing but empty version directory %s\n", targetVersion));
			}

			return Arrays.asList(files);
		}

		LaunchData launchData = Downloader.downloadJson("https://launchermeta.mojang.com/mc/game/version_manifest.json", LaunchData.class);

		List<Version> list = launchData.versions.stream().filter(e -> targetVersion.equals(e.id)).collect(Collectors.toList());
		if (list.isEmpty()) {
			System.out.printf("Could not find target version %s\n", targetVersion);
			return null;
		}

		if (list.size() > 1) {
			System.out.printf("Too many targets %d\n", list.size());
			return null;
		}

		System.out.printf("found version %s\n", targetVersion);

		VersionInfo versionInfo = Downloader.downloadJson(list.get(0).url, VersionInfo.class);

		List<Library> downloadLibs = versionInfo.libraries.stream().filter(e -> {
			if (e.rules == null || e.rules.isEmpty()) {
				return true;
			} else {
				// collect
				// if not linux but allows
				// if linux but disallows
				// want this list to be empty
				return e.rules.stream().noneMatch(rule -> rule.os != null
					&& ((!"linux".equals(rule.os.name.osName()) && rule.action == Action.ALLOW) || ("linux".equals(rule.os.name.osName()) && rule.action == Action.DISALLOW)));
			}
		}).collect(Collectors.toList());

		downloadLibs.removeIf(e -> e.downloads.artifact == null);

		if (!holder.getParentFile().exists() && !holder.getParentFile().mkdirs()) {
			System.out.println("failed to make libraries folder");
			return null;
		}

		if (!holder.exists() && !holder.mkdir()) {
			System.out.println("failed to make version lib folder");
			return null;
		}

		downloadLibs.stream().parallel().forEach(
			lib -> {
				File jarFile = new File(holder, AssetFetcher.simplePath(lib.downloads.artifact.path));

				if (jarFile.exists()) {
					System.out.printf("%s already exists skipping\n", lib.name);
					return;
				}
				Downloader.downloadToFile(lib.downloads.artifact.url, jarFile);
				System.out.printf("finished downloading %s\n", lib.name);
			}
		);

		List<File> allFiles = new ArrayList<>();

		downloadLibs.forEach(e -> allFiles.add(new File(holder, AssetFetcher.simplePath(e.downloads.artifact.path))));

		File clientJar = new File(holder, "client_" + targetVersion + ".jar");

		allFiles.add(clientJar);

		if (clientJar.exists()) {
			System.out.println("client jar already exists");
		} else {
			Downloader.downloadToFile(versionInfo.downloads.client.url, clientJar);
		}

		return allFiles;
	}

	public static File getProjectBaseDirectory() {
		File projectBase = new File("").getAbsoluteFile();
		boolean found = false;
		for (int i = 0; i < 10; i++) {
			if (!projectBase.getName().equals("LauncherBootstrap")) {
				projectBase = projectBase.getParentFile();
			} else {
				found = true;
				break;
			}
		}
		if (!found) {
			throw new RuntimeException("Failed to find LauncherBootstrap parent directory");
		}

		return projectBase;
	}

	public static File getVersionBaseDirectory(String targetVersion) {
		return new File("libraries", targetVersion.replace(".", "-"));
	}

	public static String simplePath(String path) {
		int index = path.lastIndexOf("/");
		return path.substring(index + 1);
	}

	public static boolean makeDirs(File file) {
		if (file.getParentFile().exists()) {
			return true;
		}
		return file.getParentFile().mkdirs();
	}
}
