package com.patchpilot.setup;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RunProgress
{
	public static final int START = -1;

	private String runId;
	private int stop;
	private long startedAt;
	private Map<String, List<String>> done = new LinkedHashMap<>();

	public RunProgress(String runId, int stop)
	{
		this.runId = runId;
		this.stop = stop;
	}

	public RunProgress atStop(int newStop)
	{
		RunProgress copy = new RunProgress(runId, newStop);
		copy.startedAt = startedAt;
		copy.done = new LinkedHashMap<>();
		for (Map.Entry<String, List<String>> entry : done().entrySet())
		{
			copy.done.put(entry.getKey(), new ArrayList<>(entry.getValue()));
		}
		return copy;
	}

	public Map<String, List<String>> done()
	{
		if (done == null)
		{
			done = new LinkedHashMap<>();
		}
		return done;
	}
}
