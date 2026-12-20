package ui.stages.simulation;

import java.util.List;

import model.ObservantController;
import model.simulation.SimulationModel;
import utilities.Validator;
import ui.stages.simulation.handlers.SimulationEventHandler;

public class SimulationController extends ObservantController {

	public SimulationController(SimulationWindow window, SimulationModel simulationModel) {
		Validator.requireNonNull(window, simulationModel);
		super(window, List.of(simulationModel));
		setEventHandler(new SimulationEventHandler(this));
	}

}
