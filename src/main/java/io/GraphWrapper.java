package io;

import java.util.List;
import java.util.Map;

public class GraphWrapper {

	public GraphWrapper() {}

	public Map<String, List<NeighborWrapper>> getAdjacencyList() {
		return adjacencyList;
	}

	public void setAdjacencyList(Map<String, List<NeighborWrapper>> adjacencyList) {
		this.adjacencyList = adjacencyList;
	}

	private Map<String, List<NeighborWrapper>> adjacencyList;
}
