package model.simulation.config;

import java.util.Map;

import model.Event;

public class SimulationConfigEvent extends Event {

	private static final Map<String, Class<?>[]> TYPES = Map.ofEntries(
		Map.entry("SIMULATION_CONFIG_CHANGED", new Class<?>[]{})
	);
	
	protected SimulationConfigEvent(String type, Object... args) {
		super(type, args);
	}

	@Override
	protected Map<String, Class<?>[]> getValidTypes() {
		return TYPES;
	}

}
