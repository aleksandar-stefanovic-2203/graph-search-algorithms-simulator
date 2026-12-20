package ui;

import java.io.IOException;
import java.util.Map;

import model.graph.GraphModel;
import model.simulation.SimulationModel;
import model.simulation.config.SimulationConfigModel;
import ui.alert.Alert;
import ui.stages.Window;
import ui.stages.graphview.GraphRepresentationController;
import ui.stages.graphview.GraphRepresentationWindow;
import ui.stages.simulation.*;

public final class SceneNavigator {

	private final Map<WindowName, Window> windows = Map.of(
		WindowName.GRAPH_REPRESENTATION, new GraphRepresentationWindow(),
		WindowName.SIMULATION, new SimulationWindow()
	);

	public static SceneNavigator getInstance() {
		return instance;
	}

	public void showInitialScene() {
		showWindow(WindowName.GRAPH_REPRESENTATION);
	}

	public void showWindow(WindowName windowName) {
		getWindow(windowName).show();
	}

	public void hideWindow(WindowName windowName) {
		getWindow(windowName).hide();
	}
	
	private Window getWindow(WindowName windowName) {
		Window window = windows.get(windowName);
		if(window == null) {
			throw new IllegalArgumentException("Window not found: " + windowName);
		}
		return window;
	}

	private SceneNavigator() {
		initializeControllers();
		initializeWindows();
	}

	private void initializeControllers() {
		new GraphRepresentationController(
			(GraphRepresentationWindow) getWindow(WindowName.GRAPH_REPRESENTATION),
			graphModel,
			simulationConfigModel,
			simulationModel
		);
		new SimulationController(
			(SimulationWindow) getWindow(WindowName.SIMULATION),
			simulationModel
		);
	}

	private void initializeWindows() {
		windows.forEach((name, window) -> {
			try {
				window.initialize();
			} catch(IOException e) {
				Alert.error("Failed to load window: " + name + "\n" + e.getMessage());
			}
		});
	}

	private final GraphModel graphModel = new GraphModel();
	private final SimulationConfigModel simulationConfigModel = new SimulationConfigModel();
	private final SimulationModel simulationModel = new SimulationModel();
	
	private static final SceneNavigator instance = new SceneNavigator();
}
