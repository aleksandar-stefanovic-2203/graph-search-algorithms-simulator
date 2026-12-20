package model.simulation;

import core.simulation.ExecutionTrace;
import model.Model;
import model.ModelType;

public class SimulationModel extends Model {

	public SimulationModel() {
		super(ModelType.SIMULATION);
	}
	
	public ExecutionTrace getExecutionTrace() {
		return executionTrace;
	}
	
	public void setExecutionTrace(ExecutionTrace executionTrace) {
		this.executionTrace = executionTrace;
	}
	
	private ExecutionTrace executionTrace = null;

}
