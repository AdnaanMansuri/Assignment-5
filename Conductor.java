import java.util.List;
import java.util.Set;

/**
 * The shared object the two threads synchronize on. It decides whose turn it is.
 *
 * {@code position} is the index of the note that must be heard next. A thread may only
 * play note i once position == i, so the notes come out in the order of the song no
 * matter how the operating system schedules the threads.
 *
 * Every note is played by each thread whose part contains it. do-octave is in both
 * parts, so it is a duet: the first thread to reach it waits until the other arrives,
 * and then both start it at the same moment. The position only moves on once every
 * thread playing the current note has finished it.
 */
public class Conductor {

	/** How many threads play each note of the song: 1, or 2 for a duet. */
	private final int[] playersPerNote;
	private final long startNanos = System.nanoTime();

	private int position = 0; // index of the note to play next
	private int arrived = 0; // threads ready to play the note at position
	private int finished = 0; // threads done with the note at position

	/**
	 * @param notes the song to be played
	 * @param parts the tones each thread is allowed to play, one set per thread
	 */
	public Conductor(List<Note> notes, List<Set<Tone>> parts) {
		playersPerNote = new int[notes.size()];
		for (int i = 0; i < notes.size(); i++) {
			Tone tone = notes.get(i).getTone();
			for (Set<Tone> part : parts) {
				if (part.contains(tone)) {
					playersPerNote[i]++;
				}
			}
			if (playersPerNote[i] == 0) {
				// Nobody would ever play this note and both threads would wait forever.
				throw new IllegalArgumentException("No thread can play " + tone);
			}
		}
	}

	/**
	 * Blocks until it is this note's turn and, for a duet, until the other thread is
	 * ready to play it too.
	 *
	 * @param index position of the note in the song
	 */
	public synchronized void waitForTurn(int index) throws InterruptedException {
		while (position != index) {
			wait();
		}
		arrived++;
		notifyAll(); // a partner waiting for us below can go now
		while (arrived < playersPerNote[index]) {
			wait();
		}
	}

	/**
	 * Called by a thread when it has finished playing the note at {@code index}. When
	 * the last of its players is done, the next note's turn begins.
	 */
	public synchronized void finishedNote(int index) {
		if (index != position) {
			throw new IllegalStateException("Finished note " + index + " but the current note is " + position);
		}
		finished++;
		if (finished == playersPerNote[index]) {
			position++;
			arrived = 0;
			finished = 0;
			notifyAll(); // wake whoever owns the next note
		}
	}

	/** How many threads play the note at {@code index}. Never changes, so needs no lock. */
	public int playersFor(int index) {
		return playersPerNote[index];
	}

	/** Seconds since the conductor was created, for the console log. */
	public double secondsSinceStart() {
		return (System.nanoTime() - startNanos) / 1_000_000_000.0;
	}
}
