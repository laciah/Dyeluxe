package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.shape.PopupShape;
import com.dyeluxe.pirate.shape.ShapeBrush;import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.List;

import static com.dyeluxe.render.ColourMix.mix;
import static com.dyeluxe.render.Easing.progress;

final class ConfettiLayer {
	private static final double START = 1.75;
	private static final int SHARDS = 80;
	private static final long SEED = 11;
	private static final double SHAPE_SIZE = 16;
	private static final double FADE_IN_SECONDS = .01;
	private static final double FADE_OUT_SECONDS = .25;
	private static final double BURST_SECONDS = .04;
	private static final double KEEPS_DRIFTING = 40;
	private static final double FALLS = 70;
	private static final double HEIGHT_OF_BURST = .8;
	private static final double THINNEST = .12;
	private static final double DARKEST = .25;
	private static final double MOST_SHINE = .7;
	private static final double CHANCE_OF_LONGER_LIFE = .2;
	private static final double LONGER_LIFE = .4;
	private static final double NEAREST = 120;
	private static final double FARTHEST = 680;
	private static final double MOST_TURNED = 6;
	private static final double FASTEST_SPIN = 4;
	private static final double SMALLEST = 12;
	private static final double BIGGEST = 24;
	private static final double LIGHTEST_TINT = .8;
	private static final double SHORTEST_LIFE = .3;
	private static final double LONGEST_LIFE = 1.05;
	private static final double FLIP_START = 3;
	private static final double FLIP_SPEED = 6;
	private static final double FLIP_SPEED_FROM_SPIN = 2;

	private static final List<Shard> ALL_SHARDS = makeShards();

	private record Shard(double angle, double distance, double turn, double spin, double size, double tint, double life) {}

	private ConfettiLayer() {}

	private static List<Shard> makeShards() {
		RepeatableRandom random = new RepeatableRandom(SEED);
		List<Shard> shards = new ArrayList<>();
		for (int index = 0; index < SHARDS; index++) shards.add(makeShard(random));
		return shards;
	}

	private static Shard makeShard(RepeatableRandom random) {
		double angle = random.between(0, 2 * Math.PI);
		double distance = random.between(NEAREST, FARTHEST);
		double turn = random.between(0, MOST_TURNED);
		double spin = random.between(-FASTEST_SPIN, FASTEST_SPIN);
		double size = random.between(SMALLEST, BIGGEST);
		double tint = random.between(0, LIGHTEST_TINT);
		double life = random.between(SHORTEST_LIFE, LONGEST_LIFE);
		if (random.next() < CHANCE_OF_LONGER_LIFE) life += LONGER_LIFE;
		return new Shard(angle, distance, turn, spin, size, tint, life);
	}

	static void draw(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double age = frame.cardTime - START;
		if (age <= 0) return;
		for (Shard shard : ALL_SHARDS) {
			if (age <= shard.life) drawShard(graphics, frame, shard, age);
		}
	}

	private static void drawShard(GuiGraphicsExtractor graphics, PopupFrame frame, Shard shard, double age) {
		double travelled = shard.distance * (1 - Math.exp(-age / BURST_SECONDS)) + KEEPS_DRIFTING * age;
		double shardX = Math.cos(shard.angle) * travelled;
		double shardY = frame.centreY + Math.sin(shard.angle) * travelled * HEIGHT_OF_BURST + FALLS * age * age;
		double fadedIn = progress(age, 0, FADE_IN_SECONDS);
		double fadedOut = progress(age, shard.life - FADE_OUT_SECONDS, shard.life);
		double facing = Math.cos(shard.turn * FLIP_START + age * (FLIP_SPEED + Math.abs(shard.spin) * FLIP_SPEED_FROM_SPIN));
		double size = shard.size / SHAPE_SIZE;
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate((float) shardX, (float) shardY);
		pose.rotate((float) (shard.turn + shard.spin * age));
		pose.scale((float) size, (float) (size * Math.max(THINNEST, Math.abs(facing))));
		double opacity = fadedIn * (1 - fadedOut) * frame.fade;
		ShapeBrush.draw(graphics, PopupShape.CONFETTI, colourOf(frame, shard, facing), opacity);
		pose.popMatrix();
	}

	private static int colourOf(PopupFrame frame, Shard shard, double facing) {
		int ownColour = mix(frame.colour, frame.lightColour, .5 + .5 * shard.tint);
		boolean front = facing > 0;
		double light = front ? DARKEST + (1 - DARKEST) * facing : DARKEST * -facing;
		return mix(ownColour, PopupFrame.WHITE, light * MOST_SHINE);
	}
}
