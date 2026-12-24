package com.dyeluxe.drop;

import java.util.Arrays;

final class JingleNotes {
	private record Chord(int tick, int... notes) {}

	private static final float[] SILENCE = {};

	private static final Chord[] CHORDS = {
			new Chord(0, 0, 12),
			new Chord(1, 1, 13),
			new Chord(2, 2, 14),
			new Chord(3, 3, 15),
			new Chord(4, 4, 16),
			new Chord(5, 5, 17),
			new Chord(6, 6, 18),
			new Chord(7, 7, 19),
			new Chord(8, 8, 20),
			new Chord(9, 9, 21),
			new Chord(10, 10, 22),
			new Chord(11, 11, 23),
			new Chord(13, 8, 12, 15),
			new Chord(16, 8, 12, 15),
			new Chord(19, 8, 12, 15),
			new Chord(24, 12, 24),
			new Chord(25, 11, 23),
			new Chord(26, 10, 22),
			new Chord(27, 9, 21),
			new Chord(28, 8, 20),
			new Chord(29, 7, 19),
			new Chord(30, 6, 18),
			new Chord(31, 5, 17),
			new Chord(32, 4, 16),
			new Chord(33, 3, 15),
			new Chord(34, 2, 14),
			new Chord(35, 1, 13),
			new Chord(37, 10, 14, 17),
			new Chord(40, 10, 14, 17),
			new Chord(43, 10, 14, 17),
			new Chord(48, 0, 24),
			new Chord(49, 1, 23),
			new Chord(50, 2, 22),
			new Chord(51, 3, 21),
			new Chord(52, 4, 20),
			new Chord(53, 5, 19),
			new Chord(54, 6, 18),
			new Chord(55, 7, 17),
			new Chord(56, 8, 16),
			new Chord(57, 9, 15),
			new Chord(58, 10, 14),
			new Chord(59, 11, 13),
			new Chord(60, 12, 12),
			new Chord(61, 13, 11),
			new Chord(62, 14, 10),
			new Chord(63, 15, 9),
			new Chord(64, 16, 8),
			new Chord(65, 17, 7),
			new Chord(66, 18, 6),
			new Chord(67, 19, 5),
			new Chord(68, 20, 4),
			new Chord(69, 21, 3),
			new Chord(70, 22, 2),
			new Chord(71, 23, 1),
			new Chord(72, 4, 7, 12, 16, 19, 24),
			new Chord(74, 4, 7, 12, 16, 19, 24),
			new Chord(76, 4, 7, 12, 16, 19, 24),
			new Chord(78, 4, 7, 12, 16, 19, 24),
			new Chord(80, 4, 7, 12, 16, 19, 24),
			new Chord(82, 4, 7, 12, 16, 19, 24, 0),
	};

	static final int LAST_TICK = CHORDS[CHORDS.length - 1].tick();

	private static final float[][] PITCHES = pitchesByTick();

	private JingleNotes() {}

	static float[] at(int tick) {
		return PITCHES[tick];
	}

	private static float[][] pitchesByTick() {
		float[][] pitches = new float[LAST_TICK + 1][];
		Arrays.fill(pitches, SILENCE);
		for (Chord chord : CHORDS) pitches[chord.tick()] = NotePitch.ofAll(chord.notes());
		return pitches;
	}
}
