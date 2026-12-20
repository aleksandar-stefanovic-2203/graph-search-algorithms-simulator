package ui.stages.graphview;

import java.util.List;

import core.algorithms.Algorithm;
import core.graph.Graph;
import core.simulation.ExecutionTrace;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.*;
import model.Event;
import model.ModelType;
import model.ObservantController;
import model.graph.GraphModel;
import model.simulation.SimulationModel;
import model.simulation.config.SimulationConfigModel;
import ui.SceneNavigator;
import ui.WindowName;
import ui.handlers.ActionHandler;
import ui.stages.graphview.handlers.EdgeColumnFactory;
import ui.stages.graphview.handlers.GraphFileHandler;
import ui.stages.graphview.handlers.GraphRepresentationEventHandler;
import ui.stages.graphview.models.*;
import utilities.Validator;

// TODO: fix bug: application continues after closing window when using arrow keys to navigate table
public class GraphRepresentationController extends ObservantController {
	@FXML
	private TableView<Node> tableView;
	@FXML
	private TableColumn<Node, String> nodeColumn;
	@FXML
	private MenuItem saveMenuItem;
	@FXML
	private ComboBox<String> startNodeComboBox, endNodeComboBox, algorithmComboBox;
	@FXML
	private Button simulationButton;
	
	private final ObservableList<Node> data = FXCollections.observableArrayList();
	private final ObservableList<String> nodeOptions = FXCollections.observableArrayList();
	
	private final GraphFileHandler fileHandler = new GraphFileHandler(this);
	private final EdgeColumnFactory edgeColumnFactory = new EdgeColumnFactory(this);
	
	public GraphRepresentationController(GraphRepresentationWindow window, GraphModel graphModel, SimulationConfigModel simulationConfigModel, SimulationModel simulationModel) {
		Validator.requireNonNull(window, graphModel, simulationConfigModel);
		super(window, List.of(graphModel, simulationConfigModel, simulationModel));
		setEventHandler(new GraphRepresentationEventHandler(this));
	}
	
	public ObservableList<Node> getData() {
		return data;
	}
	
	public ObservableList<String> getNodeOptions() {
		return nodeOptions;
	}
	
	public GraphFileHandler getFileHandler() {
		return fileHandler;
	}
	
	public ComboBox<String> getStartNodeComboBox() {
		return startNodeComboBox;
	}
	
	public ComboBox<String> getEndNodeComboBox() {
		return endNodeComboBox;
	}
	
	public ComboBox<String> getAlgorithmComboBox() {
		return algorithmComboBox;
	}
	
	@FXML
	private void initialize() {
		tableView.getSelectionModel().setCellSelectionEnabled(true);
		nodeColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
		nodeColumn.setCellFactory(TextFieldTableCell.forTableColumn());
		
		tableView.setItems(data);
		tableView.getItems().add(new Node(""));
		
		startNodeComboBox.setItems(nodeOptions);
		endNodeComboBox.setItems(nodeOptions);
		algorithmComboBox.setItems(Algorithm.ALGORITHMS);
		
		refreshTableView();
	}
	
	protected void refreshTableView() {
		int maxNumOfEdges = data.stream().mapToInt(node -> node.getEdges().size()).max().orElse(0);
		tableView.getColumns().removeIf(column -> column != nodeColumn);
		
		for (int i = 0; i <= maxNumOfEdges; i++) {
			TableColumn<Node, String> edgeColumn = edgeColumnFactory.create(i);
			tableView.getColumns().add(edgeColumn);
		}
		
	}

	public StringProperty neighborCellValue(int index, Node node) {
		List<Edge> edges = node.getEdges();
		if (index < edges.size()) {
			return edges.get(index).destinationProperty();
		}
		return null;
	}

	public IntegerProperty weightCellValue(int index, Node node) {
		ObservableList<Edge> edges = node.getEdges();
		if (index < edges.size()) {
			return edges.get(index).weightProperty();
		}
		return null;
	}

	public void onNeighborEditCommit(CellEditEvent<Node, String> event, int index) {
		Node node = event.getRowValue();
		ActionHandler.execute(() -> {
			if(index >= node.getEdges().size()) {
				((GraphModel) getModel(ModelType.GRAPH)).addEdge(node.getName(), event.getNewValue(), 1);
			} else {
				Edge edge = node.getEdges().get(index);
				((GraphModel) getModel(ModelType.GRAPH)).updateNeighborName(node.getName(), edge.getDestination(), event.getNewValue());
			}
		});
	}

	public void onWeightEditCommit(CellEditEvent<Node, Integer> event, int index) {
		Node node = event.getRowValue();

		Integer newValue = event.getNewValue();
		if(newValue == null) return;

		ActionHandler.execute(() -> {
			if(index < node.getEdges().size()) {
				Edge edge = node.getEdges().get(index);
				((GraphModel) getModel(ModelType.GRAPH)).updateEdgeWeight(node.getName(), edge.getDestination(), event.getNewValue());
			}
		});
	}

	@FXML
	public void onNodeEditCommit(CellEditEvent<Node, String> event) {
		Node node = event.getRowValue();
	    String newName = event.getNewValue();

	    ActionHandler.execute(() -> {
	    	Validator.requireNonBlank(newName);
		    if (node.getName().isEmpty()) {
		    	((GraphModel) getModel(ModelType.GRAPH)).addNode(newName);
		    } else {
		    	((GraphModel) getModel(ModelType.GRAPH)).updateNodeName(node.getName(), newName);
		    }
	    });
	}
	
	@FXML
	public void onTableKeyPressed(KeyEvent event) {
		if(event.getCode() == KeyCode.DELETE && tableView.getEditingCell() == null) {
			var cells = tableView.getSelectionModel().getSelectedCells();
			if(cells.isEmpty()) return;
			
			var pos = cells.get(0);
			Node node = tableView.getItems().get(pos.getRow());
			
			if(node.getName().isBlank()) return;
			
			var column = pos.getTableColumn();
			
			ActionHandler.execute(() -> {
				if (column == nodeColumn) {
					((GraphModel) getModel(ModelType.GRAPH)).removeNode(node.getName());
				} else {
					int edgeIndex = getEdgeIndex(column);
					if(edgeIndex >= 0 && edgeIndex < node.getEdges().size()) {
						Edge edge = node.getEdges().get(edgeIndex);
						((GraphModel) getModel(ModelType.GRAPH)).removeEdge(node.getName(), edge.getDestination());
					}
				}
			});
		}
	}
	
	@FXML
	public void onUpdateSimulationConfig(ActionEvent event) {
		String startNode = startNodeComboBox.getValue();
		String endNode = endNodeComboBox.getValue();
		String algorithm = algorithmComboBox.getValue();
		
		ActionHandler.execute(() -> {
			((SimulationConfigModel) getModel(ModelType.SIMULATION_CONFIG)).set(startNode, endNode, algorithm);
		});
	}
	
	@FXML
	public void startSimulation(ActionEvent event) {
		ActionHandler.execute(() -> {
			String startNode = startNodeComboBox.getValue();
			String endNode = endNodeComboBox.getValue();
			String algorithmName = algorithmComboBox.getValue();
			Validator.requireNonBlank(startNode, endNode, algorithmName);
			
			Algorithm algorithm = Algorithm.getAlgorithm(algorithmName);
			Graph graph = ((GraphModel) getModel(ModelType.GRAPH)).getGraph();
			ExecutionTrace executionTrace = algorithm.execute(graph, startNode, endNode);
			
			((SimulationModel) getModel(ModelType.SIMULATION)).setExecutionTrace(executionTrace);
			
			SceneNavigator.getInstance().showWindow(WindowName.SIMULATION);
			System.out.println(((SimulationModel) getModel(ModelType.SIMULATION)).getExecutionTrace());
		});
	}
	
	protected int getEdgeIndex(TableColumnBase<?, ?> column) {
		var parent = column.getParentColumn();
		if(parent == null) return -1;
		return tableView.getColumns().indexOf(parent) - 1;
	}
	
	@Override
	protected void onEventHandled(Event event) {
		if(!event.getType().equals("SIMULATION_CONFIG_CHANGED")) {
			refreshTableView();
			fileHandler.markUnsavedChanges();
		}
	}
	
	@FXML
	public void onMenuValidation() {
		saveMenuItem.setDisable(!fileHandler.hasUnsavedChanges());
	}
	
	@FXML
	public void createNew(ActionEvent event) {
		fileHandler.createNewFile();
	}
	
	@FXML
	public void open(ActionEvent event) {
		fileHandler.openFile();
	}
	
	@FXML
	public void save(ActionEvent event) {
		fileHandler.saveFile();
	}
	
	@FXML
	public void saveAs(ActionEvent event) {
		fileHandler.saveFileAs();
	}
	
}
