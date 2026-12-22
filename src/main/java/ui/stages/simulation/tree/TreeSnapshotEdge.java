package ui.stages.simulation.tree;

public class TreeSnapshotEdge {

	public TreeSnapshotEdge(String fromId, String toId) {
		this.fromId = fromId;
		this.toId = toId;
	}

	public String getFromId() {
		return fromId;
	}

	public String getToId() {
		return toId;
	}

	private final String fromId;
	private final String toId;
}
