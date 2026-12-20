package ui.stages;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.stage.Stage;
import model.Controller;

public abstract class Window {

	protected Window() {}
	
	public final void setController(Controller controller) {
		this.controller = controller;
	}
	
	public final Stage getStage() {
		return stage;
	}
	
	public final void initialize() throws IOException {
		if(initialized) return;

		FXMLLoader loader = SceneLoader.loadScene(getSceneDocumentName());
		if(controller != null)
			loader.setControllerFactory(_ -> controller);
		Parent root = loader.load();
		Scene scene = new Scene(root);
		
		if(getStylesheetDocumentName() != null)
			SceneLoader.loadStylesheet(scene, getStylesheetDocumentName());
		
		setupStage(stage);
		
		stage.setScene(scene);
		initialized = true;
	}

	public final void show() {
		if(!initialized) {
			throw new IllegalStateException("Window is not initialized");
		}
		stage.show();
	}

	public final void hide() {
		stage.hide();
	}

	protected abstract String getSceneDocumentName();
	
	protected String getStylesheetDocumentName() {
		return null;
	}
	
	protected void setupStage(Stage stage) {}
	
	protected Controller controller = null;
	private final Stage stage = new Stage();
	private boolean initialized = false;
	
}
