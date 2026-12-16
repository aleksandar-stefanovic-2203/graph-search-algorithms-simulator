package ui.stages.graphview.handlers;

import java.util.List;
import java.util.Optional;

import core.graph.Graph;
import model.Event;
import ui.stages.graphview.GraphRepresentationController;
import ui.stages.graphview.models.Edge;
import ui.stages.graphview.models.Node;

public class GraphTableSynchronizer {

	private final GraphRepresentationController controller;

	public GraphTableSynchronizer(GraphRepresentationController controller) {
		this.controller = controller;
	}

	public void apply(Event event) {
		List<Object> args = event.getArgs();

		switch (event.getType()) {
			case "NODE_ADDED" -> addNode((String) args.get(0));
			case "NODE_REMOVED" -> removeNode((String) args.get(0));
			case "EDGE_ADDED" -> addEdge((String) args.get(0), (String) args.get(1), (Integer) args.get(2));
			case "EDGE_REMOVED" -> removeEdge((String) args.get(0), (String) args.get(1));
			case "UPDATE_NODE_NAME" -> renameNode((String) args.get(0), (String) args.get(1));
			case "UPDATE_NEIGHBOR_NAME" -> renameNeighbor((String) args.get(0), (String) args.get(1), (String) args.get(2));
			case "UPDATE_EDGE_WEIGHT" -> updateEdgeWeight((String) args.get(0), (String) args.get(1), (Integer) args.get(2));
			case "GRAPH_CLEARED" -> clearGraph();
			case "GRAPH_LOADED" -> loadGraph();
			default -> { }
		}
	}

	private void addNode(String name) {
		controller.getData().add(controller.getData().size() - 1, new Node(name));
	}

	private void removeNode(String name) {
		controller.getData().removeIf(node -> node.getName().equals(name));
		controller.getData().forEach(node -> node.getEdges().removeIf(edge -> edge.getDestination().equals(name)));
	}

	private void addEdge(String from, String to, int weight) {
		Node source = findNode(from);
		if (source != null) {
			source.getEdges().add(new Edge(to, weight));
		}
	}

	private void removeEdge(String from, String to) {
		Node source = findNode(from);
		if (source != null) {
			source.getEdges().removeIf(edge -> edge.getDestination().equals(to));
		}
	}

	private void renameNode(String oldName, String newName) {
		Node source = findNode(oldName);
		if (source == null || oldName.equals(newName)) {
			return;
		}

		source.setName(newName);
		controller.getData().forEach(node -> node.getEdges().stream()
				.filter(edge -> edge.getDestination().equals(oldName))
				.forEach(edge -> edge.setDestination(newName)));
	}

	private void renameNeighbor(String nodeName, String oldNeighbor, String newNeighbor) {
		findEdge(nodeName, oldNeighbor).ifPresent(edge -> edge.setDestination(newNeighbor));
	}

	private void updateEdgeWeight(String from, String to, int newWeight) {
		findEdge(from, to).ifPresent(edge -> edge.setWeight(newWeight));
	}

	private Optional<Edge> findEdge(String from, String to) {
		Node source = findNode(from);
		if (source == null) {
			return Optional.empty();
		}
		return source.getEdges().stream()
				.filter(edge -> edge.getDestination().equals(to))
				.findFirst();
	}
	
	private void clearGraph() {
		controller.getData().clear();
		controller.getData().add(new Node(""));
	}
	
	private void loadGraph() {
		Graph graph = controller.getGraphModel().getGraph();
		controller.getData().clear();
		graph.getAdjacencyList().forEach((nodeName, edges) -> {
			Node node = new Node(nodeName);
			edges.forEach(edge -> node.getEdges().add(new Edge(edge.getDestination(), edge.getWeight())));
			controller.getData().add(node);
		});
		controller.getData().add(new Node(""));
	}

	protected Node findNode(String name) {
		return controller.getData().stream().filter(node -> node.getName().equals(name)).findFirst().orElse(null);
	}
}