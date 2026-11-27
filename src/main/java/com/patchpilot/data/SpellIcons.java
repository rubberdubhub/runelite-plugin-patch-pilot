package com.patchpilot.data;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.SpriteID;

public final class SpellIcons
{
	private static final Map<String, Integer> BY_NAME = build();

	private SpellIcons()
	{
	}

	public static int of(Teleport teleport)
	{
		if (teleport.getKind() != Teleport.Kind.SPELL)
		{
			return -1;
		}
		String name = teleport.getName();
		int colon = name.indexOf(':');
		return BY_NAME.getOrDefault(colon < 0 ? name : name.substring(0, colon), -1);
	}

	private static Map<String, Integer> build()
	{
		Map<String, Integer> map = new HashMap<>();
		map.put("Varrock Teleport", SpriteID.Magicon.VARROCK_TELEPORT);
		map.put("Lumbridge Teleport", SpriteID.Magicon.LUMBRIDGE_TELEPORT);
		map.put("Falador Teleport", SpriteID.Magicon.FALADOR_TELEPORT);
		map.put("Camelot Teleport", SpriteID.Magicon.CAMELOT_TELEPORT);
		map.put("Ardougne Teleport", SpriteID.Magicon.ARDOUGNE_TELEPORT);
		map.put("Watchtower Teleport", SpriteID.Magicon.WATCHTOWER_TELEPORT);
		map.put("Trollheim Teleport", SpriteID.Magicon2.TROLLHEIM_TELEPORT);
		map.put("Ape Atoll Teleport", SpriteID.Magicon2.TELEPORT_TO_APE_ATOLL);
		map.put("Kourend Castle Teleport", SpriteID.Magicon2.TELEPORT_TO_KOUREND);
		map.put("Civitas illa Fortis Teleport", SpriteID.Magicon2.CIVITAS_ILLA_FORTIS_TELEPORT);
		map.put("Senntisten Teleport", SpriteID.Magicon2.SENNTISTEN_TELEPORT);
		map.put("Kharyrll Teleport", SpriteID.Magicon2.KHARYRLL_TELEPORT);
		map.put("Lassar Teleport", SpriteID.Magicon2.LASSAR_TELEPORT);
		map.put("Carrallanger Teleport", SpriteID.Magicon2.CARRALLANGAR_TELEPORT);
		map.put("Moonclan Teleport", SpriteID.LunarMagicOn.MOONCLAN_TELEPORT);
		map.put("Ourania Teleport", SpriteID.LunarMagicOn.OURANIA_TELEPORT);
		map.put("Barbarian Teleport", SpriteID.LunarMagicOn.BARBARIAN_TELEPORT);
		map.put("Khazard Teleport", SpriteID.LunarMagicOn.KHAZARD_TELEPORT);
		map.put("Fishing Guild Teleport", SpriteID.LunarMagicOn.FISHING_GUILD_TELEPORT);
		map.put("Catherby Teleport", SpriteID.LunarMagicOn.CATHERBY_TELEPORT);
		map.put("Arceuus Library Teleport", SpriteID.MagicNecroOn.ARCEUUS_LIBRARY_TELEPORT);
		map.put("Draynor Manor Teleport", SpriteID.MagicNecroOn.DRAYNOR_MANOR_TELEPORT);
		map.put("Mind Altar Teleport", SpriteID.MagicNecroOn.MIND_ALTAR_TELEPORT);
		map.put("Salve Graveyard Teleport", SpriteID.MagicNecroOn.SALVE_GRAVEYARD_TELEPORT);
		map.put("Fenkenstrain's Castle Teleport", SpriteID.MagicNecroOn.FENKENSTRAINS_CASTLE_TELEPORT);
		map.put("Harmony Island Teleport", SpriteID.MagicNecroOn.HARMONY_ISLAND_TELEPORT);
		map.put("Barrows Teleport", SpriteID.MagicNecroOn.BARROWS_TELEPORT);
		return Collections.unmodifiableMap(map);
	}
}
