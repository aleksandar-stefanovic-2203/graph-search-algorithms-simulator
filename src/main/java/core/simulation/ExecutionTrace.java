package core.simulation;

import java.util.List;

public class ExecutionTrace {
	
	public ExecutionTrace() {}
	
	public List<Node> getPath() {
		return path;
	}

	public int getPrice() {
		return price;
	}

	public List<Step> getSteps() {
		return steps;
	}

	public void setPath(List<Node> path) {
		this.path = path;
	}

	public void setPrice(int price) {
		this.price = price;
	}

	public void setSteps(List<Step> steps) {
		this.steps = steps;
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("ExecutionTrace [path=");
		sb.append(path);
		sb.append(", price=");
		sb.append(price);
		sb.append(", steps=");
		sb.append(steps);
		sb.append("]");
		return sb.toString();
	}
	
	private List<Node> path = null;
	private int price = -1;
	
	private List<Step> steps = null;
	
}
