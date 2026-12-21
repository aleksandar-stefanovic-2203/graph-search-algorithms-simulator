package ui.stages.simulation;

import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import model.ObservantController;
import model.simulation.SimulationModel;
import utilities.Validator;
import ui.stages.simulation.handlers.SimulationEventHandler;

public class SimulationController extends ObservantController {

	@FXML
	private Pane treePane;
	@FXML
	private Button previousButton, nextButton;
	@FXML
	private Label pathLabel, priceLabel, numberOfStepsLabel;
	
	public SimulationController(SimulationWindow window, SimulationModel simulationModel) {
		Validator.requireNonNull(window, simulationModel);
		super(window, List.of(simulationModel));
		setEventHandler(new SimulationEventHandler(this));
	}

	public Label getPathLabel() {
		return pathLabel;
	}
	
	public Label getPriceLabel() {
		return priceLabel;
	}
	
	public Label getNumberOfStepsLabel() {
		return numberOfStepsLabel;
	}
	
	@FXML
	public void goToPreviousStep() {
		System.out.println("Going to previous step");
	}
	
	@FXML
	public void goToNextStep() {
		System.out.println("Going to next step");
	}
	
}
