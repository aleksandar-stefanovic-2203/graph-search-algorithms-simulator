package model.simulation;

import java.util.Map;

import model.Event;

public class SimulationEvent extends Event {

	private static final Map<String, Class<?>[]> TYPES = Map.ofEntries(
		Map.entry("EXECUTION_TRACE_UPDATED", new Class<?>[]{}),
		Map.entry("CURRENT_STEP_INDEX_UPDATED", new Class<?>[]{})
	);
	
	protected SimulationEvent(String type, Object... args) {
		super(type, args);
	}

	@Override
	protected Map<String, Class<?>[]> getValidTypes() {
		return TYPES;
	}

}
