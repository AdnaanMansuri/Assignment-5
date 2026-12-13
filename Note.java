/**
 * One note of a song: a tone and how many beats it lasts.
 */
public final class Note {

	private final Tone tone;
	private final int beats;

	public Note(Tone tone, int beats) {
		if (beats < 1) {
			throw new IllegalArgumentException("A note lasts at least one beat");
		}
		this.tone = tone;
		this.beats = beats;
	}

	/**
	 * Reads a note written as "name" (one beat) or "name:beats", e.g. "sol" or "sol:2".
	 */
	public static Note parse(String token) {
		String[] parts = token.split(":");
		int beats = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
		return new Note(Tone.fromName(parts[0]), beats);
	}

	public Tone getTone() {
		return tone;
	}

	public int getBeats() {
		return beats;
	}

	@Override
	public String toString() {
		return beats == 1 ? tone.toString() : tone + ":" + beats;
	}
}
