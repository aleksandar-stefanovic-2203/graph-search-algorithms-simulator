package ui.stages.simulation;

import javafx.stage.Stage;
import ui.stages.Window;

public class SimulationWindow extends Window {

	private static final String SCENE_DOCUMENT_NAME = "Simulation.fxml";
	private static final String STYLESHEET_DOCUMENT_NAME = "Simulation.css";
	
	@Override
	protected String getSceneDocumentName() { return SCENE_DOCUMENT_NAME; }
	
	@Override
	protected String getStylesheetDocumentName() { return STYLESHEET_DOCUMENT_NAME; }
	
	@Override
	protected void setupStage(Stage stage) {
		stage.setTitle("Simulation");
		stage.setResizable(false);
	}

}
