/*
 * Copyright (c) 2018 Abex
 * Copyright (c) 2018, NotFoxtrot <https://github.com/NotFoxtrot>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *     list of conditions and the following disclaimer.
 *  2. Redistributions in binary form must reproduce the above copyright notice,
 *     this list of conditions and the following disclaimer in the documentation
 *     and/or other materials provided with the distribution.
 *
 *  THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 *  ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 *  WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 *  DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 *  ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 *  (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 *  LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 *  ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 *  (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 *  SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.patchpilot.status;

import javax.annotation.Nullable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

@Getter
@RequiredArgsConstructor
public enum Plant
{
	WEEDS("Weeds", null, ItemID.WEEDS, 5, 4, 0, 1),
	POTATO("Potato", "potato", ItemID.POTATO, 10, 5, 0, 3),
	ONION("Onion", "onion", ItemID.ONION, 10, 5, 0, 3),
	CABBAGE("Cabbage", "cabbage", ItemID.CABBAGE, 10, 5, 0, 3),
	TOMATO("Tomato", "tomato", ItemID.TOMATO, 10, 5, 0, 3),
	SWEETCORN("Sweetcorn", "sweetcorn", ItemID.SWEETCORN, 10, 7, 0, 3),
	STRAWBERRY("Strawberry", "strawberry", ItemID.STRAWBERRY, 10, 7, 0, 3),
	WATERMELON("Watermelon", "watermelon", ItemID.WATERMELON, 10, 9, 0, 3),
	SNAPE_GRASS("Snape grass", "snape_grass", ItemID.SNAPE_GRASS, 10, 8, 0, 3),
	GUAM("Guam", "guam", ItemID.GUAM_LEAF, 20, 5, 0, 3),
	MARRENTILL("Marrentill", "marrentill", ItemID.MARENTILL, 20, 5, 0, 3),
	TARROMIN("Tarromin", "tarromin", ItemID.TARROMIN, 20, 5, 0, 3),
	HARRALANDER("Harralander", "harralander", ItemID.HARRALANDER, 20, 5, 0, 3),
	RANARR("Ranarr", "ranarr", ItemID.RANARR_WEED, 20, 5, 0, 3),
	TOADFLAX("Toadflax", "toadflax", ItemID.TOADFLAX, 20, 5, 0, 3),
	IRIT("Irit", "irit", ItemID.IRIT_LEAF, 20, 5, 0, 3),
	AVANTOE("Avantoe", "avantoe", ItemID.AVANTOE, 20, 5, 0, 3),
	HUASCA("Huasca", "huasca", ItemID.HUASCA, 20, 5, 0, 3),
	KWUARM("Kwuarm", "kwuarm", ItemID.KWUARM, 20, 5, 0, 3),
	SNAPDRAGON("Snapdragon", "snapdragon", ItemID.SNAPDRAGON, 20, 5, 0, 3),
	CADANTINE("Cadantine", "cadantine", ItemID.CADANTINE, 20, 5, 0, 3),
	LANTADYME("Lantadyme", "lantadyme", ItemID.LANTADYME, 20, 5, 0, 3),
	DWARF_WEED("Dwarf weed", "dwarf_weed", ItemID.DWARF_WEED, 20, 5, 0, 3),
	TORSTOL("Torstol", "torstol", ItemID.TORSTOL, 20, 5, 0, 3),
	ANY_HERB("Herb", null, ItemID.GUAM_LEAF, 20, 5, 0, 3),
	GOUTWEED("Goutweed", null, ItemID.EADGAR_GOUTWEED_HERB, 20, 5, 0, 2),
	MARIGOLD("Marigold", "marigold", ItemID.MARIGOLD, 5, 5, 0, 1),
	ROSEMARY("Rosemary", "rosemary", ItemID.ROSEMARY, 5, 5, 0, 1),
	NASTURTIUM("Nasturtium", "nasturtium", ItemID.NASTURTIUM, 5, 5, 0, 1),
	WOAD("Woad", "woad", ItemID.WOADLEAF, 5, 5, 0, 1),
	LIMPWURT("Limpwurt", "limpwurt", ItemID.LIMPWURT_ROOT, 5, 5, 0, 1),
	SCARECROW("Scarecrow", "scarecrow", ItemID.SCARECROW_COMPLETE, 5, 4, 0, 1),
	WHITE_LILY("White lily", "white_lily", ItemID.WHITELILLY, 5, 5, 0, 1),
	APPLE("Apple", "apple", ItemID.COOKING_APPLE, 160, 7, 45, 7),
	BANANA("Banana", "banana", ItemID.BANANA, 160, 7, 45, 7),
	ORANGE("Orange", "orange", ItemID.ORANGE, 160, 7, 45, 7),
	CURRY("Curry", "curry", ItemID.CURRY_LEAF, 160, 7, 45, 7),
	PINEAPPLE("Pineapple", "pineapple", ItemID.PINEAPPLE, 160, 7, 45, 7),
	PAPAYA("Papaya", "papaya", ItemID.PAPAYA, 160, 7, 45, 7),
	PALM("Palm", "palm", ItemID.COCONUT, 160, 7, 45, 7),
	DRAGONFRUIT("Dragonfruit", "dragonfruit", ItemID.DRAGONFRUIT, 160, 7, 45, 7),
	OAK("Oak", "oak", ItemID.OAK_LOGS, 40, 5, 0, 1),
	WILLOW("Willow", "willow", ItemID.WILLOW_LOGS, 40, 7, 0, 1),
	MAPLE("Maple", "maple", ItemID.MAPLE_LOGS, 40, 9, 0, 1),
	YEW("Yew", "yew", ItemID.YEW_LOGS, 40, 11, 0, 1),
	MAGIC("Magic", "magic", ItemID.MAGIC_LOGS, 40, 13, 0, 1),
	TEAK("Teak", "teak", ItemID.TEAK_LOGS, 640, 8, 0, 1),
	MAHOGANY("Mahogany", "mahogany", ItemID.MAHOGANY_LOGS, 640, 9, 0, 1),
	CAMPHOR("Camphor", "camphor", ItemID.CAMPHOR_LOGS, 640, 9, 0, 1),
	IRONWOOD("Ironwood", "ironwood", ItemID.IRONWOOD_LOGS, 640, 9, 0, 1),
	ROSEWOOD("Rosewood", "rosewood", ItemID.ROSEWOOD_LOGS, 640, 10, 0, 1),
	REDWOOD("Redwood", "redwood", ItemID.REDWOOD_LOGS, 640, 11, 0, 1),
	CALQUAT("Calquat", "calquat", ItemID.CALQUAT_FRUIT, 160, 9, 0, 7),
	CELASTRUS("Celastrus", "celastrus", ItemID.BATTLESTAFF, 160, 6, 0, 4);

	private final String displayName;
	@Nullable
	private final String cropKey;
	private final int itemId;
	private final int growthMinutes;
	private final int stages;
	private final int regrowMinutes;
	private final int harvestStages;
}
