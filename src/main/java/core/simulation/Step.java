package core.simulation;

public class Step {
	
	public Step(Node root) {
		this.root = root;
	}
	
	public Node getTreeRoot() {
		return root;
	}
	
	private final Node root;
	
}
