package com.dyeluxe.totem;

import com.dyeluxe.render.Easing;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.util.List;
import java.util.stream.IntStream;

final class LootshareSparkle {
	private static final int PICTURES = 5;
	private static final int PICTURE_SIZE = 8;
	private static final int SPARKS = 52;
	private static final int STARTS_AT_TICK = 8;
	private static final float TICKS_LONG = 20f;
	private static final float LONGEST_LIFE = 1.1f;
	private static final float USUAL_SCREEN_HEIGHT = 540f;
	private static final float CIRCLE_SIZE = 0.30f;
	private static final float MIDDLE_LEFT_BY = 0.015f;
	private static final float MIDDLE_DOWN = 0.515f;
	private static final float START_DISTANCE = 0.35f;
	private static final float TRAVEL_DISTANCE = 1.25f;
	private static final float FALL = 0.25f;
	private static final float FADE = 0.6f;
	private static final int WHITE = 0xFFFFFF;
	private static final int ANGLE_SEED = 3;
	private static final int SIZE_SEED = 7;
	private static final int SPEED_SEED = 40;
	private static final int LIFE_SEED = 80;
	private static final float SLOWEST = 0.55f;
	private static final float RANDOM_SPEED = 0.7f;
	private static final float SHORTEST_LIFE = 0.7f;
	private static final float RANDOM_LIFE = LONGEST_LIFE - SHORTEST_LIFE;
	private static final float SMALLEST = 3;
	private static final float RANDOM_SIZE = 1.5f;
	private static final double NOISE_STEP = 127.1;
	private static final double NOISE_START = 311.7;
	private static final double NOISE_SIZE = 43758.5453;
	private static final int SOLID = 255;
	private static final List<Identifier> PICTURE_FILES = IntStream.range(0, PICTURES)
			.mapToObj(LootshareSparkle::pictureFile)
			.toList();
	private static final List<Spark> ALL_SPARKS = IntStream.range(0, SPARKS)
			.mapToObj(LootshareSparkle::spark)
			.toList();

	private record Spark(float life, float aimX, float aimY, float speed, float size) {}

	private final TotemView view = new TotemView();
	private boolean next;
	private boolean on;

	private static Identifier pictureFile(int number) {
		return Identifier.withDefaultNamespace("textures/particle/trial_spawner_detection_" + number + ".png");
	}

	private static Spark spark(int number) {
		double angle = repeatableRandom(number + ANGLE_SEED) * Math.PI * 2;
		float speed = SLOWEST + repeatableRandom(number + SPEED_SEED) * RANDOM_SPEED;
		float life = SHORTEST_LIFE + repeatableRandom(number + LIFE_SEED) * RANDOM_LIFE;
		float size = (SMALLEST + repeatableRandom(number + SIZE_SEED) * RANDOM_SIZE) / USUAL_SCREEN_HEIGHT;
		return new Spark(life, (float) Math.cos(angle), (float) Math.sin(angle), speed, size);
	}

	private static float repeatableRandom(int seed) {
		double scrambled = Math.sin(seed * NOISE_STEP + NOISE_START) * NOISE_SIZE;
		return (float) (scrambled - Math.floor(scrambled));
	}

	void prepare(boolean lootshared) {
		next = lootshared;
	}

	void popStarts() {
		on = next;
		next = false;
	}

	void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		if (!on) return;
		var player = Minecraft.getInstance().player;
		if (player == null) return;
		var pop = player.itemActivation();
		if (!pop.isActive()) {
			on = false;
			return;
		}
		float ticksPassed = TotemCurve.TICKS - pop.ticks() + delta.getGameTimeDeltaPartialTick(true);
		float progress = (ticksPassed - STARTS_AT_TICK) / TICKS_LONG;
		if (progress < 0 || progress > LONGEST_LIFE) return;
		view.moveTo(ticksPassed / TotemCurve.TICKS);
		float screenHeight = graphics.guiHeight();
		float circle = CIRCLE_SIZE * screenHeight / view.depth();
		float middleX = graphics.guiWidth() / 2f + (view.swayX(pop.offX()) - MIDDLE_LEFT_BY) * screenHeight;
		float middleY = (MIDDLE_DOWN - view.swayY(pop.offY())) * screenHeight;
		for (Spark spark : ALL_SPARKS) {
			float age = progress / spark.life();
			if (age <= 1) drawSpark(graphics, spark, age, middleX, middleY, circle);
		}
	}

	private static void drawSpark(GuiGraphicsExtractor graphics, Spark spark, float age,
			float middleX, float middleY, float circle) {
		float travelled = (float) Easing.easeOut(age);
		float distance = circle * (START_DISTANCE + TRAVEL_DISTANCE * travelled * spark.speed());
		float fallen = circle * FALL * age * age;
		float size = spark.size() * graphics.guiHeight();
		int opacity = (int) (SOLID * (1 - age * age * FADE));
		Identifier picture = PICTURE_FILES.get(Math.min(PICTURES - 1, (int) (age * PICTURES)));
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(middleX + spark.aimX() * distance, middleY + spark.aimY() * distance + fallen);
		pose.scale(size, size);
		graphics.blit(RenderPipelines.GUI_TEXTURED, picture, -PICTURE_SIZE / 2, -PICTURE_SIZE / 2, 0, 0,
				PICTURE_SIZE, PICTURE_SIZE, PICTURE_SIZE, PICTURE_SIZE, PICTURE_SIZE, PICTURE_SIZE, ARGB.color(opacity, WHITE));
		pose.popMatrix();
	}
}
