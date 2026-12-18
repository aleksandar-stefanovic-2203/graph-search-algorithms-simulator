package ui;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

	@Override
	public void start(Stage primaryStage) throws Exception {
		primaryStage.hide();
		SceneNavigator.getInstance().showInitialScene();
	}
	
	public static void main(String[] args) { Application.launch(args); }
	
}