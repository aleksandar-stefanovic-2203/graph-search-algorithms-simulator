package ui.stages;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GraphRepresentation extends Application {

	private static final String SCENE_DOCUMENT_NAME = "GraphRepresentation.fxml";
	//private static final String STYLESHEET_DOCUMENT_NAME = "GraphRepresentation.css";
	
	@Override
	public void start(Stage primaryStage) throws Exception {
		Scene scene = SceneLoader.loadScene(SCENE_DOCUMENT_NAME);
		primaryStage.setScene(scene);
		primaryStage.show();
	}
	
	public static void main(String[] args) {
		launch(args);
	}

}
