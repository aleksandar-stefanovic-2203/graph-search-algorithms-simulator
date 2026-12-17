package ui;

import core.graph.Graph;
import javafx.application.Application;
import javafx.stage.Stage;
import model.graph.GraphModel;
import ui.stages.graphview.*;

public class Main extends Application {

	@Override
	public void start(Stage primaryStage) throws Exception {
		Graph graph = new Graph();
		GraphModel graphModel = new GraphModel(graph);
		
		GraphRepresentationWindow window = new GraphRepresentationWindow();
		new GraphRepresentationController(window, graphModel);
		
		window.show(primaryStage);
	}
	
	public static void main(String[] args) { Application.launch(args); }
}
