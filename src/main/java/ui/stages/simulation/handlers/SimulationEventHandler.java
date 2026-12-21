package ui.stages.simulation.handlers;

import model.*;
import model.simulation.SimulationModel;
import ui.handlers.EventHandler;
import ui.stages.simulation.SimulationController;

public class SimulationEventHandler extends EventHandler {

	public SimulationEventHandler(SimulationController controller) {
		super(controller);
	}

	@Override
	public void handle(Event event) {
		//List<Object> args = event.getArgs();
		
		switch (event.getType()) {
			case "EXECUTION_TRACE_UPDATED" -> updateExecutionTrace();
			default -> { }
		}
	}

	private void updateExecutionTrace() {
		SimulationController controller = (SimulationController) getController();
		SimulationModel simulationModel = (SimulationModel) controller.getModel(ModelType.SIMULATION);
		
		controller.getPathLabel().setText(String.format("Path: %s", simulationModel.getPath()));
		controller.getPriceLabel().setText(String.format("Price: %d", simulationModel.getPrice()));
		controller.getNumberOfStepsLabel().setText(String.format("Number of steps: %d", simulationModel.getNumberOfSteps()));
	}

}
