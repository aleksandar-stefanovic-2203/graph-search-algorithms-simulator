package ui.stages.graphview.handlers;

import java.io.IOException;
import java.util.List;

import core.graph.Graph;
import io.JSONGraphIO;
import javafx.stage.FileChooser.ExtensionFilter;
import model.ModelType;
import model.ObservantController;
import model.graph.GraphModel;
import ui.handlers.FileHandler;
import ui.stages.graphview.GraphRepresentationController;

public class GraphFileHandler extends FileHandler {

	public GraphFileHandler(GraphRepresentationController controller) {
		super(controller);
	}

	@Override
	protected void clear() {
		((GraphModel) ((ObservantController) controller).getModel(ModelType.GRAPH)).clear();
	}

	@Override
	protected void load() throws IOException {
		Graph graph = JSONGraphIO.getInstance().load(getFile().getPath());
		((GraphModel) ((ObservantController) controller).getModel(ModelType.GRAPH)).load(graph);
	}

	@Override
	protected void save() throws IOException {
		JSONGraphIO.getInstance().save(getFile().getPath(), ((GraphModel) ((ObservantController) controller).getModel(ModelType.GRAPH)).getGraph(), true);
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

}
