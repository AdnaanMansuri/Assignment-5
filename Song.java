import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A piece of music: a title, a tempo, and the notes in the order they must be heard.
 *
 * Notes are written as text separated by spaces, e.g. "do re mi". A note that lasts
 * longer than one beat has its length after a colon, e.g. "sol:2".
 */
public class Song {

	/** Part 1: the scale. do-octave is in both threads' parts, so they play it together. */
	public static final Song SCALE = new Song("Scale: do re mi fa sol la si do-octave", 700,
			"do re mi fa sol la si do-octave:2");

	/**
	 * Bonus: Twinkle Twinkle Little Star, as given on the assignment sheet (which writes
	 * sol as "so|"). The last note of each half line is held for two beats.
	 */
	public static final Song TWINKLE = new Song("Twinkle Twinkle Little Star", 450,
			"do  do  sol sol la la sol:2    fa  fa  mi mi re re do:2",
			"sol sol fa  fa  mi mi re:2     sol sol fa fa mi mi re:2",
			"do  do  sol sol la la sol:2    fa  fa  mi mi re re do:2");

	private final String title;
	private final int beatMillis;
	private final List<Note> notes;

	/**
	 * @param title      name shown when the song is played
	 * @param beatMillis length of one beat in milliseconds
	 * @param lines      the notes, in order, written as described above
	 */
	public Song(String title, int beatMillis, String... lines) {
		this.title = title;
		this.beatMillis = beatMillis;
		List<Note> parsed = new ArrayList<Note>();
		for (String line : lines) {
			for (String token : line.trim().split("\\s+")) {
				if (!token.isEmpty()) {
					parsed.add(Note.parse(token));
				}
			}
		}
		this.notes = Collections.unmodifiableList(parsed);
	}

	public String getTitle() {
		return title;
	}

	public int getBeatMillis() {
		return beatMillis;
	}

	public List<Note> getNotes() {
		return notes;
	}
}
