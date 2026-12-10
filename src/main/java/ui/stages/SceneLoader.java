package ui.stages;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import ui.stages.exception.InvalidFileExtensionException;
import utilities.Validator;

public class SceneLoader {
	private static final String SCENES_PATH = "/ui/scenes";
	private static final String STYLESHEETS_PATH = "/ui/stylesheets";
	
	private static final String SCENE_EXTENSION = ".fxml";
	private static final String STYLESHEET_EXTENSION = ".css";
	
	public static Scene loadScene(String sceneName, String stylesheetName) throws IOException {
		Validator.requireNonBlank(sceneName, stylesheetName);
		if(!sceneName.endsWith(SCENE_EXTENSION)) throw new InvalidFileExtensionException(sceneName, SCENE_EXTENSION);
		if(!stylesheetName.endsWith(STYLESHEET_EXTENSION)) throw new InvalidFileExtensionException(stylesheetName, STYLESHEET_EXTENSION);
		
		String scenePath = SCENES_PATH + "/" + sceneName;
		String stylesheetPath = STYLESHEETS_PATH + "/" + stylesheetName;
		
		if(SceneLoader.class.getResource(scenePath) == null) throw new IOException("Scene file not found: " + scenePath);
		if(SceneLoader.class.getResource(stylesheetPath) == null) throw new IOException("Stylesheet file not found: " + stylesheetPath);
		
		Parent root = FXMLLoader.load(SceneLoader.class.getResource(scenePath));
		Scene scene = new Scene(root);
		String stylesheet = SceneLoader.class.getResource(stylesheetPath).toExternalForm();
		scene.getStylesheets().add(stylesheet);
		
		return scene;
	}
	
	public static Scene loadScene(String sceneName) throws IOException {
		Validator.requireNonBlank(sceneName);
		if(!sceneName.endsWith(SCENE_EXTENSION)) throw new InvalidFileExtensionException(sceneName, SCENE_EXTENSION);
		
		String scenePath = SCENES_PATH + "/" + sceneName;
		
		if(SceneLoader.class.getResource(scenePath) == null) throw new IOException("Scene file not found: " + scenePath);
		
		Parent root = FXMLLoader.load(SceneLoader.class.getResource(scenePath));
		Scene scene = new Scene(root);
		
		return scene;
	}
}
