package mazechase.audio;

import java.util.EnumMap;
import java.util.Map;
import java.util.prefs.Preferences;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;

/**
 * Short retro sound effects, generated in code so the game needs no audio files.
 *
 * <p>Each sound is built into a {@link Clip} once at start-up, so playing it costs almost
 * nothing. If the computer has no audio device, the game just runs silently.
 * The on/off setting is remembered between runs.
 */
public final class SoundEffects {

    /** Every sound effect in the game, written as a short sequence of notes. */
    public enum Sound {
        CLICK(new Note(1200, 18)),
        PELLET(new Note(740, 28)),
        ROUND_START(new Note(523, 90), new Note(659, 90), new Note(784, 90), new Note(1047, 160)),
        CAUGHT(new Note(300, 60), new Note(200, 120)),
        CORRECT_ANSWER(new Note(659, 90), new Note(880, 90), new Note(1319, 200)),
        LIFE_LOST(new Note(620, 70),new Note(520, 70), new Note(420, 70), new Note(320, 90), new Note(220, 180)),
        LEVEL_CLEAR(new Note(523, 80), new Note(659, 80), new Note(784, 80), new Note(1047, 80),
                new Note(784, 80), new Note(1047, 220)),
        GAME_OVER(new Note(392, 160), new Note(330, 160), new Note(262, 160), new Note(196, 360));

        private final Note[] notes;

        Sound(Note... notes) {
            this.notes = notes;
        }
    }

    private record Note(double frequencyHz, int durationMillis) {
    }

    private static final float SAMPLE_RATE = 22_050f;
    private static final double VOLUME = 0.12;
    private static final String PREFERENCE_KEY = "soundEnabled";

    private final Preferences preferences = Preferences.userNodeForPackage(SoundEffects.class);
    private final Map<Sound, Clip> clips = new EnumMap<>(Sound.class);
    private boolean enabled;

    public SoundEffects() {
        enabled = preferences.getBoolean(PREFERENCE_KEY, true);
        loadClips();
    }

    private void loadClips() {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        try {
            for (Sound sound : Sound.values()) {
                byte[] samples = synthesize(sound.notes);
                Clip clip = AudioSystem.getClip();
                clip.open(format, samples, 0, samples.length);
                clips.put(sound, clip);
            }
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            clips.values().forEach(Clip::close);
            clips.clear();
            System.err.println("Sound disabled: no audio device available (" + e.getMessage() + ")");
        }
    }

    /** Builds 16-bit little-endian square-wave samples with a short fade-out on each note. */
    private static byte[] synthesize(Note[] notes) {
        int totalSamples = 0;
        for (Note note : notes) {
            totalSamples += samplesFor(note);
        }

        byte[] buffer = new byte[totalSamples * 2];
        int index = 0;
        for (Note note : notes) {
            int count = samplesFor(note);
            double samplesPerCycle = SAMPLE_RATE / note.frequencyHz();
            for (int i = 0; i < count; i++) {
                double fade = Math.min(1.0, (count - i) / (count * 0.3));
                double wave = (i % samplesPerCycle) < samplesPerCycle / 2 ? 1.0 : -1.0;
                short sample = (short) (wave * fade * VOLUME * Short.MAX_VALUE);
                buffer[index++] = (byte) sample;
                buffer[index++] = (byte) (sample >> 8);
            }
        }
        return buffer;
    }

    private static int samplesFor(Note note) {
        return (int) (SAMPLE_RATE * note.durationMillis() / 1000);
    }

    public void play(Sound sound) {
        Clip clip = clips.get(sound);
        if (!enabled || clip == null) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** @return the new setting */
    public boolean toggle() {
        enabled = !enabled;
        preferences.putBoolean(PREFERENCE_KEY, enabled);
        if (!enabled) {
            clips.values().forEach(Clip::stop);
        }
        return enabled;
    }
}
