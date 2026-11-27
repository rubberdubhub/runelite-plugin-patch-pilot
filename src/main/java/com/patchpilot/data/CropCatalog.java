package com.patchpilot.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.runelite.api.gameval.ItemID;

public final class CropCatalog
{
	private static final Map<PatchType, List<Crop>> CROPS = build();

	private CropCatalog()
	{
	}

	public static List<Crop> crops(PatchType type)
	{
		return CROPS.getOrDefault(type, Collections.emptyList());
	}

	@Nullable
	public static Crop find(PatchType type, @Nullable String key)
	{
		if (key == null)
		{
			return null;
		}
		for (Crop crop : crops(type))
		{
			if (crop.getKey().equals(key))
			{
				return crop;
			}
		}
		return null;
	}

	public static boolean protectable(PatchType type)
	{
		for (Crop crop : crops(type))
		{
			if (crop.getPayment() != null)
			{
				return true;
			}
		}
		return false;
	}

	private static Map<PatchType, List<Crop>> build()
	{
		Map<PatchType, List<Crop>> map = new EnumMap<>(PatchType.class);

		map.put(PatchType.HERB, list(
			herb("Guam", 9, ItemID.GUAM_SEED, ItemID.GUAM_LEAF, ItemID.UNIDENTIFIED_GUAM, 11, 12.5),
			herb("Marrentill", 14, ItemID.MARRENTILL_SEED, ItemID.MARENTILL, ItemID.UNIDENTIFIED_MARENTILL, 13.5, 15),
			herb("Tarromin", 19, ItemID.TARROMIN_SEED, ItemID.TARROMIN, ItemID.UNIDENTIFIED_TARROMIN, 16, 18),
			herb("Harralander", 26, ItemID.HARRALANDER_SEED, ItemID.HARRALANDER, ItemID.UNIDENTIFIED_HARRALANDER,
				21.5, 24),
			herb("Ranarr", 32, ItemID.RANARR_SEED, ItemID.RANARR_WEED, ItemID.UNIDENTIFIED_RANARR, 27, 30.5),
			herb("Toadflax", 38, ItemID.TOADFLAX_SEED, ItemID.TOADFLAX, ItemID.UNIDENTIFIED_TOADFLAX, 34, 38.5),
			herb("Irit", 44, ItemID.IRIT_SEED, ItemID.IRIT_LEAF, ItemID.UNIDENTIFIED_IRIT, 43, 48.5),
			herb("Avantoe", 50, ItemID.AVANTOE_SEED, ItemID.AVANTOE, ItemID.UNIDENTIFIED_AVANTOE, 54.5, 61.5),
			herb("Kwuarm", 56, ItemID.KWUARM_SEED, ItemID.KWUARM, ItemID.UNIDENTIFIED_KWUARM, 69, 78),
			herb("Snapdragon", 62, ItemID.SNAPDRAGON_SEED, ItemID.SNAPDRAGON, ItemID.UNIDENTIFIED_SNAPDRAGON, 87.5, 98.5),
			herb("Huasca", 65, ItemID.HUASCA_SEED, ItemID.HUASCA, ItemID.UNIDENTIFIED_HUASCA, 86.5, 110),
			herb("Cadantine", 67, ItemID.CADANTINE_SEED, ItemID.CADANTINE, ItemID.UNIDENTIFIED_CADANTINE, 106.5, 120),
			herb("Lantadyme", 73, ItemID.LANTADYME_SEED, ItemID.LANTADYME, ItemID.UNIDENTIFIED_LANTADYME, 134.5, 151.5),
			herb("Dwarf weed", 79, ItemID.DWARF_WEED_SEED, ItemID.DWARF_WEED, ItemID.UNIDENTIFIED_DWARF_WEED, 170.5, 192),
			herb("Torstol", 85, ItemID.TORSTOL_SEED, ItemID.TORSTOL, ItemID.UNIDENTIFIED_TORSTOL, 199.5, 224.5)));

		map.put(PatchType.ALLOTMENT, list(
			seed(PatchType.ALLOTMENT, "Potato", 1, ItemID.POTATO_SEED, ItemID.POTATO,
				pay("Compost", ItemID.BUCKET_COMPOST, ItemID.Cert.BUCKET_COMPOST, 2), 8, 9),
			seed(PatchType.ALLOTMENT, "Onion", 5, ItemID.ONION_SEED, ItemID.ONION,
				pay("Potatoes(10)", ItemID.SACK_POTATO_10, ItemID.Cert.SACK_POTATO_10, 1), 9.5, 10.5),
			seed(PatchType.ALLOTMENT, "Cabbage", 7, ItemID.CABBAGE_SEED, ItemID.CABBAGE,
				pay("Onions(10)", ItemID.SACK_ONION_10, ItemID.Cert.SACK_ONION_10, 1), 10, 11.5),
			seed(PatchType.ALLOTMENT, "Tomato", 12, ItemID.TOMATO_SEED, ItemID.TOMATO,
				pay("Cabbages(10)", ItemID.SACK_CABBAGE_10, ItemID.Cert.SACK_CABBAGE_10, 2), 12.5, 14),
			seed(PatchType.ALLOTMENT, "Sweetcorn", 20, ItemID.SWEETCORN_SEED, ItemID.SWEETCORN,
				pay("Jute fibre", ItemID.JUTE_FIBRE, ItemID.Cert.JUTE_FIBRE, 10), 17, 19),
			seed(PatchType.ALLOTMENT, "Strawberry", 31, ItemID.STRAWBERRY_SEED, ItemID.STRAWBERRY,
				pay("Apples(5)", ItemID.BASKET_APPLE_5, ItemID.Cert.BASKET_APPLE_5, 1), 26, 29),
			seed(PatchType.ALLOTMENT, "Watermelon", 47, ItemID.WATERMELON_SEED, ItemID.WATERMELON,
				pay("Curry leaf", ItemID.CURRY_LEAF, ItemID.Cert.CURRY_LEAF, 10), 48.5, 54.5),
			seed(PatchType.ALLOTMENT, "Snape grass", 61, ItemID.SNAPE_GRASS_SEED, ItemID.SNAPE_GRASS,
				pay("Jangerberries", ItemID.JANGERBERRIES, ItemID.Cert.JANGERBERRIES, 5), 82, 82)));

		map.put(PatchType.FLOWER, list(
			seed(PatchType.FLOWER, "Marigold", 2, ItemID.MARIGOLD_SEED, ItemID.MARIGOLD, null, 8.5, 47),
			seed(PatchType.FLOWER, "Rosemary", 11, ItemID.ROSEMARY_SEED, ItemID.ROSEMARY, null, 12, 66.5),
			seed(PatchType.FLOWER, "Nasturtium", 24, ItemID.NASTURTIUM_SEED, ItemID.NASTURTIUM, null, 19.5, 111),
			seed(PatchType.FLOWER, "Woad", 25, ItemID.WOAD_SEED, ItemID.WOADLEAF, null, 20.5, 115.5),
			seed(PatchType.FLOWER, "Limpwurt", 26, ItemID.LIMPWURT_SEED, ItemID.LIMPWURT_ROOT, null, 21.5, 120),
			seed(PatchType.FLOWER, "White lily", 58, ItemID.WHITE_LILY_SEED, ItemID.WHITELILLY, null, 42, 250)));

		map.put(PatchType.TREE, list(
			tree(PatchType.TREE, "Oak", 15, ItemID.PLANTPOT_OAK_SAPLING, ItemID.OAK_LOGS,
				pay("Tomatoes(5)", ItemID.BASKET_TOMATO_5, ItemID.Cert.BASKET_TOMATO_5, 1), 14, 467.3),
			tree(PatchType.TREE, "Willow", 30, ItemID.PLANTPOT_WILLOW_SAPLING, ItemID.WILLOW_LOGS,
				pay("Apples(5)", ItemID.BASKET_APPLE_5, ItemID.Cert.BASKET_APPLE_5, 1), 25, 1456.5),
			tree(PatchType.TREE, "Maple", 45, ItemID.PLANTPOT_MAPLE_SAPLING, ItemID.MAPLE_LOGS,
				pay("Oranges(5)", ItemID.BASKET_ORANGE_5, ItemID.Cert.BASKET_ORANGE_5, 1), 45, 3403.4),
			tree(PatchType.TREE, "Yew", 60, ItemID.PLANTPOT_YEW_SAPLING, ItemID.YEW_LOGS,
				pay("Cactus spine", ItemID.CACTUS_SPINE, ItemID.Cert.CACTUS_SPINE, 10), 81, 7069.9),
			tree(PatchType.TREE, "Magic", 75, ItemID.PLANTPOT_MAGIC_TREE_SAPLING, ItemID.MAGIC_LOGS,
				pay("Coconut", ItemID.COCONUT, ItemID.Cert.COCONUT, 25), 145.5, 13768.3)));

		map.put(PatchType.FRUIT_TREE, list(
			fruitTree(PatchType.FRUIT_TREE, "Apple", 27, ItemID.PLANTPOT_APPLE_SAPLING, ItemID.COOKING_APPLE,
				pay("Sweetcorn", ItemID.SWEETCORN, ItemID.Cert.SWEETCORN, 9), 22, 1199.5, 8.5),
			fruitTree(PatchType.FRUIT_TREE, "Banana", 33, ItemID.PLANTPOT_BANANA_SAPLING, ItemID.BANANA,
				pay("Apples(5)", ItemID.BASKET_APPLE_5, ItemID.Cert.BASKET_APPLE_5, 4), 28, 1750.5, 10.5),
			fruitTree(PatchType.FRUIT_TREE, "Orange", 39, ItemID.PLANTPOT_ORANGE_SAPLING, ItemID.ORANGE,
				pay("Strawberries(5)", ItemID.BASKET_STRAWBERRY_5, ItemID.Cert.BASKET_STRAWBERRY_5, 3), 35.5, 2470.2, 13.5),
			fruitTree(PatchType.FRUIT_TREE, "Curry", 42, ItemID.PLANTPOT_CURRY_SAPLING, ItemID.CURRY_LEAF,
				pay("Bananas(5)", ItemID.BASKET_BANANA_5, ItemID.Cert.BASKET_BANANA_5, 5), 40, 2906.9, 15),
			fruitTree(PatchType.FRUIT_TREE, "Pineapple", 51, ItemID.PLANTPOT_PINEAPPLE_SAPLING, ItemID.PINEAPPLE,
				pay("Watermelon", ItemID.WATERMELON, ItemID.Cert.WATERMELON, 10), 57, 4605.7, 21.5),
			fruitTree(PatchType.FRUIT_TREE, "Papaya", 57, ItemID.PLANTPOT_PAPAYA_SAPLING, ItemID.PAPAYA,
				pay("Pineapple", ItemID.PINEAPPLE, ItemID.Cert.PINEAPPLE, 10), 72, 6146.4, 27),
			fruitTree(PatchType.FRUIT_TREE, "Palm", 68, ItemID.PLANTPOT_PALM_SAPLING, ItemID.COCONUT,
				pay("Papaya fruit", ItemID.PAPAYA, ItemID.Cert.PAPAYA, 15), 110.5, 10150.1, 41.5),
			fruitTree(PatchType.FRUIT_TREE, "Dragonfruit", 81, ItemID.PLANTPOT_DRAGONFRUIT_SAPLING, ItemID.DRAGONFRUIT,
				pay("Coconut", ItemID.COCONUT, ItemID.Cert.COCONUT, 15), 140, 17335, 70)));

		map.put(PatchType.HARDWOOD_TREE, list(
			tree(PatchType.HARDWOOD_TREE, "Teak", 35, ItemID.PLANTPOT_TEAK_SAPLING, ItemID.TEAK_LOGS,
				pay("Limpwurt root", ItemID.LIMPWURT_ROOT, ItemID.Cert.LIMPWURT_ROOT, 15), 35, 7290),
			tree(PatchType.HARDWOOD_TREE, "Mahogany", 55, ItemID.PLANTPOT_MAHOGANY_SAPLING, ItemID.MAHOGANY_LOGS,
				pay("Yanillian hops", ItemID.YANILLIAN_HOPS, ItemID.Cert.YANILLIAN_HOPS, 25), 63, 15720),
			tree(PatchType.HARDWOOD_TREE, "Camphor", 66, ItemID.PLANTPOT_CAMPHOR_SAPLING, ItemID.CAMPHOR_LOGS,
				pay("White berries", ItemID.WHITE_BERRIES, ItemID.Cert.WHITE_BERRIES, 10), 88, 17840),
			tree(PatchType.HARDWOOD_TREE, "Ironwood", 80, ItemID.PLANTPOT_IRONWOOD_SAPLING, ItemID.IRONWOOD_LOGS,
				pay("Curry leaf", ItemID.CURRY_LEAF, ItemID.Cert.CURRY_LEAF, 10), 145, 20380),
			tree(PatchType.HARDWOOD_TREE, "Rosewood", 92, ItemID.PLANTPOT_ROSEWOOD_SAPLING, ItemID.ROSEWOOD_LOGS,
				pay("Dragonfruit", ItemID.DRAGONFRUIT, ItemID.Cert.DRAGONFRUIT, 8), 252, 23100)));

		map.put(PatchType.CALQUAT, list(
			fruitTree(PatchType.CALQUAT, "Calquat", 72, ItemID.PLANTPOT_CALQUAT_SAPLING, ItemID.CALQUAT_FRUIT,
				pay("Poison ivy berries", ItemID.POISONIVY_BERRIES, ItemID.Cert.POISONIVY_BERRIES, 8), 129.5, 12096, 48.5)));

		map.put(PatchType.CELASTRUS, list(
			fruitTree(PatchType.CELASTRUS, "Celastrus", 85, ItemID.PLANTPOT_CELASTRUS_TREE_SAPLING, ItemID.CELASTRUS_WOOD,
				pay("Potato cactus", ItemID.CACTUS_POTATO, ItemID.Cert.CACTUS_POTATO, 8), 200, 14130, 23.5)));

		map.put(PatchType.REDWOOD, list(
			tree(PatchType.REDWOOD, "Redwood", 90, ItemID.PLANTPOT_REDWOOD_TREE_SAPLING, ItemID.REDWOOD_LOGS,
				pay("Dragonfruit", ItemID.DRAGONFRUIT, ItemID.Cert.DRAGONFRUIT, 6), 230, 22450)));

		return Collections.unmodifiableMap(map);
	}

	private static Crop herb(String name, int level, int seedId, int herbId, int grimyId, double plantXp,
		double harvestXp)
	{
		return new Crop(key(name), PatchType.HERB, name, name + " seed", seedId, herbId, grimyId, level, null,
			plantXp, 0, harvestXp);
	}

	private static Crop seed(PatchType type, String name, int level, int seedId, int produceId,
		@Nullable Payment payment, double plantXp, double harvestXp)
	{
		return new Crop(key(name), type, name, name + " seed", seedId, produceId, produceId, level, payment,
			plantXp, 0, harvestXp);
	}

	private static Crop tree(PatchType type, String name, int level, int saplingId, int logsId, Payment payment,
		double plantXp, double checkXp)
	{
		return new Crop(key(name), type, name, name + " sapling", saplingId, logsId, -1, level, payment,
			plantXp, checkXp, 0);
	}

	private static Crop fruitTree(PatchType type, String name, int level, int saplingId, int produceId,
		Payment payment, double plantXp, double checkXp, double harvestXp)
	{
		return new Crop(key(name), type, name, name + " sapling", saplingId, produceId, produceId, level, payment,
			plantXp, checkXp, harvestXp);
	}

	private static Payment pay(String itemName, int itemId, int notedItemId, int quantity)
	{
		return new Payment(itemName, itemId, notedItemId, quantity);
	}

	private static String key(String name)
	{
		return name.toLowerCase(Locale.ROOT).replace(' ', '_');
	}

	private static List<Crop> list(Crop... crops)
	{
		List<Crop> list = new ArrayList<>();
		Collections.addAll(list, crops);
		return Collections.unmodifiableList(list);
	}
}
