import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Plays music with two synchronized threads:
 *
 * Thread 1 plays do, mi, sol, si, do-octave.
 * Thread 2 plays re, fa, la, do-octave.
 *
 * Part 1 plays the scale do re mi fa sol la si do-octave in order, with both threads
 * playing do-octave together. The bonus plays Twinkle Twinkle Little Star.
 *
 * Run it from the folder that contains the Sounds folder. With no arguments it shows a
 * menu; or pass "scale" and/or "twinkle" to play those songs directly.
 */
public class MusicApp {

	static final Set<Tone> THREAD_1_PART = Collections
			.unmodifiableSet(EnumSet.of(Tone.DO, Tone.MI, Tone.SOL, Tone.SI, Tone.DO_OCTAVE));
	static final Set<Tone> THREAD_2_PART = Collections
			.unmodifiableSet(EnumSet.of(Tone.RE, Tone.FA, Tone.LA, Tone.DO_OCTAVE));

	/** Time to let the last tone ring out after the threads finish (longest clip is ~1.7 s). */
	private static final long RING_OUT_MILLIS = 1700;

	public static void main(String[] args) throws InterruptedException {
		File soundsDir = findSoundsDir();
		if (soundsDir == null) {
			System.out.println("Could not find the Sounds folder with all eight .wav files.");
			System.out.println("Run the program from the folder that contains Sounds.");
			return;
		}
		warmUpAudio(soundsDir);

		if (args.length > 0) {
			for (String arg : args) {
				Song song = songNamed(arg);
				if (song == null) {
					System.out.println("Unknown song '" + arg + "'. Use: scale, twinkle");
					return;
				}
				perform(song, soundsDir);
			}
			return;
		}

		Scanner in = new Scanner(System.in);
		while (true) {
			System.out.println();
			System.out.println("===== Multithreaded Music Player =====");
			System.out.println("1. Play the scale (do re mi fa sol la si do-octave)");
			System.out.println("2. Play Twinkle Twinkle Little Star (bonus)");
			System.out.println("3. Exit");
			System.out.print("Choose an option: ");
			if (!in.hasNextLine()) {
				return;
			}
			String choice = in.nextLine().trim();
			if (choice.equals("1")) {
				perform(Song.SCALE, soundsDir);
			} else if (choice.equals("2")) {
				perform(Song.TWINKLE, soundsDir);
			} else if (choice.equals("3")) {
				System.out.println("Goodbye!");
				return;
			} else {
				System.out.println("Please enter 1, 2 or 3.");
			}
		}
	}

	/**
	 * Starts the two threads on the song and waits until they have both finished.
	 */
	static void perform(Song song, File soundsDir) throws InterruptedException {
		System.out.println();
		System.out.println("Now playing: " + song.getTitle());
		System.out.println("  Thread 1 part: " + THREAD_1_PART);
		System.out.println("  Thread 2 part: " + THREAD_2_PART);
		System.out.println("  Notes: " + song.getNotes());
		System.out.println();
		System.out.println("  note    time     thread   tone");

		List<Set<Tone>> parts = Arrays.asList(THREAD_1_PART, THREAD_2_PART);
		Conductor conductor = new Conductor(song.getNotes(), parts);

		Thread thread1 = new Thread(new Musician(THREAD_1_PART, song, conductor, soundsDir), "Thread 1");
		Thread thread2 = new Thread(new Musician(THREAD_2_PART, song, conductor, soundsDir), "Thread 2");
		thread1.start();
		thread2.start();
		thread1.join();
		thread2.join();

		Thread.sleep(RING_OUT_MILLIS);
		System.out.println();
		System.out.println("Finished: " + song.getTitle());
	}

	/**
	 * Opening the first clip takes a few hundred milliseconds while Java Sound starts
	 * up. Doing that once here, without playing anything, keeps the first note of a song
	 * from coming in late.
	 */
	private static void warmUpAudio(File soundsDir) {
		try {
			AudioInputStream stream = AudioSystem.getAudioInputStream(new File(soundsDir, Tone.DO.fileName()));
			Clip clip = AudioSystem.getClip();
			clip.open(stream);
			clip.close();
		} catch (Exception e) {
			// Not fatal: FilePlayer reports any real problem when the songs play.
		}
	}

	private static Song songNamed(String name) {
		if (name.equalsIgnoreCase("scale")) {
			return Song.SCALE;
		}
		if (name.equalsIgnoreCase("twinkle")) {
			return Song.TWINKLE;
		}
		return null;
	}

	/**
	 * Looks for the Sounds folder in the working directory, then next to the compiled
	 * classes and one level up (where IDEs usually put their output folder).
	 */
	private static File findSoundsDir() {
		List<File> candidates = new ArrayList<File>();
		candidates.add(new File("Sounds"));
		try {
			File classDir = new File(MusicApp.class.getProtectionDomain().getCodeSource().getLocation().toURI());
			candidates.add(new File(classDir, "Sounds"));
			if (classDir.getParentFile() != null) {
				candidates.add(new File(classDir.getParentFile(), "Sounds"));
			}
		} catch (Exception e) {
			// Only the working directory can be checked.
		}

		for (File dir : candidates) {
			if (hasAllTones(dir)) {
				return dir.getAbsoluteFile();
			}
		}
		return null;
	}

	private static boolean hasAllTones(File dir) {
		for (Tone tone : Tone.values()) {
			if (!new File(dir, tone.fileName()).isFile()) {
				return false;
			}
		}
		return true;
	}
}
