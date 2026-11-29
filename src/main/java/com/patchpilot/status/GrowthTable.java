/*
 * Copyright (c) 2019 Abex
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

import com.patchpilot.data.PatchType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import lombok.Value;

final class GrowthTable
{
	@Value
	private static class Range
	{
		int from;
		int to;
		Plant plant;
		CropState state;
		int sign;
		int base;
	}

	private static final Map<PatchType, List<Range>> RANGES = new EnumMap<>(PatchType.class);

	static
	{
		row(PatchType.ALLOTMENT, 0, 3, Plant.WEEDS, CropState.GROWING, -1, 3);
		row(PatchType.ALLOTMENT, 4, 5, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 6, 9, Plant.POTATO, CropState.GROWING, 1, -6);
		row(PatchType.ALLOTMENT, 10, 12, Plant.POTATO, CropState.HARVESTABLE, 1, -10);
		row(PatchType.ALLOTMENT, 13, 16, Plant.ONION, CropState.GROWING, 1, -13);
		row(PatchType.ALLOTMENT, 17, 19, Plant.ONION, CropState.HARVESTABLE, 1, -17);
		row(PatchType.ALLOTMENT, 20, 23, Plant.CABBAGE, CropState.GROWING, 1, -20);
		row(PatchType.ALLOTMENT, 24, 26, Plant.CABBAGE, CropState.HARVESTABLE, 1, -24);
		row(PatchType.ALLOTMENT, 27, 30, Plant.TOMATO, CropState.GROWING, 1, -27);
		row(PatchType.ALLOTMENT, 31, 33, Plant.TOMATO, CropState.HARVESTABLE, 1, -31);
		row(PatchType.ALLOTMENT, 34, 39, Plant.SWEETCORN, CropState.GROWING, 1, -34);
		row(PatchType.ALLOTMENT, 40, 42, Plant.SWEETCORN, CropState.HARVESTABLE, 1, -40);
		row(PatchType.ALLOTMENT, 43, 48, Plant.STRAWBERRY, CropState.GROWING, 1, -43);
		row(PatchType.ALLOTMENT, 49, 51, Plant.STRAWBERRY, CropState.HARVESTABLE, 1, -49);
		row(PatchType.ALLOTMENT, 52, 59, Plant.WATERMELON, CropState.GROWING, 1, -52);
		row(PatchType.ALLOTMENT, 60, 62, Plant.WATERMELON, CropState.HARVESTABLE, 1, -60);
		row(PatchType.ALLOTMENT, 63, 69, Plant.SNAPE_GRASS, CropState.GROWING, 1, -63);
		row(PatchType.ALLOTMENT, 70, 73, Plant.POTATO, CropState.GROWING, 1, -70);
		row(PatchType.ALLOTMENT, 74, 76, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 77, 80, Plant.ONION, CropState.GROWING, 1, -77);
		row(PatchType.ALLOTMENT, 81, 83, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 84, 87, Plant.CABBAGE, CropState.GROWING, 1, -84);
		row(PatchType.ALLOTMENT, 88, 90, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 91, 94, Plant.TOMATO, CropState.GROWING, 1, -91);
		row(PatchType.ALLOTMENT, 95, 97, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 98, 103, Plant.SWEETCORN, CropState.GROWING, 1, -98);
		row(PatchType.ALLOTMENT, 104, 106, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 107, 112, Plant.STRAWBERRY, CropState.GROWING, 1, -107);
		row(PatchType.ALLOTMENT, 113, 115, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 116, 123, Plant.WATERMELON, CropState.GROWING, 1, -116);
		row(PatchType.ALLOTMENT, 124, 127, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 128, 134, Plant.SNAPE_GRASS, CropState.GROWING, 1, -128);
		row(PatchType.ALLOTMENT, 135, 137, Plant.POTATO, CropState.DISEASED, 1, -134);
		row(PatchType.ALLOTMENT, 138, 140, Plant.SNAPE_GRASS, CropState.HARVESTABLE, 1, -138);
		row(PatchType.ALLOTMENT, 141, 141, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 142, 144, Plant.ONION, CropState.DISEASED, 1, -141);
		row(PatchType.ALLOTMENT, 145, 148, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 149, 151, Plant.CABBAGE, CropState.DISEASED, 1, -148);
		row(PatchType.ALLOTMENT, 152, 155, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 156, 158, Plant.TOMATO, CropState.DISEASED, 1, -155);
		row(PatchType.ALLOTMENT, 159, 162, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 163, 167, Plant.SWEETCORN, CropState.DISEASED, 1, -162);
		row(PatchType.ALLOTMENT, 168, 171, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 172, 176, Plant.STRAWBERRY, CropState.DISEASED, 1, -171);
		row(PatchType.ALLOTMENT, 177, 180, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 181, 187, Plant.WATERMELON, CropState.DISEASED, 1, -180);
		row(PatchType.ALLOTMENT, 188, 192, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 193, 195, Plant.SNAPE_GRASS, CropState.DEAD, 1, -192);
		row(PatchType.ALLOTMENT, 196, 198, Plant.SNAPE_GRASS, CropState.DISEASED, 1, -195);
		row(PatchType.ALLOTMENT, 199, 201, Plant.POTATO, CropState.DEAD, 1, -198);
		row(PatchType.ALLOTMENT, 202, 204, Plant.SNAPE_GRASS, CropState.DISEASED, 1, -198);
		row(PatchType.ALLOTMENT, 205, 205, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 206, 208, Plant.ONION, CropState.DEAD, 1, -205);
		row(PatchType.ALLOTMENT, 209, 211, Plant.SNAPE_GRASS, CropState.DEAD, 1, -205);
		row(PatchType.ALLOTMENT, 212, 212, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 213, 215, Plant.CABBAGE, CropState.DEAD, 1, -212);
		row(PatchType.ALLOTMENT, 216, 219, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 220, 222, Plant.TOMATO, CropState.DEAD, 1, -219);
		row(PatchType.ALLOTMENT, 223, 226, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 227, 231, Plant.SWEETCORN, CropState.DEAD, 1, -226);
		row(PatchType.ALLOTMENT, 232, 235, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 236, 240, Plant.STRAWBERRY, CropState.DEAD, 1, -235);
		row(PatchType.ALLOTMENT, 241, 244, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.ALLOTMENT, 245, 251, Plant.WATERMELON, CropState.DEAD, 1, -244);
		row(PatchType.ALLOTMENT, 252, 255, Plant.WEEDS, CropState.GROWING, 0, 3);

		row(PatchType.HERB, 0, 3, Plant.WEEDS, CropState.GROWING, -1, 3);
		row(PatchType.HERB, 4, 7, Plant.GUAM, CropState.GROWING, 1, -4);
		row(PatchType.HERB, 8, 10, Plant.GUAM, CropState.HARVESTABLE, -1, 10);
		row(PatchType.HERB, 11, 14, Plant.MARRENTILL, CropState.GROWING, 1, -11);
		row(PatchType.HERB, 15, 17, Plant.MARRENTILL, CropState.HARVESTABLE, -1, 17);
		row(PatchType.HERB, 18, 21, Plant.TARROMIN, CropState.GROWING, 1, -18);
		row(PatchType.HERB, 22, 24, Plant.TARROMIN, CropState.HARVESTABLE, -1, 24);
		row(PatchType.HERB, 25, 28, Plant.HARRALANDER, CropState.GROWING, 1, -25);
		row(PatchType.HERB, 29, 31, Plant.HARRALANDER, CropState.HARVESTABLE, -1, 31);
		row(PatchType.HERB, 32, 35, Plant.RANARR, CropState.GROWING, 1, -32);
		row(PatchType.HERB, 36, 38, Plant.RANARR, CropState.HARVESTABLE, -1, 38);
		row(PatchType.HERB, 39, 42, Plant.TOADFLAX, CropState.GROWING, 1, -39);
		row(PatchType.HERB, 43, 45, Plant.TOADFLAX, CropState.HARVESTABLE, -1, 45);
		row(PatchType.HERB, 46, 49, Plant.IRIT, CropState.GROWING, 1, -46);
		row(PatchType.HERB, 50, 52, Plant.IRIT, CropState.HARVESTABLE, -1, 52);
		row(PatchType.HERB, 53, 56, Plant.AVANTOE, CropState.GROWING, 1, -53);
		row(PatchType.HERB, 57, 59, Plant.AVANTOE, CropState.HARVESTABLE, -1, 59);
		row(PatchType.HERB, 60, 63, Plant.HUASCA, CropState.GROWING, 1, -60);
		row(PatchType.HERB, 64, 66, Plant.HUASCA, CropState.HARVESTABLE, -1, 66);
		row(PatchType.HERB, 67, 67, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.HERB, 68, 71, Plant.KWUARM, CropState.GROWING, 1, -68);
		row(PatchType.HERB, 72, 74, Plant.KWUARM, CropState.HARVESTABLE, -1, 74);
		row(PatchType.HERB, 75, 78, Plant.SNAPDRAGON, CropState.GROWING, 1, -75);
		row(PatchType.HERB, 79, 81, Plant.SNAPDRAGON, CropState.HARVESTABLE, -1, 81);
		row(PatchType.HERB, 82, 85, Plant.CADANTINE, CropState.GROWING, 1, -82);
		row(PatchType.HERB, 86, 88, Plant.CADANTINE, CropState.HARVESTABLE, -1, 88);
		row(PatchType.HERB, 89, 92, Plant.LANTADYME, CropState.GROWING, 1, -89);
		row(PatchType.HERB, 93, 95, Plant.LANTADYME, CropState.HARVESTABLE, -1, 95);
		row(PatchType.HERB, 96, 99, Plant.DWARF_WEED, CropState.GROWING, 1, -96);
		row(PatchType.HERB, 100, 102, Plant.DWARF_WEED, CropState.HARVESTABLE, -1, 102);
		row(PatchType.HERB, 103, 106, Plant.TORSTOL, CropState.GROWING, 1, -103);
		row(PatchType.HERB, 107, 109, Plant.TORSTOL, CropState.HARVESTABLE, -1, 109);
		row(PatchType.HERB, 128, 130, Plant.GUAM, CropState.DISEASED, 1, -127);
		row(PatchType.HERB, 131, 133, Plant.MARRENTILL, CropState.DISEASED, 1, -130);
		row(PatchType.HERB, 134, 136, Plant.TARROMIN, CropState.DISEASED, 1, -133);
		row(PatchType.HERB, 137, 139, Plant.HARRALANDER, CropState.DISEASED, 1, -136);
		row(PatchType.HERB, 140, 142, Plant.RANARR, CropState.DISEASED, 1, -139);
		row(PatchType.HERB, 143, 145, Plant.TOADFLAX, CropState.DISEASED, 1, -142);
		row(PatchType.HERB, 146, 148, Plant.IRIT, CropState.DISEASED, 1, -145);
		row(PatchType.HERB, 149, 151, Plant.AVANTOE, CropState.DISEASED, 1, -148);
		row(PatchType.HERB, 152, 154, Plant.KWUARM, CropState.DISEASED, 1, -151);
		row(PatchType.HERB, 155, 157, Plant.SNAPDRAGON, CropState.DISEASED, 1, -154);
		row(PatchType.HERB, 158, 160, Plant.CADANTINE, CropState.DISEASED, 1, -157);
		row(PatchType.HERB, 161, 163, Plant.LANTADYME, CropState.DISEASED, 1, -160);
		row(PatchType.HERB, 164, 166, Plant.DWARF_WEED, CropState.DISEASED, 1, -163);
		row(PatchType.HERB, 167, 169, Plant.TORSTOL, CropState.DISEASED, 1, -166);
		row(PatchType.HERB, 170, 172, Plant.ANY_HERB, CropState.DEAD, 1, -169);
		row(PatchType.HERB, 173, 175, Plant.HUASCA, CropState.DISEASED, 1, -172);
		row(PatchType.HERB, 176, 191, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.HERB, 192, 195, Plant.GOUTWEED, CropState.GROWING, 1, -192);
		row(PatchType.HERB, 196, 197, Plant.GOUTWEED, CropState.HARVESTABLE, -1, 197);
		row(PatchType.HERB, 198, 200, Plant.GOUTWEED, CropState.DISEASED, 1, -197);
		row(PatchType.HERB, 201, 203, Plant.GOUTWEED, CropState.DEAD, 1, -200);
		row(PatchType.HERB, 204, 219, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.HERB, 221, 255, Plant.WEEDS, CropState.GROWING, 0, 3);

		row(PatchType.FLOWER, 0, 3, Plant.WEEDS, CropState.GROWING, -1, 3);
		row(PatchType.FLOWER, 4, 7, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 8, 11, Plant.MARIGOLD, CropState.GROWING, 1, -8);
		row(PatchType.FLOWER, 12, 12, Plant.MARIGOLD, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FLOWER, 13, 16, Plant.ROSEMARY, CropState.GROWING, 1, -13);
		row(PatchType.FLOWER, 17, 17, Plant.ROSEMARY, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FLOWER, 18, 21, Plant.NASTURTIUM, CropState.GROWING, 1, -18);
		row(PatchType.FLOWER, 22, 22, Plant.NASTURTIUM, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FLOWER, 23, 26, Plant.WOAD, CropState.GROWING, 1, -23);
		row(PatchType.FLOWER, 27, 27, Plant.WOAD, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FLOWER, 28, 31, Plant.LIMPWURT, CropState.GROWING, 1, -28);
		row(PatchType.FLOWER, 32, 32, Plant.LIMPWURT, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FLOWER, 33, 35, Plant.SCARECROW, CropState.GROWING, -1, 35);
		row(PatchType.FLOWER, 36, 36, Plant.SCARECROW, CropState.GROWING, 0, 0);
		row(PatchType.FLOWER, 37, 40, Plant.WHITE_LILY, CropState.GROWING, 1, -37);
		row(PatchType.FLOWER, 41, 41, Plant.WHITE_LILY, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FLOWER, 42, 71, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 72, 75, Plant.MARIGOLD, CropState.GROWING, 1, -72);
		row(PatchType.FLOWER, 76, 76, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 77, 80, Plant.ROSEMARY, CropState.GROWING, 1, -77);
		row(PatchType.FLOWER, 81, 81, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 82, 85, Plant.NASTURTIUM, CropState.GROWING, 1, -82);
		row(PatchType.FLOWER, 86, 86, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 87, 90, Plant.WOAD, CropState.GROWING, 1, -87);
		row(PatchType.FLOWER, 91, 91, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 92, 95, Plant.LIMPWURT, CropState.GROWING, 1, -92);
		row(PatchType.FLOWER, 96, 100, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 101, 104, Plant.WHITE_LILY, CropState.GROWING, 1, -101);
		row(PatchType.FLOWER, 105, 136, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 137, 139, Plant.MARIGOLD, CropState.DISEASED, 1, -136);
		row(PatchType.FLOWER, 140, 141, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 142, 144, Plant.ROSEMARY, CropState.DISEASED, 1, -141);
		row(PatchType.FLOWER, 145, 146, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 147, 149, Plant.NASTURTIUM, CropState.DISEASED, 1, -146);
		row(PatchType.FLOWER, 150, 151, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 152, 154, Plant.WOAD, CropState.DISEASED, 1, -151);
		row(PatchType.FLOWER, 155, 156, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 157, 159, Plant.LIMPWURT, CropState.DISEASED, 1, -156);
		row(PatchType.FLOWER, 160, 165, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 166, 168, Plant.WHITE_LILY, CropState.DISEASED, 1, -165);
		row(PatchType.FLOWER, 169, 200, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 201, 204, Plant.MARIGOLD, CropState.DEAD, 1, -200);
		row(PatchType.FLOWER, 205, 205, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 206, 209, Plant.ROSEMARY, CropState.DEAD, 1, -205);
		row(PatchType.FLOWER, 210, 210, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 211, 214, Plant.NASTURTIUM, CropState.DEAD, 1, -210);
		row(PatchType.FLOWER, 215, 215, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 216, 219, Plant.WOAD, CropState.DEAD, 1, -215);
		row(PatchType.FLOWER, 220, 220, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 221, 224, Plant.LIMPWURT, CropState.DEAD, 1, -220);
		row(PatchType.FLOWER, 225, 229, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FLOWER, 230, 233, Plant.WHITE_LILY, CropState.DEAD, 1, -229);
		row(PatchType.FLOWER, 234, 255, Plant.WEEDS, CropState.GROWING, 0, 3);

		row(PatchType.FRUIT_TREE, 0, 3, Plant.WEEDS, CropState.GROWING, -1, 3);
		row(PatchType.FRUIT_TREE, 4, 7, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FRUIT_TREE, 8, 13, Plant.APPLE, CropState.GROWING, 1, -8);
		row(PatchType.FRUIT_TREE, 14, 20, Plant.APPLE, CropState.HARVESTABLE, 1, -14);
		row(PatchType.FRUIT_TREE, 21, 26, Plant.APPLE, CropState.DISEASED, 1, -20);
		row(PatchType.FRUIT_TREE, 27, 32, Plant.APPLE, CropState.DEAD, 1, -26);
		row(PatchType.FRUIT_TREE, 33, 33, Plant.APPLE, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FRUIT_TREE, 34, 34, Plant.APPLE, CropState.GROWING, 0, 6);
		row(PatchType.FRUIT_TREE, 35, 40, Plant.BANANA, CropState.GROWING, 1, -35);
		row(PatchType.FRUIT_TREE, 41, 47, Plant.BANANA, CropState.HARVESTABLE, 1, -41);
		row(PatchType.FRUIT_TREE, 48, 53, Plant.BANANA, CropState.DISEASED, 1, -47);
		row(PatchType.FRUIT_TREE, 54, 59, Plant.BANANA, CropState.DEAD, 1, -53);
		row(PatchType.FRUIT_TREE, 60, 60, Plant.BANANA, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FRUIT_TREE, 61, 61, Plant.BANANA, CropState.GROWING, 0, 6);
		row(PatchType.FRUIT_TREE, 62, 71, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FRUIT_TREE, 72, 77, Plant.ORANGE, CropState.GROWING, 1, -72);
		row(PatchType.FRUIT_TREE, 78, 84, Plant.ORANGE, CropState.HARVESTABLE, 1, -78);
		row(PatchType.FRUIT_TREE, 85, 89, Plant.ORANGE, CropState.DISEASED, 1, -84);
		row(PatchType.FRUIT_TREE, 90, 90, Plant.ORANGE, CropState.DISEASED, 0, 6);
		row(PatchType.FRUIT_TREE, 91, 96, Plant.ORANGE, CropState.DEAD, 1, -90);
		row(PatchType.FRUIT_TREE, 97, 97, Plant.ORANGE, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FRUIT_TREE, 98, 98, Plant.ORANGE, CropState.GROWING, 0, 6);
		row(PatchType.FRUIT_TREE, 99, 104, Plant.CURRY, CropState.GROWING, 1, -99);
		row(PatchType.FRUIT_TREE, 105, 111, Plant.CURRY, CropState.HARVESTABLE, 1, -105);
		row(PatchType.FRUIT_TREE, 112, 117, Plant.CURRY, CropState.DISEASED, 1, -111);
		row(PatchType.FRUIT_TREE, 118, 123, Plant.CURRY, CropState.DEAD, 1, -117);
		row(PatchType.FRUIT_TREE, 124, 124, Plant.CURRY, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FRUIT_TREE, 125, 125, Plant.CURRY, CropState.GROWING, 0, 6);
		row(PatchType.FRUIT_TREE, 126, 135, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FRUIT_TREE, 136, 141, Plant.PINEAPPLE, CropState.GROWING, 1, -136);
		row(PatchType.FRUIT_TREE, 142, 148, Plant.PINEAPPLE, CropState.HARVESTABLE, 1, -142);
		row(PatchType.FRUIT_TREE, 149, 154, Plant.PINEAPPLE, CropState.DISEASED, 1, -148);
		row(PatchType.FRUIT_TREE, 155, 160, Plant.PINEAPPLE, CropState.DEAD, 1, -154);
		row(PatchType.FRUIT_TREE, 161, 161, Plant.PINEAPPLE, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FRUIT_TREE, 162, 162, Plant.PINEAPPLE, CropState.GROWING, 0, 6);
		row(PatchType.FRUIT_TREE, 163, 168, Plant.PAPAYA, CropState.GROWING, 1, -163);
		row(PatchType.FRUIT_TREE, 169, 175, Plant.PAPAYA, CropState.HARVESTABLE, 1, -169);
		row(PatchType.FRUIT_TREE, 176, 181, Plant.PAPAYA, CropState.DISEASED, 1, -175);
		row(PatchType.FRUIT_TREE, 182, 187, Plant.PAPAYA, CropState.DEAD, 1, -181);
		row(PatchType.FRUIT_TREE, 188, 188, Plant.PAPAYA, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FRUIT_TREE, 189, 189, Plant.PAPAYA, CropState.GROWING, 0, 6);
		row(PatchType.FRUIT_TREE, 190, 199, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.FRUIT_TREE, 200, 205, Plant.PALM, CropState.GROWING, 1, -200);
		row(PatchType.FRUIT_TREE, 206, 212, Plant.PALM, CropState.HARVESTABLE, 1, -206);
		row(PatchType.FRUIT_TREE, 213, 218, Plant.PALM, CropState.DISEASED, 1, -212);
		row(PatchType.FRUIT_TREE, 219, 224, Plant.PALM, CropState.DEAD, 1, -218);
		row(PatchType.FRUIT_TREE, 225, 225, Plant.PALM, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FRUIT_TREE, 226, 226, Plant.PALM, CropState.GROWING, 0, 6);
		row(PatchType.FRUIT_TREE, 227, 232, Plant.DRAGONFRUIT, CropState.GROWING, 1, -227);
		row(PatchType.FRUIT_TREE, 233, 239, Plant.DRAGONFRUIT, CropState.HARVESTABLE, 1, -233);
		row(PatchType.FRUIT_TREE, 240, 245, Plant.DRAGONFRUIT, CropState.DISEASED, 1, -239);
		row(PatchType.FRUIT_TREE, 246, 251, Plant.DRAGONFRUIT, CropState.DEAD, 1, -245);
		row(PatchType.FRUIT_TREE, 252, 252, Plant.DRAGONFRUIT, CropState.HARVESTABLE, 0, 0);
		row(PatchType.FRUIT_TREE, 253, 253, Plant.DRAGONFRUIT, CropState.GROWING, 0, 6);
		row(PatchType.FRUIT_TREE, 254, 255, Plant.WEEDS, CropState.GROWING, 0, 3);

		row(PatchType.TREE, 0, 3, Plant.WEEDS, CropState.GROWING, -1, 3);
		row(PatchType.TREE, 4, 7, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 8, 11, Plant.OAK, CropState.GROWING, 1, -8);
		row(PatchType.TREE, 12, 12, Plant.OAK, CropState.GROWING, 0, 4);
		row(PatchType.TREE, 13, 13, Plant.OAK, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 14, 14, Plant.OAK, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 15, 20, Plant.WILLOW, CropState.GROWING, 1, -15);
		row(PatchType.TREE, 21, 21, Plant.WILLOW, CropState.GROWING, 0, 6);
		row(PatchType.TREE, 22, 22, Plant.WILLOW, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 23, 23, Plant.WILLOW, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 24, 31, Plant.MAPLE, CropState.GROWING, 1, -24);
		row(PatchType.TREE, 32, 32, Plant.MAPLE, CropState.GROWING, 0, 8);
		row(PatchType.TREE, 33, 33, Plant.MAPLE, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 34, 34, Plant.MAPLE, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 35, 44, Plant.YEW, CropState.GROWING, 1, -35);
		row(PatchType.TREE, 45, 45, Plant.YEW, CropState.GROWING, 0, 10);
		row(PatchType.TREE, 46, 46, Plant.YEW, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 47, 47, Plant.YEW, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 48, 59, Plant.MAGIC, CropState.GROWING, 1, -48);
		row(PatchType.TREE, 60, 60, Plant.MAGIC, CropState.GROWING, 0, 12);
		row(PatchType.TREE, 61, 61, Plant.MAGIC, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 62, 62, Plant.MAGIC, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 63, 72, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 73, 75, Plant.OAK, CropState.DISEASED, 1, -72);
		row(PatchType.TREE, 77, 77, Plant.OAK, CropState.DISEASED, 0, 4);
		row(PatchType.TREE, 78, 79, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 80, 84, Plant.WILLOW, CropState.DISEASED, 1, -79);
		row(PatchType.TREE, 86, 86, Plant.WILLOW, CropState.DISEASED, 0, 6);
		row(PatchType.TREE, 87, 88, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 89, 95, Plant.MAPLE, CropState.DISEASED, 1, -88);
		row(PatchType.TREE, 97, 97, Plant.MAPLE, CropState.DISEASED, 0, 8);
		row(PatchType.TREE, 98, 99, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 100, 108, Plant.YEW, CropState.DISEASED, 1, -99);
		row(PatchType.TREE, 110, 110, Plant.YEW, CropState.DISEASED, 0, 10);
		row(PatchType.TREE, 111, 112, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 113, 123, Plant.MAGIC, CropState.DISEASED, 1, -112);
		row(PatchType.TREE, 125, 125, Plant.MAGIC, CropState.DISEASED, 0, 12);
		row(PatchType.TREE, 126, 136, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 137, 139, Plant.OAK, CropState.DEAD, 1, -136);
		row(PatchType.TREE, 141, 141, Plant.OAK, CropState.DEAD, 0, 4);
		row(PatchType.TREE, 142, 143, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 144, 148, Plant.WILLOW, CropState.DEAD, 1, -143);
		row(PatchType.TREE, 150, 150, Plant.WILLOW, CropState.DEAD, 0, 6);
		row(PatchType.TREE, 151, 152, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 153, 159, Plant.MAPLE, CropState.DEAD, 1, -152);
		row(PatchType.TREE, 161, 161, Plant.MAPLE, CropState.DEAD, 0, 8);
		row(PatchType.TREE, 162, 163, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 164, 172, Plant.YEW, CropState.DEAD, 1, -163);
		row(PatchType.TREE, 174, 174, Plant.YEW, CropState.DEAD, 0, 10);
		row(PatchType.TREE, 175, 176, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 177, 187, Plant.MAGIC, CropState.DEAD, 1, -176);
		row(PatchType.TREE, 189, 189, Plant.MAGIC, CropState.DEAD, 0, 12);
		row(PatchType.TREE, 190, 191, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.TREE, 192, 197, Plant.WILLOW, CropState.HARVESTABLE, 0, 0);
		row(PatchType.TREE, 198, 255, Plant.WEEDS, CropState.GROWING, 0, 3);

		row(PatchType.HARDWOOD_TREE, 0, 3, Plant.WEEDS, CropState.GROWING, -1, 3);
		row(PatchType.HARDWOOD_TREE, 4, 7, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.HARDWOOD_TREE, 8, 14, Plant.TEAK, CropState.GROWING, 1, -8);
		row(PatchType.HARDWOOD_TREE, 15, 15, Plant.TEAK, CropState.GROWING, 0, 7);
		row(PatchType.HARDWOOD_TREE, 16, 16, Plant.TEAK, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 17, 17, Plant.TEAK, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 18, 23, Plant.TEAK, CropState.DISEASED, 1, -17);
		row(PatchType.HARDWOOD_TREE, 24, 29, Plant.TEAK, CropState.DEAD, 1, -23);
		row(PatchType.HARDWOOD_TREE, 30, 37, Plant.MAHOGANY, CropState.GROWING, 1, -30);
		row(PatchType.HARDWOOD_TREE, 38, 38, Plant.MAHOGANY, CropState.GROWING, 0, 8);
		row(PatchType.HARDWOOD_TREE, 39, 39, Plant.MAHOGANY, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 40, 40, Plant.MAHOGANY, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 41, 47, Plant.MAHOGANY, CropState.DISEASED, 1, -40);
		row(PatchType.HARDWOOD_TREE, 48, 54, Plant.MAHOGANY, CropState.DEAD, 1, -47);
		row(PatchType.HARDWOOD_TREE, 55, 62, Plant.CAMPHOR, CropState.GROWING, 1, -55);
		row(PatchType.HARDWOOD_TREE, 63, 63, Plant.CAMPHOR, CropState.GROWING, 0, 8);
		row(PatchType.HARDWOOD_TREE, 64, 64, Plant.CAMPHOR, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 65, 65, Plant.CAMPHOR, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 66, 72, Plant.CAMPHOR, CropState.DISEASED, 1, -65);
		row(PatchType.HARDWOOD_TREE, 73, 79, Plant.CAMPHOR, CropState.DEAD, 1, -72);
		row(PatchType.HARDWOOD_TREE, 80, 87, Plant.IRONWOOD, CropState.GROWING, 1, -80);
		row(PatchType.HARDWOOD_TREE, 88, 88, Plant.IRONWOOD, CropState.GROWING, 0, 8);
		row(PatchType.HARDWOOD_TREE, 89, 89, Plant.IRONWOOD, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 90, 90, Plant.IRONWOOD, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 91, 97, Plant.IRONWOOD, CropState.DISEASED, 1, -90);
		row(PatchType.HARDWOOD_TREE, 98, 104, Plant.IRONWOOD, CropState.DEAD, 1, -97);
		row(PatchType.HARDWOOD_TREE, 105, 113, Plant.ROSEWOOD, CropState.GROWING, 1, -105);
		row(PatchType.HARDWOOD_TREE, 114, 114, Plant.ROSEWOOD, CropState.GROWING, 0, 9);
		row(PatchType.HARDWOOD_TREE, 115, 115, Plant.ROSEWOOD, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 116, 116, Plant.ROSEWOOD, CropState.HARVESTABLE, 0, 0);
		row(PatchType.HARDWOOD_TREE, 117, 124, Plant.ROSEWOOD, CropState.DISEASED, 1, -116);
		row(PatchType.HARDWOOD_TREE, 125, 132, Plant.ROSEWOOD, CropState.DEAD, 1, -124);
		row(PatchType.HARDWOOD_TREE, 133, 255, Plant.WEEDS, CropState.GROWING, 0, 3);

		row(PatchType.REDWOOD, 0, 3, Plant.WEEDS, CropState.GROWING, -1, 3);
		row(PatchType.REDWOOD, 4, 7, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.REDWOOD, 8, 17, Plant.REDWOOD, CropState.GROWING, 1, -8);
		row(PatchType.REDWOOD, 18, 18, Plant.REDWOOD, CropState.HARVESTABLE, 0, 0);
		row(PatchType.REDWOOD, 19, 27, Plant.REDWOOD, CropState.DISEASED, 1, -18);
		row(PatchType.REDWOOD, 28, 36, Plant.REDWOOD, CropState.DEAD, 1, -27);
		row(PatchType.REDWOOD, 37, 37, Plant.REDWOOD, CropState.GROWING, 0, 10);
		row(PatchType.REDWOOD, 41, 55, Plant.REDWOOD, CropState.HARVESTABLE, 0, 0);

		row(PatchType.CALQUAT, 0, 3, Plant.WEEDS, CropState.GROWING, -1, 3);
		row(PatchType.CALQUAT, 4, 11, Plant.CALQUAT, CropState.GROWING, 1, -4);
		row(PatchType.CALQUAT, 12, 18, Plant.CALQUAT, CropState.HARVESTABLE, 1, -12);
		row(PatchType.CALQUAT, 19, 25, Plant.CALQUAT, CropState.DISEASED, 1, -18);
		row(PatchType.CALQUAT, 26, 33, Plant.CALQUAT, CropState.DEAD, 1, -25);
		row(PatchType.CALQUAT, 34, 34, Plant.CALQUAT, CropState.GROWING, 0, 8);
		row(PatchType.CALQUAT, 35, 255, Plant.WEEDS, CropState.GROWING, 0, 3);

		row(PatchType.CELASTRUS, 0, 3, Plant.WEEDS, CropState.GROWING, -1, 3);
		row(PatchType.CELASTRUS, 4, 7, Plant.WEEDS, CropState.GROWING, 0, 3);
		row(PatchType.CELASTRUS, 8, 12, Plant.CELASTRUS, CropState.GROWING, 1, -8);
		row(PatchType.CELASTRUS, 13, 13, Plant.CELASTRUS, CropState.GROWING, 0, 5);
		row(PatchType.CELASTRUS, 14, 16, Plant.CELASTRUS, CropState.HARVESTABLE, -1, 17);
		row(PatchType.CELASTRUS, 17, 17, Plant.CELASTRUS, CropState.HARVESTABLE, 0, 0);
		row(PatchType.CELASTRUS, 18, 22, Plant.CELASTRUS, CropState.DISEASED, 1, -17);
		row(PatchType.CELASTRUS, 23, 27, Plant.CELASTRUS, CropState.DEAD, 1, -22);
		row(PatchType.CELASTRUS, 28, 28, Plant.CELASTRUS, CropState.HARVESTABLE, 0, 0);
		row(PatchType.CELASTRUS, 29, 255, Plant.WEEDS, CropState.GROWING, 0, 3);
	}

	private GrowthTable()
	{
	}

	@Nullable
	static PatchReading read(PatchType type, int value)
	{
		for (Range range : RANGES.getOrDefault(type, Collections.emptyList()))
		{
			if (value >= range.from && value <= range.to)
			{
				return new PatchReading(range.plant, range.state, range.sign * value + range.base);
			}
		}
		return null;
	}

	private static void row(PatchType type, int from, int to, Plant plant, CropState state, int sign, int base)
	{
		RANGES.computeIfAbsent(type, t -> new ArrayList<>()).add(new Range(from, to, plant, state, sign, base));
	}
}
