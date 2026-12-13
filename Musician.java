import java.io.File;
import java.util.List;
import java.util.Set;

/**
 * The work done by one of the two threads. It owns a fixed set of tones (its part),
 * walks through the song, and plays only the notes in its part, each one when the
 * Conductor says it is its turn.
 */
public class Musician implements Runnable {

	private final Set<Tone> part;
	private final Song song;
	private final Conductor conductor;
	private final File soundsDir;
	private final FilePlayer player = new FilePlayer();

	public Musician(Set<Tone> part, Song song, Conductor conductor, File soundsDir) {
		this.part = part;
		this.song = song;
		this.conductor = conductor;
		this.soundsDir = soundsDir;
	}

	@Override
	public void run() {
		String name = Thread.currentThread().getName();
		List<Note> notes = song.getNotes();
		try {
			for (int i = 0; i < notes.size(); i++) {
				Note note = notes.get(i);
				if (!part.contains(note.getTone())) {
					continue; // the other thread's note
				}

				conductor.waitForTurn(i);

				long startedAt = System.currentTimeMillis();
				player.play(new File(soundsDir, note.getTone().fileName()).getPath());
				System.out.printf("  %2d/%-2d  %6.2fs   %-8s plays %-9s %s%n", i + 1, notes.size(),
						conductor.secondsSinceStart(), name, note.getTone(),
						conductor.playersFor(i) > 1 ? "(together)" : "");

				// FilePlayer.play() returns as soon as the clip starts, so hold the note
				// for its length before letting the next one begin.
				long holdMillis = (long) note.getBeats() * song.getBeatMillis()
						- (System.currentTimeMillis() - startedAt);
				if (holdMillis > 0) {
					Thread.sleep(holdMillis);
				}

				conductor.finishedNote(i);
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
