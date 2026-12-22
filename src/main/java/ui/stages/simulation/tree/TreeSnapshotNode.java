package ui.stages.simulation.tree;

public class TreeSnapshotNode {

	public TreeSnapshotNode(String id, String label, int seqNum, int cost, double x, double y) {
		this.id = id;
		this.label = label;
		this.seqNum = seqNum;
		this.cost = cost;
		this.x = x;
		this.y = y;
	}

	public String getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public int getSeqNum() {
		return seqNum;
	}

	public int getCost() {
		return cost;
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}

	private final String id;
	private final String label;
	private final int seqNum;
	private final int cost;
	private final double x;
	private final double y;
}
