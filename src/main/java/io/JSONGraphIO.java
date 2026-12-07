package io;

import java.io.IOException;
import java.util.*;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import core.graph.Graph;
import core.graph.Neighbor;
import utilities.Validator;

public class JSONGraphIO extends GraphIO {	
	
	public static JSONGraphIO getInstance() {
		return instance;
	}
	
	@Override
	protected Graph parse(String content) throws IOException {
		GraphWrapper wrapper = mapper.readValue(content, GraphWrapper.class);

		if (wrapper == null || wrapper.getAdjacencyList() == null) {
			throw new IOException("JSON graph must contain a non-null adjacencyList field.");
		}

		Graph graph = new Graph();
		
		for (String node : wrapper.getAdjacencyList().keySet()) {
			graph.addNode(node);
		}

		for (Map.Entry<String, List<NeighborWrapper>> entry : wrapper.getAdjacencyList().entrySet()) {
			if (entry.getValue() == null) {
				throw new IOException("Neighbor list for node '" + entry.getKey() + "' cannot be null.");
			}

			for (NeighborWrapper neighbor : entry.getValue()) {
				if (neighbor == null) {
					throw new IOException("Neighbor entry for node '" + entry.getKey() + "' cannot be null.");
				}
				graph.addEdge(entry.getKey(), neighbor.getDestination(), neighbor.getWeight());
			}
		}

		return graph;
	}
	
	@Override
	protected String stringify(Graph graph) throws IOException {
		Validator.requireNonNull(graph);

		GraphWrapper wrapper = new GraphWrapper();
		Map<String, List<NeighborWrapper>> adjacencyList = new HashMap<>();
		for (Map.Entry<String, List<Neighbor>> entry : graph.getAdjacencyList().entrySet()) {
			List<NeighborWrapper> neighbors = new java.util.ArrayList<>();
			for (Neighbor neighbor : entry.getValue()) {
				neighbors.add(new NeighborWrapper(neighbor.getDestination(), neighbor.getWeight()));
			}
			adjacencyList.put(entry.getKey(), neighbors);
		}
		wrapper.setAdjacencyList(adjacencyList);

		return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(wrapper);
	}

	private final ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
	
	private static final JSONGraphIO instance = new JSONGraphIO();
	private JSONGraphIO() {}
	
}
