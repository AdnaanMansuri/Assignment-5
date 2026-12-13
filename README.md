# Assignment 5 – Multithreading

INFO5100. Two threads take turns to play musical tones, synchronized so the notes are heard in the right order.

- **Thread 1** plays do, mi, sol, si, do-octave
- **Thread 2** plays re, fa, la, do-octave

**Part 1** plays the scale do, re, mi, fa, sol, la, si, do-octave, with both threads playing do-octave at the same time.
**Bonus** plays *Twinkle Twinkle Little Star*, with each thread still limited to its own tones.

## How to run

Run from this folder, which contains the `Sounds` folder:

```
javac *.java
java MusicApp
```

A menu offers the scale, the song, or exit. To play a song directly, run `java MusicApp scale` or `java MusicApp twinkle`.

The code needs Java 8 or later.

## How the threads are synchronized

Both threads share one `Conductor` object. It holds the index of the note that must be heard next, and uses `synchronized`, `wait()` and `notifyAll()` to coordinate:

1. Each thread walks through the song and skips the notes that are not in its part.
2. For each of its own notes, a thread calls `waitForTurn(i)`, which blocks until the current index is `i`.
3. The thread plays the note, holds it for its beats, then calls `finishedNote(i)`. That moves the index on and wakes the other thread.
4. A note in both parts (do-octave) is a duet. The first thread to reach it waits until the other arrives, so both start it together. The index moves on only after both have finished.

This keeps the order correct however the operating system schedules the threads. It also handles one thread playing several notes in a row, such as "do do sol sol" in the song.

| File | Purpose |
|---|---|
| `MusicApp.java` | Entry point: menu, the two parts, starts and joins the threads |
| `Conductor.java` | Shared object that decides whose turn it is |
| `Musician.java` | The work each thread does |
| `Song.java` | The scale and *Twinkle Twinkle Little Star* |
| `Tone.java`, `Note.java` | A tone (sound file), and a tone with a length in beats |
| `FilePlayer.java` | Provided code that plays a sound file. It now also closes each clip once it has finished playing |
| `Sounds/` | Provided tone files |

## Sample runs

### Part 1 – scale

The notes alternate between the threads in order. Both threads start do-octave at the same moment (4.91s).

![Scale run](screenshots/scale-run.png)

### Bonus – Twinkle Twinkle Little Star

The same thread plays consecutive notes when they are in its part, such as do do sol sol. The two threads still hand over in the right order.

![Twinkle Twinkle Little Star run](screenshots/twinkle-run.png)
