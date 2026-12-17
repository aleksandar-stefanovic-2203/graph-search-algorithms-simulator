package ui.stages;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.stage.Stage;
import model.Controller;

public abstract class Window {

	protected Window() {}
	
	public final void setController(Controller<? extends Window> controller) {
		this.controller = controller;
	}
	
	public final Stage getStage() {
		return stage;
	}
	
	public final void show(Stage stage) throws IOException {
		this.stage = stage;
		
		FXMLLoader loader = SceneLoader.loadScene(getSceneDocumentName());
		if(controller != null)
			loader.setControllerFactory(_ -> controller);
		Parent root = loader.load();
		Scene scene = new Scene(root);
		
		if(getStylesheetDocumentName() != null)
			SceneLoader.loadStylesheet(scene, getStylesheetDocumentName());
		
		setupStage(stage);
		
		stage.setScene(scene);
		stage.show();
	}

	protected abstract String getSceneDocumentName();
	
	protected String getStylesheetDocumentName() {
		return null;
	}
	
	protected void setupStage(Stage stage) {}
	
	protected Controller<? extends Window> controller = null;
	protected Stage stage = null;
	
}
