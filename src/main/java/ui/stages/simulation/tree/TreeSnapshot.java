package ui.stages.simulation.tree;

import java.util.List;

public class TreeSnapshot {

	public TreeSnapshot(List<TreeSnapshotNode> nodes, List<TreeSnapshotEdge> edges, double paneWidth, double paneHeight) {
		this.nodes = nodes;
		this.edges = edges;
		this.paneWidth = paneWidth;
		this.paneHeight = paneHeight;
	}

	public List<TreeSnapshotNode> getNodes() {
		return nodes;
	}

	public List<TreeSnapshotEdge> getEdges() {
		return edges;
	}

	public double getPaneWidth() {
		return paneWidth;
	}

	public double getPaneHeight() {
		return paneHeight;
	}

	private final List<TreeSnapshotNode> nodes;
	private final List<TreeSnapshotEdge> edges;
	private final double paneWidth;
	private final double paneHeight;
}
