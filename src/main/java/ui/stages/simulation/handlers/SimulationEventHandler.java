package ui.stages.simulation.handlers;

import java.util.List;

import core.simulation.ExecutionTrace;
import core.simulation.Step;
import javafx.geometry.Bounds;
import javafx.scene.control.ScrollPane;
import model.*;
import model.simulation.SimulationModel;
import ui.handlers.EventHandler;
import ui.stages.simulation.SimulationController;
import ui.stages.simulation.tree.TreePaneRenderer;
import ui.stages.simulation.tree.TreeSnapshot;
import ui.stages.simulation.tree.TreeSnapshotFactory;

public class SimulationEventHandler extends EventHandler {

	private final TreeSnapshotFactory snapshotFactory = new TreeSnapshotFactory();
	private final TreePaneRenderer treeRenderer = new TreePaneRenderer();

	public SimulationEventHandler(SimulationController controller) {
		super(controller);
	}

	@Override
	public void handle(Event event) {
		//List<Object> args = event.getArgs();
		
		switch (event.getType()) {
			case "EXECUTION_TRACE_UPDATED" -> updateExecutionTrace();
			case "CURRENT_STEP_INDEX_UPDATED" -> updateTreeView(false);
			default -> { }
		}
	}

	private void updateExecutionTrace() {
		SimulationController controller = (SimulationController) getController();
		SimulationModel simulationModel = (SimulationModel) controller.getModel(ModelType.SIMULATION);
		
		controller.getPathLabel().setText(String.format("Path: %s", simulationModel.getPath()));
		controller.getPriceLabel().setText(String.format("Price: %d", simulationModel.getPrice()));
		controller.getNumberOfStepsLabel().setText(String.format("Number of steps: %d", simulationModel.getNumberOfSteps()));
		
		updateTreeView(true);
	}

	private void updateTreeView(boolean resetScrollPosition) {
		SimulationController controller = (SimulationController) getController();
		SimulationModel simulationModel = (SimulationModel) controller.getModel(ModelType.SIMULATION);
		
		controller.getNextButton().setDisable(!simulationModel.hasNextStep());
		controller.getPreviousButton().setDisable(!simulationModel.hasPreviousStep());
		
		Step step = simulationModel.getCurrentStep();
		ScrollPane treeScrollPane = controller.getTreeScrollPane();
		Bounds viewport = treeScrollPane.getViewportBounds();
		double viewportWidth = viewport.getWidth() > 0.0 ? viewport.getWidth() : treeScrollPane.getPrefWidth();
		double viewportHeight = viewport.getHeight() > 0.0 ? viewport.getHeight() : treeScrollPane.getPrefHeight();

		ExecutionTrace trace = simulationModel.getExecutionTrace();
		List<Step> steps = trace != null ? trace.getSteps() : null;
		Step layoutStep = (steps != null && !steps.isEmpty()) ? steps.get(steps.size() - 1) : step;

		TreeSnapshot snapshot = snapshotFactory.create(step, layoutStep, viewportWidth, viewportHeight);
		treeRenderer.render(controller.getTreePane(), snapshot);

		if (resetScrollPosition) {
			treeScrollPane.setHvalue(0.5);
			treeScrollPane.setVvalue(0.0);
		}
	}
	
}
