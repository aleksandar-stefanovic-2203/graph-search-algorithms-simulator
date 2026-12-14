package model.graph;

import java.util.Map;

import model.Event;

public class GraphEvent extends Event {
	
	private static final Map<String, Class<?>[]> TYPES = Map.ofEntries(
			Map.entry("NODE_ADDED",           new Class<?>[]{ String.class }),
			Map.entry("NODE_REMOVED",         new Class<?>[]{ String.class }),
			Map.entry("EDGE_ADDED",           new Class<?>[]{ String.class, String.class, Integer.class }),
			Map.entry("EDGE_REMOVED",         new Class<?>[]{ String.class, String.class }),
			Map.entry("UPDATE_NODE_NAME",     new Class<?>[]{ String.class, String.class }),
			Map.entry("UPDATE_NEIGHBOR_NAME", new Class<?>[]{ String.class, String.class, String.class }),
			Map.entry("UPDATE_EDGE_WEIGHT",   new Class<?>[]{ String.class, String.class, Integer.class }),
			Map.entry("GRAPH_CLEARED",        new Class<?>[] {}),
			Map.entry("GRAPH_LOADED",         new Class<?>[] {})
	);
	
	protected GraphEvent(String type, Object... args) {
		super(type, args);
	}

	@Override
	protected Map<String, Class<?>[]> getValidTypes() {
		return TYPES;
	}

}
