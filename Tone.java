/**
 * The eight tones provided with the assignment, one per file in the Sounds folder.
 */
public enum Tone {

	DO("do"), RE("re"), MI("mi"), FA("fa"), SOL("sol"), LA("la"), SI("si"), DO_OCTAVE("do-octave");

	private final String name;

	Tone(String name) {
		this.name = name;
	}

	/** The name of the sound file for this tone, e.g. "do-octave.wav". */
	public String fileName() {
		return name + ".wav";
	}

	/**
	 * Finds a tone by the name used in sheet music. "so" is accepted for sol, since
	 * the assignment sheet writes it that way.
	 */
	public static Tone fromName(String text) {
		String wanted = text.trim().toLowerCase();
		if (wanted.equals("so")) {
			return SOL;
		}
		for (Tone tone : values()) {
			if (tone.name.equals(wanted)) {
				return tone;
			}
		}
		throw new IllegalArgumentException("Unknown tone: " + text);
	}

	@Override
	public String toString() {
		return name;
	}
}
