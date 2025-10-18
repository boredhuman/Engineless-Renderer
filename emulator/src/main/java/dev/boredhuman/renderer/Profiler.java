package dev.boredhuman.renderer;

public class Profiler {
	private static final TimedBlock ALLOC = new TimedBlock("Allocaiton");
	private static final TimedBlock IMAGE_SRC_COPY = new TimedBlock("Image src copy");
	private static final TimedBlock IMAGE_DECODE = new TimedBlock("Image decode");
	private static final TimedBlock IMAGE_COPY = new TimedBlock("Image copy");

	public static void imageSrcCopyStart()  {
		Profiler.IMAGE_SRC_COPY.start();
	}

	public static void imageSrcCopyEnd() {
		Profiler.IMAGE_SRC_COPY.end();
	}

	public static void allocStart() {
		Profiler.ALLOC.start();
	}

	public static void allocEnd() {
		Profiler.ALLOC.end();
	}

	public static void imageDecodeStart() {
		Profiler.IMAGE_DECODE.start();
	}

	public static void imageDecodeEnd() {
		Profiler.IMAGE_DECODE.end();
	}

	public static void imageCopyStart() {
		Profiler.IMAGE_COPY.start();
	}

	public static void imageCopyEnd() {
		Profiler.IMAGE_COPY.end();
	}

	public static void log() {
		String msg = "--- Profiler Start ---\n" +
			Profiler.IMAGE_SRC_COPY.log() +
			Profiler.ALLOC.log() +
			Profiler.IMAGE_DECODE.log() +
			Profiler.IMAGE_COPY.log() +
			"--- Profiler End\n";

		System.out.println(msg);
	}
}
