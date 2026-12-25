package com.dyeluxe.aura;

import com.dyeluxe.aura.dye.AquamarineAura;
import com.dyeluxe.aura.dye.ArchfiendAura;
import com.dyeluxe.aura.dye.BingoBlueAura;
import com.dyeluxe.aura.dye.BoneAura;
import com.dyeluxe.aura.dye.BrassAura;
import com.dyeluxe.aura.dye.BrickRedAura;
import com.dyeluxe.aura.dye.ByzantiumAura;
import com.dyeluxe.aura.dye.CarmineAura;
import com.dyeluxe.aura.dye.CeladonAura;
import com.dyeluxe.aura.dye.CelesteAura;
import com.dyeluxe.aura.dye.ChocolateAura;
import com.dyeluxe.aura.dye.CyclamenAura;
import com.dyeluxe.aura.dye.DarkPurpleAura;
import com.dyeluxe.aura.dye.DungAura;
import com.dyeluxe.aura.dye.EmeraldAura;
import com.dyeluxe.aura.dye.FlameAura;
import com.dyeluxe.aura.dye.FossilAura;
import com.dyeluxe.aura.dye.FrostbittenAura;
import com.dyeluxe.aura.dye.HollyAura;
import com.dyeluxe.aura.dye.IcebergAura;
import com.dyeluxe.aura.dye.JadeAura;
import com.dyeluxe.aura.dye.LividAura;
import com.dyeluxe.aura.dye.MangoAura;
import com.dyeluxe.aura.dye.MatchaAura;
import com.dyeluxe.aura.dye.MidnightAura;
import com.dyeluxe.aura.dye.MochaAura;
import com.dyeluxe.aura.dye.MythologicalAura;
import com.dyeluxe.aura.dye.NadeshikoAura;
import com.dyeluxe.aura.dye.NecronAura;
import com.dyeluxe.aura.dye.NyanzaAura;
import com.dyeluxe.aura.dye.PearlescentAura;
import com.dyeluxe.aura.dye.PeltAura;
import com.dyeluxe.aura.dye.PeriwinkleAura;
import com.dyeluxe.aura.dye.PureBlackAura;
import com.dyeluxe.aura.dye.PureWhiteAura;
import com.dyeluxe.aura.dye.SangriaAura;
import com.dyeluxe.aura.dye.SecretAura;
import com.dyeluxe.aura.dye.TentacleAura;
import com.dyeluxe.aura.dye.TreasureAura;
import com.dyeluxe.aura.dye.WildStrawberryAura;
import com.dyeluxe.aura.engine.DyeAura;

import java.util.Map;

import static java.util.Map.entry;

final class AuraCatalogue {
	private static final Map<String, DyeAura> BY_DYE = Map.ofEntries(
			entry("Aquamarine Dye", new AquamarineAura()),
			entry("Archfiend Dye", new ArchfiendAura()),
			entry("Bingo Blue Dye", new BingoBlueAura()),
			entry("Bone Dye", new BoneAura()),
			entry("Brass Dye", new BrassAura()),
			entry("Brick Red Dye", new BrickRedAura()),
			entry("Byzantium Dye", new ByzantiumAura()),
			entry("Carmine Dye", new CarmineAura()),
			entry("Celadon Dye", new CeladonAura()),
			entry("Celeste Dye", new CelesteAura()),
			entry("Chocolate Dye", new ChocolateAura()),
			entry("Cyclamen Dye", new CyclamenAura()),
			entry("Dark Purple Dye", new DarkPurpleAura()),
			entry("Dung Dye", new DungAura()),
			entry("Emerald Dye", new EmeraldAura()),
			entry("Flame Dye", new FlameAura()),
			entry("Fossil Dye", new FossilAura()),
			entry("Frostbitten Dye", new FrostbittenAura()),
			entry("Holly Dye", new HollyAura()),
			entry("Iceberg Dye", new IcebergAura()),
			entry("Jade Dye", new JadeAura()),
			entry("Livid Dye", new LividAura()),
			entry("Mango Dye", new MangoAura()),
			entry("Matcha Dye", new MatchaAura()),
			entry("Midnight Dye", new MidnightAura()),
			entry("Mocha Dye", new MochaAura()),
			entry("Mythological Dye", new MythologicalAura()),
			entry("Nadeshiko Dye", new NadeshikoAura()),
			entry("Necron Dye", new NecronAura()),
			entry("Nyanza Dye", new NyanzaAura()),
			entry("Pearlescent Dye", new PearlescentAura()),
			entry("Pelt Dye", new PeltAura()),
			entry("Periwinkle Dye", new PeriwinkleAura()),
			entry("Pure Black Dye", new PureBlackAura()),
			entry("Pure White Dye", new PureWhiteAura()),
			entry("Sangria Dye", new SangriaAura()),
			entry("Secret Dye", new SecretAura()),
			entry("Tentacle Dye", new TentacleAura()),
			entry("Treasure Dye", new TreasureAura()),
			entry("Wild Strawberry Dye", new WildStrawberryAura()));

	private AuraCatalogue() {}

	static void init() {}

	static DyeAura find(String dye) {
		return BY_DYE.get(dye);
	}
}
