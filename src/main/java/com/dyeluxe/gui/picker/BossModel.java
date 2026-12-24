package com.dyeluxe.gui.picker;

import com.dyeluxe.render.SkullTexture;
import com.dyeluxe.slayer.SlayerBoss;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.SkullBlock;

record BossModel(LivingEntityRenderState state, Size size) {
	record Size(double height, double width, double middleAboveFeet) {}

	private static final Size REVENANT_SIZE = new Size(42, 30, 16.5);
	private static final Size SPIDER_SIZE = new Size(33, 38, 8);
	private static final Size WOLF_SIZE = new Size(25, 30, 9);
	private static final Size ENDERMAN_SIZE = new Size(54, 30, 22);
	private static final Size BLAZE_SIZE = new Size(34, 30, 16);
	private static final Size VAMPIRE_SIZE = new Size(40, 30, 16);
	private static final int WHITE_LEATHER = 0xFFFFFF;
	private static final Identifier SNOWY_WOLF = Identifier.withDefaultNamespace("textures/entity/wolf/wolf_snowy.png");

	static boolean ready(SlayerBoss boss) {
		return boss != SlayerBoss.RIFTSTALKER || SkullTexture.whenLoaded(BossSkins.VAMPIRE) != null;
	}

	static BossModel of(SlayerBoss boss, float age) {
		BossModel model = switch (boss) {
			case REVENANT -> new BossModel(revenant(), REVENANT_SIZE);
			case TARANTULA -> new BossModel(plain(new LivingEntityRenderState(), EntityTypes.SPIDER), SPIDER_SIZE);
			case SVEN -> new BossModel(snowyWolf(), WOLF_SIZE);
			case VOIDGLOOM -> new BossModel(plain(new EndermanRenderState(), EntityTypes.ENDERMAN), ENDERMAN_SIZE);
			case INFERNO -> new BossModel(plain(new LivingEntityRenderState(), EntityTypes.BLAZE), BLAZE_SIZE);
			case RIFTSTALKER -> new BossModel(vampire(), VAMPIRE_SIZE);
		};
		model.state.ageInTicks = age;
		return model;
	}

	private static <State extends LivingEntityRenderState> State plain(State state, EntityType<?> type) {
		state.entityType = type;
		return state;
	}

	private static ZombieRenderState revenant() {
		ZombieRenderState zombie = plain(new ZombieRenderState(), EntityTypes.ZOMBIE);
		if (SkullTexture.whenLoaded(BossSkins.REVENANT_HOOD) != null) {
			zombie.wornHeadType = SkullBlock.Types.PLAYER;
			zombie.wornHeadProfile = BossSkins.REVENANT_HOOD;
		}
		zombie.chestEquipment = new ItemStack(Items.DIAMOND_CHESTPLATE);
		zombie.legsEquipment = whiteLeather(Items.LEATHER_LEGGINGS);
		zombie.feetEquipment = whiteLeather(Items.LEATHER_BOOTS);
		holdSword(zombie);
		return zombie;
	}

	private static ItemStack whiteLeather(Item item) {
		ItemStack piece = new ItemStack(item);
		piece.set(DataComponents.DYED_COLOR, new DyedItemColor(WHITE_LEATHER));
		return piece;
	}

	private static void holdSword(ZombieRenderState zombie) {
		Minecraft client = Minecraft.getInstance();
		ItemStack sword = new ItemStack(Items.IRON_SWORD);
		sword.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		zombie.rightHandItemStack = sword;
		client.getItemModelResolver().updateForTopItem(zombie.rightHandItemState, sword,
				ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, client.level, null, 0);
	}

	private static WolfRenderState snowyWolf() {
		WolfRenderState wolf = plain(new WolfRenderState(), EntityTypes.WOLF);
		wolf.texture = SNOWY_WOLF;
		return wolf;
	}

	private static AvatarRenderState vampire() {
		AvatarRenderState vampire = plain(new AvatarRenderState(), EntityTypes.PLAYER);
		vampire.skin = SkullTexture.whenLoaded(BossSkins.VAMPIRE);
		vampire.showCape = false;
		return vampire;
	}
}
