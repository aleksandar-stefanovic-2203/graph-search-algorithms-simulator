package model.simulation;

import java.util.List;

import core.simulation.*;
import model.*;

public class SimulationModel extends Model {

	public SimulationModel() {
		super(ModelType.SIMULATION);
	}
	
	public void setExecutionTrace(ExecutionTrace executionTrace) {
		this.executionTrace = executionTrace;
		notifyObservers(new SimulationEvent("EXECUTION_TRACE_UPDATED"));
	}
	
	public ExecutionTrace getExecutionTrace() {
		return executionTrace;
	}
	
	public String getPath() {
		List<Node> path = executionTrace.getPath();
		if (path == null || path.isEmpty())
			return "N/A";
		
		List<String> nodes = executionTrace.getPath().stream().map(node -> node.getName()).toList();
		return String.join(" -> ", nodes);
	}
	
	public int getPrice() {
		return executionTrace.getPrice() == -1 ? 0 : executionTrace.getPrice();
	}
	
	private ExecutionTrace executionTrace = null;

}
