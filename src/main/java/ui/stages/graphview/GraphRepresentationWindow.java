package ui.stages.graphview;

import javafx.stage.Stage;
import ui.stages.Window;

public class GraphRepresentationWindow extends Window {
	
	private static final String SCENE_DOCUMENT_NAME = "GraphRepresentation.fxml";
	private static final String STYLESHEET_DOCUMENT_NAME = "GraphRepresentation.css";
	
	public GraphRepresentationWindow(GraphRepresentationController controller) {
		super(controller);
	}
	
	@Override
	protected String getSceneDocumentName() { return SCENE_DOCUMENT_NAME; }

	@Override
	protected String getStylesheetDocumentName() { return STYLESHEET_DOCUMENT_NAME; }
	
	@Override
	protected void setupStage(Stage stage) {
		stage.setTitle("Graph representation");
		stage.setResizable(false);
		stage.setOnCloseRequest(event -> {
			if(!((GraphRepresentationController)controller).getFileHandler().saveFileIfNeeded()) {
				event.consume();
			}
		});
	}
}
