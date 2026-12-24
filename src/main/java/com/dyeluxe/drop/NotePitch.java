package com.dyeluxe.drop;

import net.minecraft.world.level.block.NoteBlock;

public final class NotePitch {
	private static final float LOWEST = 0.5f;
	private static final int HYPIXEL_PITCH_STEPS = 63;

	private NotePitch() {}

	public static float of(int note) {
		double steps = Math.floor(NoteBlock.getPitchFromNote(note) * HYPIXEL_PITCH_STEPS);
		return Math.max(LOWEST, (float) (steps / HYPIXEL_PITCH_STEPS));
	}

	static float[] ofAll(int... notes) {
		float[] pitches = new float[notes.length];
		for (int index = 0; index < notes.length; index++) pitches[index] = of(notes[index]);
		return pitches;
	}
}
