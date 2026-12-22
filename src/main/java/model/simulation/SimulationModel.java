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
		this.currentStepIndex = 0;
		notifyObservers(new SimulationEvent("EXECUTION_TRACE_UPDATED"));
	}
	
	public void goToNextStep() {
		if(this.currentStepIndex < getNumberOfSteps() - 1) {
			this.currentStepIndex++;
			notifyObservers(new SimulationEvent("CURRENT_STEP_INDEX_UPDATED"));
		}
	}
	
	public void goToPreviousStep() {
		if(this.currentStepIndex > 0) {
			this.currentStepIndex--;
			notifyObservers(new SimulationEvent("CURRENT_STEP_INDEX_UPDATED"));
		}
	}
	
	public boolean hasNextStep() {
		return this.currentStepIndex < getNumberOfSteps() - 1;
	}
	
	public boolean hasPreviousStep() {
		return this.currentStepIndex > 0;
	}
	
	public void goToFirstStep() {
		this.currentStepIndex = 0;
		notifyObservers(new SimulationEvent("CURRENT_STEP_INDEX_UPDATED"));
	}
	
	public ExecutionTrace getExecutionTrace() {
		return executionTrace;
	}
	
	public String getPath() {
		if (executionTrace == null)
			return "N/A";

		List<Node> path = executionTrace.getPath();
		if (path == null || path.isEmpty())
			return "N/A";
		
		List<String> nodes = executionTrace.getPath().stream().map(node -> node.getName()).toList();
		return String.join(" -> ", nodes);
	}
	
	public int getPrice() {
		if (executionTrace == null)
			return 0;

		return executionTrace.getPrice() == -1 ? 0 : executionTrace.getPrice();
	}
	
	public int getNumberOfSteps() {
		if (executionTrace == null || executionTrace.getSteps() == null)
			return 0;

		return executionTrace.getSteps().size();
	}
	
	public Step getCurrentStep() {
		if (executionTrace == null || executionTrace.getSteps() == null)
			return null;

		if (currentStepIndex < 0 || currentStepIndex >= executionTrace.getSteps().size())
			return null;

		return executionTrace.getSteps().get(currentStepIndex);
	}
	
	private ExecutionTrace executionTrace = null;
	private int currentStepIndex = 0;

}
