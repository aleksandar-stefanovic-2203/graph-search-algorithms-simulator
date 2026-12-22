package ui.stages.simulation;

import java.util.List;

import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import model.ModelType;
import model.ObservantController;
import model.simulation.SimulationModel;
import utilities.Validator;
import ui.stages.simulation.handlers.SimulationEventHandler;

public class SimulationController extends ObservantController {

	@FXML
	private Pane treePane;
	@FXML
	private ScrollPane treeScrollPane;
	@FXML
	private Button previousButton, nextButton;
	@FXML
	private Label pathLabel, priceLabel, numberOfStepsLabel;

	private double dragStartSceneX;
	private double dragStartSceneY;
	private double dragStartHValue;
	private double dragStartVValue;
	
	public SimulationController(SimulationWindow window, SimulationModel simulationModel) {
		Validator.requireNonNull(window, simulationModel);
		super(window, List.of(simulationModel));
		setEventHandler(new SimulationEventHandler(this));
	}

	public Pane getTreePane() {
		return treePane;
	}

	public ScrollPane getTreeScrollPane() {
		return treeScrollPane;
	}
	
	public Button getPreviousButton() {
		return previousButton;
	}
	
	public Button getNextButton() {
		return nextButton;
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
	public void goToNextStep() {
		SimulationModel simulationModel = (SimulationModel) getModel(ModelType.SIMULATION);
		simulationModel.goToNextStep();
	}
	
	@FXML
	public void goToPreviousStep() {
		SimulationModel simulationModel = (SimulationModel) getModel(ModelType.SIMULATION);
		simulationModel.goToPreviousStep();
	}

	@FXML
	public void onTreePaneMousePressed(MouseEvent mouseEvent) {
		dragStartSceneX = mouseEvent.getSceneX();
		dragStartSceneY = mouseEvent.getSceneY();
		dragStartHValue = treeScrollPane.getHvalue();
		dragStartVValue = treeScrollPane.getVvalue();
	}

	@FXML
	public void onTreePaneMouseDragged(MouseEvent mouseEvent) {
		Bounds viewportBounds = treeScrollPane.getViewportBounds();
		Bounds contentBounds = treePane.getLayoutBounds();

		double horizontalRange = contentBounds.getWidth() - viewportBounds.getWidth();
		double verticalRange = contentBounds.getHeight() - viewportBounds.getHeight();

		if (horizontalRange > 0.0) {
			double deltaX = mouseEvent.getSceneX() - dragStartSceneX;
			double hValue = dragStartHValue - (deltaX / horizontalRange);
			treeScrollPane.setHvalue(clamp(hValue));
		}

		if (verticalRange > 0.0) {
			double deltaY = mouseEvent.getSceneY() - dragStartSceneY;
			double vValue = dragStartVValue - (deltaY / verticalRange);
			treeScrollPane.setVvalue(clamp(vValue));
		}
	}

	private static double clamp(double value) {
		return Math.max(0.0, Math.min(1.0, value));
	}
	
}