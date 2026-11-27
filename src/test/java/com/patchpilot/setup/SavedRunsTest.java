package com.patchpilot.setup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import com.google.gson.Gson;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class SavedRunsTest
{
	private final Gson gson = new Gson();

	@Test
	public void newRunsGetFreeNames()
	{
		SavedRuns runs = new SavedRuns();
		assertEquals("New run", runs.create("New run").getName());
		assertEquals("New run 2", runs.create("New run").getName());
		assertEquals("names clash ignoring case, but keep the player's spelling",
			"new run 3", runs.create("new run").getName());
	}

	@Test
	public void renameKeepsNamesDistinctAndIgnoresBlanks()
	{
		SavedRuns runs = new SavedRuns();
		RunProfile herbs = runs.create("Herb run");
		RunProfile trees = runs.create("Tree run");

		runs.rename(trees, "  ");
		assertEquals("blank keeps the old name", "Tree run", trees.getName());

		runs.rename(trees, "Herb run");
		assertEquals("Herb run 2", trees.getName());

		runs.rename(herbs, "HERB RUN");
		assertEquals("its own name doesn't count as taken", "HERB RUN", herbs.getName());
	}

	@Test
	public void duplicateCopiesStopsUnderANewIdNextToTheOriginal()
	{
		SavedRuns runs = new SavedRuns();
		RunProfile herbs = runs.create("Herb run");
		RunProfile other = runs.create("Other");
		herbs.add(RunStop.patch("herb_catherby"));
		herbs.add(RunStop.bank("catherby"));

		RunProfile copy = runs.duplicate(herbs);
		assertEquals("Herb run copy", copy.getName());
		assertNotEquals(herbs.getId(), copy.getId());
		assertEquals(herbs.getStops(), copy.getStops());
		assertEquals(Arrays.asList(herbs, copy, other), runs.getRuns());

		copy.remove(0);
		assertEquals("the original is untouched", 2, herbs.getStops().size());
	}

	@Test
	public void deleteRemovesOnlyThatRun()
	{
		SavedRuns runs = new SavedRuns();
		RunProfile a = runs.create("A");
		RunProfile b = runs.create("B");
		runs.delete(a.getId());
		assertEquals(Arrays.asList(b), runs.getRuns());
		assertNull(runs.find(a.getId()));
	}

	@Test
	public void stopsMoveAndCount()
	{
		RunProfile run = new SavedRuns().create("Run");
		RunStop catherby = RunStop.patch("herb_catherby");
		RunStop falador = RunStop.patch("herb_falador");
		RunStop bank = RunStop.bank("seers_village");
		run.add(catherby);
		run.add(falador);
		run.add(bank);
		assertEquals(2, run.patchCount());
		assertEquals(1, run.bankCount());

		run.move(2, 1);
		assertEquals(Arrays.asList(catherby, bank, falador), run.getStops());
		run.move(0, 2);
		assertEquals(Arrays.asList(bank, falador, catherby), run.getStops());
		assertTrue(run.contains(falador));
		assertTrue(run.contains(RunStop.patch("herb_falador")));
	}

	@Test
	public void removesAStopWhereverItIs()
	{
		RunProfile run = new SavedRuns().create("Run");
		RunStop catherby = RunStop.patch("herb_catherby");
		RunStop falador = RunStop.patch("herb_falador");
		run.add(catherby);
		run.add(falador);
		assertTrue(run.remove(RunStop.patch("herb_catherby")));
		assertEquals(Arrays.asList(falador), run.getStops());
		assertFalse("not in the run", run.remove(catherby));
	}

	@Test
	public void listsThePatchesNotYetInTheRun()
	{
		RunProfile run = new SavedRuns().create("Run");
		assertEquals(3, run.patchesToAdd(PatchType.CALQUAT).size());

		run.add(RunStop.patch("calquat_kastori"));
		List<PatchLocation> left = run.patchesToAdd(PatchType.CALQUAT);
		assertEquals(2, left.size());
		assertEquals("Great Conch", left.get(0).getName());
		assertEquals("Tai Bwo Wannai", left.get(1).getName());

		run.add(RunStop.patch("calquat_great_conch"));
		run.add(RunStop.patch("calquat_tai_bwo_wannai"));
		assertTrue("all in the run", run.patchesToAdd(PatchType.CALQUAT).isEmpty());
		assertEquals("other types unaffected", 1, run.patchesToAdd(PatchType.REDWOOD).size());
	}

	@Test
	public void stopsKnowWhatTheyAre()
	{
		assertEquals("Catherby herb", RunStop.patch("herb_catherby").patch().getLabel());
		assertEquals("Seers' Village", RunStop.bank("seers_village").bank().getName());
		assertNull(RunStop.patch("seers_village").patch());
		assertFalse("a newer version's patch", RunStop.patch("herb_somewhere_new").isKnown());
	}

	@Test
	public void survivesASaveAndLoad()
	{
		SavedRuns runs = new SavedRuns();
		RunProfile run = runs.create("Herb run");
		run.add(RunStop.patch("herb_catherby"));
		run.add(RunStop.bank("seers_village"));

		SavedRuns loaded = gson.fromJson(gson.toJson(runs), SavedRuns.class);
		assertEquals(1, loaded.getVersion());
		RunProfile back = loaded.find(run.getId());
		assertEquals("Herb run", back.getName());
		assertEquals(run.getStops(), back.getStops());
	}

	@Test
	public void oddSavesStillLoad()
	{
		SavedRuns empty = gson.fromJson("{}", SavedRuns.class);
		assertTrue(empty.getRuns().isEmpty());

		SavedRuns noStops = gson.fromJson("{\"runs\":[{\"id\":\"x\",\"name\":\"Old\"}]}", SavedRuns.class);
		List<RunStop> stops = noStops.find("x").getStops();
		assertTrue(stops.isEmpty());
	}
}
