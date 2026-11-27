package com.patchpilot.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;

public final class PatchCatalog
{
	private static final int NO_GARDENER = -1;
	private static final int UNSETTLED = -1;

	private static final List<PatchLocation> PATCHES = build();

	private PatchCatalog()
	{
	}

	public static List<PatchLocation> all()
	{
		return PATCHES;
	}

	public static List<PatchLocation> ofType(PatchType type)
	{
		List<PatchLocation> list = new ArrayList<>();
		for (PatchLocation patch : PATCHES)
		{
			if (patch.getType() == type)
			{
				list.add(patch);
			}
		}
		return list;
	}

	@Nullable
	public static PatchLocation find(@Nullable String key)
	{
		for (PatchLocation patch : PATCHES)
		{
			if (patch.getKey().equals(key))
			{
				return patch;
			}
		}
		return null;
	}

	private static List<PatchLocation> build()
	{
		List<PatchLocation> list = new ArrayList<>();

		herb(list, "Ardougne", 2670, 3374, ObjectID.FARMING_HERB_PATCH_3, VarbitID.FARMING_TRANSMIT_D, 10548);
		herb(list, "Catherby", 2813, 3463, ObjectID.FARMING_HERB_PATCH_2, VarbitID.FARMING_TRANSMIT_D, 11062);
		herb(list, "Civitas illa Fortis", 1582, 3094, ObjectID.FARMING_HERB_PATCH_8, VarbitID.FARMING_TRANSMIT_D, 6192);
		herb(list, "Falador", 3058, 3311, ObjectID.FARMING_HERB_PATCH_1, VarbitID.FARMING_TRANSMIT_D, 12083);
		herb(list, "Farming Guild", 1238, 3726, ObjectID.FARMING_HERB_PATCH_7, VarbitID.FARMING_TRANSMIT_E, 4922);
		herb(list, "Harmony Island", 3789, 2837, ObjectID.FARMING_HERB_PATCH_5, VarbitID.FARMING_TRANSMIT_B, 15148);
		herb(list, "Hosidius", 1738, 3550, ObjectID.FARMING_HERB_PATCH_6, VarbitID.FARMING_TRANSMIT_D, 6967);
		herb(list, "Port Phasmatys", 3605, 3529, ObjectID.FARMING_HERB_PATCH_4, VarbitID.FARMING_TRANSMIT_D, 14391);
		herb(list, "Troll Stronghold", 2826, 3694, ObjectID.MYARM_HERBPATCH, VarbitID.FARMING_TRANSMIT_A, 11321);
		herb(list, "Weiss", 2848, 3934, ObjectID.MY2ARM_HERBPATCH, VarbitID.FARMING_TRANSMIT_A, 11325);

		add(list, PatchType.ALLOTMENT, "Ardougne (north)", 2666, 3378,
			ObjectID.FARMING_VEG_PATCH_5, VarbitID.FARMING_TRANSMIT_A, NpcID.KRAGEN, 10548);
		add(list, PatchType.ALLOTMENT, "Ardougne (south)", 2666, 3371,
			ObjectID.FARMING_VEG_PATCH_6, VarbitID.FARMING_TRANSMIT_B, NpcID.KRAGEN, 10548);
		add(list, PatchType.ALLOTMENT, "Catherby (north)", 2809, 3467,
			ObjectID.FARMING_VEG_PATCH_3, VarbitID.FARMING_TRANSMIT_A, NpcID.DANTAERA, 11062);
		add(list, PatchType.ALLOTMENT, "Catherby (south)", 2809, 3460,
			ObjectID.FARMING_VEG_PATCH_4, VarbitID.FARMING_TRANSMIT_B, NpcID.DANTAERA, 11062);
		add(list, PatchType.ALLOTMENT, "Civitas illa Fortis (north)", 1582, 3101,
			ObjectID.FARMING_VEG_PATCH_16, VarbitID.FARMING_TRANSMIT_A, NpcID.FORTIS_GARDENER, 6192);
		add(list, PatchType.ALLOTMENT, "Civitas illa Fortis (south)", 1589, 3095,
			ObjectID.FARMING_VEG_PATCH_17, VarbitID.FARMING_TRANSMIT_B, NpcID.FORTIS_GARDENER, 6192);
		add(list, PatchType.ALLOTMENT, "Falador (north-west)", 3051, 3310,
			ObjectID.FARMING_VEG_PATCH_1, VarbitID.FARMING_TRANSMIT_A, NpcID.ELSTAN, 12083);
		add(list, PatchType.ALLOTMENT, "Falador (south-east)", 3058, 3305,
			ObjectID.FARMING_VEG_PATCH_2, VarbitID.FARMING_TRANSMIT_B, NpcID.ELSTAN, 12083);
		add(list, PatchType.ALLOTMENT, "Farming Guild (north)", 1268, 3734,
			ObjectID.FARMING_VEG_PATCH_12, VarbitID.FARMING_TRANSMIT_C, NpcID.FARMING_GARDENER_FARMGUILD_T1, 4922);
		add(list, PatchType.ALLOTMENT, "Farming Guild (south)", 1268, 3725,
			ObjectID.FARMING_VEG_PATCH_13, VarbitID.FARMING_TRANSMIT_D, NpcID.FARMING_GARDENER_FARMGUILD_T1, 4922);
		add(list, PatchType.ALLOTMENT, "Harmony Island", 3794, 2836,
			ObjectID.FARMING_VEG_PATCH_9, VarbitID.FARMING_TRANSMIT_A, NO_GARDENER, 15148);
		add(list, PatchType.ALLOTMENT, "Hosidius (north-east)", 1738, 3557,
			ObjectID.FARMING_VEG_PATCH_10, VarbitID.FARMING_TRANSMIT_A, NpcID.HOSIDIUS_ALLOTMENT_GARDENER, 6967);
		add(list, PatchType.ALLOTMENT, "Hosidius (south-west)", 1731, 3552,
			ObjectID.FARMING_VEG_PATCH_11, VarbitID.FARMING_TRANSMIT_B, NpcID.HOSIDIUS_ALLOTMENT_GARDENER, 6967);
		add(list, PatchType.ALLOTMENT, "Port Phasmatys (north-west)", 3598, 3528,
			ObjectID.FARMING_VEG_PATCH_7, VarbitID.FARMING_TRANSMIT_A, NpcID.LYRA, 14391);
		add(list, PatchType.ALLOTMENT, "Port Phasmatys (south-east)", 3605, 3523,
			ObjectID.FARMING_VEG_PATCH_8, VarbitID.FARMING_TRANSMIT_B, NpcID.LYRA, 14391);
		add(list, PatchType.ALLOTMENT, "Prifddinas (north)", 3289, 6103,
			ObjectID.FARMING_VEG_PATCH_14, VarbitID.FARMING_TRANSMIT_A, NpcID.PRIF_GARDENER, 13151);
		add(list, PatchType.ALLOTMENT, "Prifddinas (south)", 3289, 6096,
			ObjectID.FARMING_VEG_PATCH_15, VarbitID.FARMING_TRANSMIT_B, NpcID.PRIF_GARDENER, 13151);

		add(list, PatchType.FLOWER, "Ardougne", 2666, 3374,
			ObjectID.FARMING_FLOWER_PATCH_3, VarbitID.FARMING_TRANSMIT_C, NO_GARDENER, 10548);
		add(list, PatchType.FLOWER, "Catherby", 2809, 3463,
			ObjectID.FARMING_FLOWER_PATCH_2, VarbitID.FARMING_TRANSMIT_C, NO_GARDENER, 11062);
		add(list, PatchType.FLOWER, "Civitas illa Fortis", 1585, 3098,
			ObjectID.FARMING_FLOWER_PATCH_8, VarbitID.FARMING_TRANSMIT_C, NO_GARDENER, 6192);
		add(list, PatchType.FLOWER, "Falador", 3054, 3307,
			ObjectID.FARMING_FLOWER_PATCH_1, VarbitID.FARMING_TRANSMIT_C, NO_GARDENER, 12083);
		add(list, PatchType.FLOWER, "Farming Guild", 1260, 3725,
			ObjectID.FARMING_FLOWER_PATCH_6, VarbitID.FARMING_TRANSMIT_H, NO_GARDENER, 4922);
		add(list, PatchType.FLOWER, "Hosidius", 1734, 3554,
			ObjectID.FARMING_FLOWER_PATCH_5, VarbitID.FARMING_TRANSMIT_C, NO_GARDENER, 6967);
		add(list, PatchType.FLOWER, "Kastori", 1352, 3022,
			ObjectID.FARMING_FLOWER_PATCH_9, VarbitID.FARMING_TRANSMIT_C, NO_GARDENER, 5423);
		add(list, PatchType.FLOWER, "Port Phasmatys", 3601, 3525,
			ObjectID.FARMING_FLOWER_PATCH_4, VarbitID.FARMING_TRANSMIT_C, NO_GARDENER, 14391);
		add(list, PatchType.FLOWER, "Prifddinas", 3292, 6099,
			ObjectID.FARMING_FLOWER_PATCH_7, VarbitID.FARMING_TRANSMIT_C, NO_GARDENER, 13151);

		add(list, PatchType.TREE, "Auburnvale", 1367, 3322,
			ObjectID.FARMING_TREE_PATCH_7, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_TREE_7, 5427);
		add(list, PatchType.TREE, "Falador", 3004, 3373,
			ObjectID.FARMING_TREE_PATCH_2, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_TREE_2, 11828);
		add(list, PatchType.TREE, "Farming Guild", 1232, 3736,
			ObjectID.FARMING_TREE_PATCH_6, VarbitID.FARMING_TRANSMIT_G, NpcID.FARMING_GARDENER_FARMGUILD_T2, 4922);
		add(list, PatchType.TREE, "Gnome Stronghold", 2436, 3415,
			ObjectID.FARMING_TREE_PATCH_5, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_TREE_GNOME, 9781);
		add(list, PatchType.TREE, "Lumbridge", 3193, 3231,
			ObjectID.FARMING_TREE_PATCH_4, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_TREE_4, 12594);
		add(list, PatchType.TREE, "Taverley", 2936, 3438,
			ObjectID.FARMING_TREE_PATCH_1, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_TREE_1, 11573);
		add(list, PatchType.TREE, "Varrock", 3229, 3459,
			ObjectID.FARMING_TREE_PATCH_3, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_TREE_3_02, 12854);

		add(list, PatchType.FRUIT_TREE, "Brimhaven", 2765, 3213,
			ObjectID.FARMING_FRUIT_TREE_PATCH_3, VarbitID.FARMING_TRANSMIT_A, NpcID.GARTH, 11058);
		add(list, PatchType.FRUIT_TREE, "Catherby", 2860, 3433,
			ObjectID.FARMING_FRUIT_TREE_PATCH_4, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_FRUIT_4, 11317);
		add(list, PatchType.FRUIT_TREE, "Farming Guild", 1242, 3758,
			ObjectID.FARMING_FRUIT_TREE_PATCH_6, VarbitID.FARMING_TRANSMIT_K, NpcID.FARMING_GARDENER_FARMGUILD_T3, 4922);
		add(list, PatchType.FRUIT_TREE, "Gnome Stronghold", 2476, 3446,
			ObjectID.FARMING_FRUIT_TREE_PATCH_1, VarbitID.FARMING_TRANSMIT_B, NpcID.FARMING_GARDENER_FRUIT_1, 9781);
		add(list, PatchType.FRUIT_TREE, "Kastori", 1350, 3057,
			ObjectID.FARMING_FRUIT_TREE_PATCH_7, VarbitID.FARMING_TRANSMIT_B, NpcID.FARMING_GARDENER_FRUIT_7, 5423);
		add(list, PatchType.FRUIT_TREE, "Lletya", 2347, 3162,
			ObjectID.FARMING_FRUIT_TREE_PATCH_5, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_FRUIT_TREE_5, 9265);
		add(list, PatchType.FRUIT_TREE, "Tree Gnome Village", 2490, 3180,
			ObjectID.FARMING_FRUIT_TREE_PATCH_2, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_FRUIT_2, 9777);

		add(list, PatchType.HARDWOOD_TREE, "Anglers' Retreat", 2471, 2703,
			ObjectID.FARMING_HARDWOOD_TREE_PATCH_5, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_HARDWOOD_TREE_5, 9770);
		add(list, PatchType.HARDWOOD_TREE, "Avium Savannah", 1687, 2972,
			ObjectID.FARMING_HARDWOOD_TREE_PATCH_4, VarbitID.FARMING_TRANSMIT_A, NpcID.FROG_QUEST_MARCELLUS, 6702);
		add(list, PatchType.HARDWOOD_TREE, "Fossil Island (east)", 3715, 3835,
			ObjectID.FARMING_HARDWOOD_TREE_PATCH_1, VarbitID.FARMING_TRANSMIT_A, NpcID.FOSSIL_SQUIRREL_GARDENER1, 14651);
		add(list, PatchType.HARDWOOD_TREE, "Fossil Island (middle)", 3708, 3833,
			ObjectID.FARMING_HARDWOOD_TREE_PATCH_2, VarbitID.FARMING_TRANSMIT_B, NpcID.FOSSIL_SQUIRREL_GARDENER2, 14651);
		add(list, PatchType.HARDWOOD_TREE, "Fossil Island (west)", 3702, 3837,
			ObjectID.FARMING_HARDWOOD_TREE_PATCH_3, VarbitID.FARMING_TRANSMIT_C, NpcID.FOSSIL_SQUIRREL_GARDENER3, 14651);

		add(list, PatchType.CALQUAT, "Great Conch", 3129, 2406,
			ObjectID.FARMING_CALQUAT_TREE_PATCH_3, VarbitID.FARMING_TRANSMIT_C, NpcID.FARMING_GARDENER_CALQUAT_3, 12581);
		add(list, PatchType.CALQUAT, "Kastori", 1366, 3033,
			ObjectID.FARMING_CALQUAT_TREE_PATCH_2, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_CALQUAT_2, 5423);
		add(list, PatchType.CALQUAT, "Tai Bwo Wannai", 2795, 3102,
			ObjectID.FARMING_CALQUAT_TREE_PATCH, VarbitID.FARMING_TRANSMIT_A, NpcID.FARMING_GARDENER_CALQUAT, 11056);

		add(list, PatchType.CELASTRUS, "Farming Guild", 1244, 3750,
			ObjectID.FARMING_CELASTRUS_PATCH_1, VarbitID.FARMING_TRANSMIT_L, NpcID.FARMING_GARDENER_FARMGUILD_CELASTRUS, 4922);

		add(list, PatchType.REDWOOD, "Farming Guild", 1228, 3754,
			UNSETTLED, VarbitID.FARMING_TRANSMIT_I, NpcID.FARMING_GARDENER_FARMGUILD_REDWOOD, 4922);

		return Collections.unmodifiableList(list);
	}

	private static void herb(List<PatchLocation> list, String name, int x, int y, int objectId, int varbit,
		int timeTrackingRegion)
	{
		add(list, PatchType.HERB, name, x, y, objectId, varbit, NO_GARDENER, timeTrackingRegion);
	}

	private static void add(List<PatchLocation> list, PatchType type, String name, int x, int y,
		int objectId, int varbit, int gardenerNpcId, int timeTrackingRegion)
	{
		list.add(new PatchLocation(key(type, name), type, name, new WorldPoint(x, y, 0),
			objectId, varbit, gardenerNpcId, timeTrackingRegion));
	}

	static String key(PatchType type, String name)
	{
		String place = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
		return type.name().toLowerCase(Locale.ROOT) + "_" + place;
	}
}
