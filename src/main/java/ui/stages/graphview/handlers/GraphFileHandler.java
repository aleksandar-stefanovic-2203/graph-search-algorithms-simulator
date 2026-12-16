package ui.stages.graphview.handlers;

import java.io.IOException;
import java.util.List;

import core.graph.Graph;
import io.JSONGraphIO;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;
import ui.handlers.FileHandler;
import ui.stages.graphview.GraphRepresentationController;

public class GraphFileHandler extends FileHandler {

	public GraphFileHandler(GraphRepresentationController controller) {
		super(controller);
	}

	@Override
	protected void clear() {
		((GraphRepresentationController) controller).getGraphModel().clear();
	}

	@Override
	protected void load() throws IOException {
		Graph graph = JSONGraphIO.getInstance().load(getFile().getPath());
		((GraphRepresentationController) controller).getGraphModel().load(graph);
	}

	@Override
	protected void save() throws IOException {
		JSONGraphIO.getInstance().save(getFile().getPath(), ((GraphRepresentationController) controller).getGraphModel().getGraph(), true);
	}

	@Override
	protected List<ExtensionFilter> getFileChooserExtensionFilters() {
		return List.of(
			new ExtensionFilter("Graph files (*.json)", "*.json")
		);
	}

	@Override
	protected String getInitialFileName() {
		return "graph.json";
	}

	@Override
	protected Stage getStage() {
		return (Stage) ((GraphRepresentationController) controller).getTableView().getScene().getWindow();
	}

}
