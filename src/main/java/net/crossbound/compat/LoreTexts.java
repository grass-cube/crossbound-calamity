package net.crossbound.compat;

import java.util.HashMap;
import java.util.Map;

/**
 * 汇流来世各 Boss 的「传颂之物」中文文本。
 * 英文原文来自 Calamity 2.2.4 的 {@code Localization/en-US/Mods.CalamityMod.Items.Lore.hjson}，
 * 中文为本模组的译文；每条一行一段，Shift 展开时逐行显示。
 */
public final class LoreTexts {
	private static final Map<String, String[]> ZH = new HashMap<>();

	static {
		ZH.put("king_slime", new String[]{
				"只要给足时间，这些黏稠的生物就会彼此吞并，体型与力量一同增长。",
				"这倒不必过分担心：史莱姆天生近乎无心，聚集纯属偶然。",
				"不过看样子它们确实能吸收知识——哪怕只是最粗浅的形式。"
		});
		ZH.put("eye_of_cthulhu", new String[]{
				"远古的英雄要靠直面这样的怪物才能扬名。如今它们肆意滋生，从无人遏制的邪秽影响中不断涌出。",
				"它们与先辈那份可怖的不义如出一辙；杀一只，不过是给另外十几只让路。",
				"想来你也不在意。"
		});
		ZH.put("eater_of_worlds", new String[]{
				"任何强大的存在都会引来传说与传奇，既有其威严，也有其恐怖。那条巨虫也不例外。",
				"就凭那点东西吞噬一颗行星？荒唐。可只要荒唐里掺进一丁点真实，它就会飞快地传开。",
				"例子不必久寻——我们身边尽是横行的迷信与臆断。连我自己这一生，也挨过无数毫无根据的吹嘘与指控。"
		});
		ZH.put("brain_of_cthulhu", new String[]{
				"没错，如今那些难以名状的憎恶之物随处可见，多半出于我手。",
				"它们向来是众神愚行的产物，而众神也会以同等力度将其剪除。",
				"我对那些伪神的大肆屠戮，让许多古老的恐怖失了约束，新的则年复一年地诞生。如今，它们不过是你脚下的垫石。"
		});
		ZH.put("queen_bee", new String[]{
				"这些生物体格惊人，却性情温和，唯有被激怒才会反击。这般安宁的模样如今已属罕见……甚至称得上美。",
				"从前，整座村庄会围着这些巨大的蜂巢兴起，一边平和地取走属于自己的蜂蜜，一边守护它们免受危险。",
				"眼下它被你杀死固然情有可原，但我仍为这些壮丽的生灵感到惋惜——它们的族类里，命运残酷者太多了。"
		});
		ZH.put("skeletron", new String[]{
				"一个不幸的老人，被一群古老的教徒抓住，因擅闯他们的古籍库而被诅咒。他们曾是我的朋友。",
				"为首者痴迷于龙，甚至梦想让龙复活。那地方的墙壁本身还被下了更深的咒。",
				"魔法早已消散，士兵们在里面腐烂殆尽。别指望从那些蒙尘的典籍里学到什么——它们是被狂热的迷思写就的。"
		});
		ZH.put("wall_of_flesh", new String[]{
				"要容纳一位被弑之神的本源，绝非易事。它更像一座高耸的、令人作呕的造物。",
				"那堵墙由恶臭的肌腱与更恶臭的魔法捆扎而成，构成一座粗糙的肉身牢笼。它完成了目的：止住了多余神性影响的扩散。",
				"若不是这次炼金上的突破，我为之奋战的世界，或许早已毁于我掀起的杀戮。",
				"我的手段此后有所进化——既然那些本源可以被吞食，我便无需再容纳它们。愿你以我的勇气，去对抗由此涌出的洪流。"
		});
		ZH.put("destroyer", new String[]{
				"我麾下的寻神骑士，是我最出色的士兵。他们为我的事业而战，我也为他们而战。",
				"我赐予他们庞大的装甲与巨型的兵器，让他们的力量永不衰减。有时我会抽出时间与他们一同操练，激励他们攀上正义怒火的新高峰。",
				"德拉顿深谙此意，为他们铸就了这些巨形：遍布的武器与祝福金属交织的装甲。",
				"虽然实为改装的采矿设备，他们在战场上的气势却极为骇人。"
		});
		ZH.put("skeletron_prime", new String[]{
				"有些灵魂被憎恨吞噬到那种地步，以至于发誓愿以我之名做任何事。他们的虔诚从不动摇，绝对彻底。",
				"没有哪种暴行是他们做不出的，复仇没有边界。我把他们编成突击队，因喷火器与燃烧弹而令人闻风丧胆。",
				"他们夷平礼拜之所、焚烧伪信之徒，专长在于以火焰拆毁信仰。德拉顿深知此点，为他们造了一张阴沉到近乎唤起湮灭的面容。"
		});
		ZH.put("plantera", new String[]{
				"那头花之兽来自一处名为「春隘」的林地，是希尔瓦的勇士布瑞洛的家乡。",
				"得知他的来历后，我亲自去寻找春隘。可惜脚下每一株草似乎都在阻我找到它。",
				"我放弃了追寻，但春隘居民那份傲慢最终毁了他们自己：他们被我的搜寻吓到，竟为自己造出一个骇人的守护者。",
				"把本应自由的生灵的灵魂束缚起来，只可能有一个结果。这头花之兽的反叛完全正当。",
				"如今你杀了它，更无序的灵已在土地上扎根。村庄的短视本身已足够可耻，而其后果恐怕更为糟糕。"
		});
		ZH.put("twins", new String[]{
				"战争并非只有正面交锋。后勤、情报与机敏同样重要，缺一不可。",
				"这些机械是我最好的斥候与密探，以能赋予它们无双视野的形态重生。",
				"敌人能有多安全，取决于你允许他有多安全：弓手、间谍、刺客等等，让你始终握有决定性的优势。",
				"德拉顿深知，唯一公平的战斗就是你赢下的那场。他的协助从未失误，他的算计冷酷而残忍。再善于闪避的目标，也难逃一劫。"
		});
	}

	private static final Map<String, String> TIER = new HashMap<>();

	static {
		TIER.put("king_slime", "blue");
		TIER.put("desert_scourge", "blue");
		TIER.put("eye_of_cthulhu", "blue");
		TIER.put("brain_of_cthulhu", "green");
		TIER.put("eater_of_worlds", "green");
		TIER.put("queen_bee", "orange");
		TIER.put("skeletron", "orange");
		TIER.put("wall_of_flesh", "light_red");
		TIER.put("twins", "pink");
		TIER.put("destroyer", "pink");
		TIER.put("skeletron_prime", "pink");
		TIER.put("plantera", "light_purple");
	}

	private LoreTexts() {
	}

	/** 稀有度档位（key → ModRarity 常量名），来自灾厄 wiki 的 Rarity Level。 */
	public static String tier(String key) {
		return TIER.getOrDefault(key, "white");
	}

	public static String[] zh(String key) {
		return ZH.getOrDefault(key, new String[0]);
	}
}
