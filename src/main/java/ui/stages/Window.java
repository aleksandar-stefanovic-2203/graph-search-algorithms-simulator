package ui.stages;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.stage.Stage;

public abstract class Window {

	protected Window(Object controller) {
		this.controller = controller;
	}
	
	public final void show(Stage stage) throws IOException {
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
	
	protected final Object controller;
	
}
