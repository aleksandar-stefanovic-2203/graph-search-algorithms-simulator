package model.graph;

import core.graph.Graph;
import model.*;

public class GraphModel extends Model {
	
	public GraphModel(Graph graph) {
		super(ModelType.GRAPH);
		this.graph = graph;
	}
	
	public Graph getGraph() {
		return graph;
	}
	
	public void addNode(String node) {
		graph.addNode(node);
		notifyObservers(new GraphEvent("NODE_ADDED", node));
	}
	
	public void addEdge(String startNode, String endNode, int weight) {
		graph.addEdge(startNode, endNode, weight);
		notifyObservers(new GraphEvent("EDGE_ADDED", startNode, endNode, weight));
	}
	
	public void removeNode(String node) {
		graph.removeNode(node);
		notifyObservers(new GraphEvent("NODE_REMOVED", node));
	}
	
	public void removeEdge(String startNode, String endNode) {
		graph.removeEdge(startNode, endNode);
		notifyObservers(new GraphEvent("EDGE_REMOVED", startNode, endNode));
	}
	
	public void updateNodeName(String node, String newName) {
		graph.updateNodeName(node, newName);
		notifyObservers(new GraphEvent("UPDATE_NODE_NAME", node, newName));
	}
	
	public void updateNeighborName(String node, String oldNeighbor, String newNeighbor) {
		graph.updateNeighborName(node, oldNeighbor, newNeighbor);
		notifyObservers(new GraphEvent("UPDATE_NEIGHBOR_NAME", node, oldNeighbor, newNeighbor));
	}
	
	public void updateEdgeWeight(String startNode, String endNode, int newWeight) {
		graph.updateEdgeWeight(startNode, endNode, newWeight);
		notifyObservers(new GraphEvent("UPDATE_EDGE_WEIGHT", startNode, endNode, newWeight));
	}
	
	public void clear() {
		graph.clear();
		notifyObservers(new GraphEvent("GRAPH_CLEARED"));
	}
	
	public void load(Graph graph) {
		this.graph = graph;
		notifyObservers(new GraphEvent("GRAPH_LOADED"));
	}
	
	private Graph graph;
	
}
