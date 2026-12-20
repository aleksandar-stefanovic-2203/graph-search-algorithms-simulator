package ui.stages.graphview.handlers;

import java.util.List;
import java.util.Optional;

import core.graph.Graph;
import model.Event;
import model.ModelType;
import model.graph.GraphModel;
import model.simulation.config.SimulationConfigModel;
import ui.handlers.EventHandler;
import ui.stages.graphview.GraphRepresentationController;
import ui.stages.graphview.models.Edge;
import ui.stages.graphview.models.Node;

public class GraphRepresentationEventHandler extends EventHandler {

	public GraphRepresentationEventHandler(GraphRepresentationController controller) {
		super(controller);
	}

	@Override
	public void handle(Event event) {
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
			case "SIMULATION_CONFIG_CHANGED" -> updateSimulationConfig();
			default -> { }
		}
	}

	private void addNode(String name) {
		GraphRepresentationController controller = (GraphRepresentationController) getController();
		controller.getData().add(controller.getData().size() - 1, new Node(name));
		controller.getNodeOptions().add(name);
	}

	private void removeNode(String name) {
		GraphRepresentationController controller = (GraphRepresentationController) getController();
		controller.getData().removeIf(node -> node.getName().equals(name));
		controller.getData().forEach(node -> node.getEdges().removeIf(edge -> edge.getDestination().equals(name)));
		controller.getNodeOptions().remove(name);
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
		GraphRepresentationController controller = (GraphRepresentationController) getController();
		Node source = findNode(oldName);
		if (source == null || oldName.equals(newName)) {
			return;
		}

		source.setName(newName);
		controller.getData().forEach(node -> node.getEdges().stream()
				.filter(edge -> edge.getDestination().equals(oldName))
				.forEach(edge -> edge.setDestination(newName)));
		
		int index = controller.getNodeOptions().indexOf(oldName);
		if (index != -1) {
			controller.getNodeOptions().set(index, newName);
		}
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
		GraphRepresentationController controller = (GraphRepresentationController) getController();
		controller.getData().clear();
		controller.getData().add(new Node(""));
		
		controller.getNodeOptions().clear();
	}
	
	private void loadGraph() {
		GraphRepresentationController controller = (GraphRepresentationController) getController();
		Graph graph = ((GraphModel) controller.getModel(ModelType.GRAPH)).getGraph();
		controller.getData().clear();
		graph.getAdjacencyList().forEach((nodeName, edges) -> {
			Node node = new Node(nodeName);
			edges.forEach(edge -> node.getEdges().add(new Edge(edge.getDestination(), edge.getWeight())));
			controller.getData().add(node);
		});
		controller.getData().add(new Node(""));
		
		controller.getNodeOptions().clear();
		controller.getNodeOptions().addAll(graph.getAdjacencyList().keySet());
	}
	
	private void updateSimulationConfig() {
		GraphRepresentationController controller = (GraphRepresentationController) getController();
		SimulationConfigModel simulationConfigModel = (SimulationConfigModel) controller.getModel(ModelType.SIMULATION_CONFIG);
		controller.getStartNodeComboBox().setValue(simulationConfigModel.getStartNode());
		controller.getEndNodeComboBox().setValue(simulationConfigModel.getEndNode());
		controller.getAlgorithmComboBox().setValue(simulationConfigModel.getAlgorithm());
	}

	protected Node findNode(String name) {
		GraphRepresentationController controller = (GraphRepresentationController) getController();
		return controller.getData().stream().filter(node -> node.getName().equals(name)).findFirst().orElse(null);
	}
}
