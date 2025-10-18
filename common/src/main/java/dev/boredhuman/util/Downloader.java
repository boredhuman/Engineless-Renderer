package dev.boredhuman.util;

import com.google.gson.Gson;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;

public class Downloader {
	private static final Gson GSON = new Gson();

	public static <T> T downloadJson(String url, Class<T> type) {
		try {
			URL link = new URL(url);

			URLConnection connection = link.openConnection();
			InputStream inputStream = connection.getInputStream();

			return Downloader.GSON.fromJson(new InputStreamReader(inputStream), type);
		} catch (Throwable err) {
			throw new RuntimeException(err);
		}
	}

	public static void downloadToFile(String url, File file) {
		try {
			URL link = new URL(url);

			URLConnection connection = link.openConnection();
			InputStream inputStream = connection.getInputStream();
			byte[] buf = new byte[4096 * 4];

			try (FileOutputStream fos = new FileOutputStream(file)) {
				int len;
				while ((len = inputStream.read(buf)) != -1) {
					fos.write(buf, 0, len);
				}
			}
		} catch (Throwable err) {
			throw new RuntimeException(err);
		}
	}
}
