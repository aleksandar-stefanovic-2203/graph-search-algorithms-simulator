package ui.stages.graphview;

import java.io.File;
import java.io.IOException;
import java.util.List;

import core.graph.Graph;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Event;
import model.Observant;
import model.graph.GraphModel;
import ui.alert.Alert;
import ui.stages.graphview.models.*;
import utilities.Validator;
import utilities.WeightStringConverter;
import utilities.exception.BlankArgumentException;
import io.JSONGraphIO;

// TODO: fix bug: application continues after closing window when using arrow keys to navigate table
public class GraphRepresentationController implements Observant {
	@FXML
	private TableView<Node> tableView;
	
	@FXML
	private TableColumn<Node, String> nodeColumn;
	
	@FXML
	private MenuItem saveMenuItem;
	
	private final ObservableList<Node> data = FXCollections.observableArrayList();
	private final GraphTableSynchronizer synchronizer = new GraphTableSynchronizer(this);
	
	private boolean canSave = false;
	private File file = null;
	
	public GraphRepresentationController(GraphModel graphModel) {
		this.graphModel = graphModel;
		graphModel.subscribe(this);
	}
	
	ObservableList<Node> getData() {
		return data;
	}
	
	GraphModel getGraphModel() {
		return graphModel;
	}
	
	@FXML
	private void initialize() {
		tableView.getSelectionModel().setCellSelectionEnabled(true);
		nodeColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
		nodeColumn.setCellFactory(TextFieldTableCell.forTableColumn());
		
		tableView.setItems(data);
		tableView.getItems().add(new Node(""));
		refreshTableView();
	}
	
	protected void refreshTableView() {
		int maxNumOfEdges = data.stream().mapToInt(node -> node.getEdges().size()).max().orElse(0);
		tableView.getColumns().removeIf(column -> column != nodeColumn);
		
		for (int i = 0; i <= maxNumOfEdges; i++) {
			final int index = i;
			
			TableColumn<Node, String> neighborColumn = new TableColumn<>("Neighbor");
			neighborColumn.setCellValueFactory(cellData -> {
				List<Edge> edges = cellData.getValue().getEdges();
				if (index < edges.size()) {
					return edges.get(index).destinationProperty();
				} else {
					return null;
				}
			});
			neighborColumn.setCellFactory(TextFieldTableCell.forTableColumn());
			neighborColumn.setOnEditCommit(event -> {
				Node node = event.getRowValue();
				
				try {
					if(index >= node.getEdges().size()) {
						graphModel.addEdge(node.getName(), event.getNewValue(), 1);
					} else {
						Edge edge = node.getEdges().get(index);
						graphModel.updateNeighborName(node.getName(), edge.getDestination(), event.getNewValue());
					}
				} catch (BlankArgumentException e) {
					Alert.error("Field cannot be blank.");
				} catch (Exception e) {
					Alert.error(e.getMessage());
				}
			});
			neighborColumn.setSortable(false);
			neighborColumn.setReorderable(false);
			
			TableColumn<Node, Integer> weightColumn = new TableColumn<>("Weight");
			weightColumn.setCellValueFactory(cellData -> {
				ObservableList<Edge> edges = cellData.getValue().getEdges();
				if (index < edges.size()) {
					return edges.get(index).weightProperty().asObject();
				} else {
					return null;
				}
			});
			weightColumn.setCellFactory(TextFieldTableCell.forTableColumn(new WeightStringConverter()));
			weightColumn.setOnEditCommit(event -> {
				Node node = event.getRowValue();
				
				Integer newValue = event.getNewValue();
				if(newValue == null) return;
				
				try {
					if(index < node.getEdges().size()) {
						Edge edge = node.getEdges().get(index);
						graphModel.updateEdgeWeight(node.getName(), edge.getDestination(), event.getNewValue());
					}
				} catch (BlankArgumentException e) {
					Alert.error("Field cannot be blank");
				} catch (Exception e) {
					Alert.error(e.getMessage());
				}
			});
			weightColumn.setSortable(false);
			weightColumn.setReorderable(false);
			
			TableColumn<Node, String> edgeColumn = new TableColumn<>("Edge " + (i + 1));
			edgeColumn.getColumns().add(neighborColumn);
			edgeColumn.getColumns().add(weightColumn);
			edgeColumn.setSortable(false);
			edgeColumn.setReorderable(false);
			tableView.getColumns().add(edgeColumn);
		}
		
	}

	@FXML
	public void onNodeEditCommit(CellEditEvent<Node, String> event) {
		Node node = event.getRowValue();
	    String newName = event.getNewValue();

	    try {
	    	Validator.requireNonBlank(newName);
		    if (node.getName().isEmpty()) {
		        graphModel.addNode(newName);
		    } else {
		        graphModel.updateNodeName(node.getName(), newName);
		    }
	    } catch (BlankArgumentException e) { // TODO: refactor error handling
	    	Alert.error("Field cannot be blank.");
	    } catch (Exception e) {
	    	Alert.error(e.getMessage());
	    }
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
			
			try {
				if (column == nodeColumn) {
					graphModel.removeNode(node.getName());
				} else {
					int edgeIndex = getEdgeIndex(column);
					if(edgeIndex >= 0 && edgeIndex < node.getEdges().size()) {
						Edge edge = node.getEdges().get(edgeIndex);
						graphModel.removeEdge(node.getName(), edge.getDestination());
					}
				}
			} catch (Exception e) {
				Alert.error(e.getMessage());
			}
		}
	}
	
	protected int getEdgeIndex(TableColumnBase<?, ?> column) {
		var parent = column.getParentColumn();
		if(parent == null) return -1;
		return tableView.getColumns().indexOf(parent) - 1;
	}
	
	@Override
	public void update(Event event) {
		synchronizer.apply(event);
		refreshTableView();
		canSave = true;
	}
	
	@FXML
	public void onMenuValidation() {
		saveMenuItem.setDisable(!canSave);
	}
	
	@FXML
	public void createNew(ActionEvent event) { // TODO: extract file handling to separate class
		if(saveIfNeeded(event)) {
			graphModel.clear();
			file = null;
			canSave = false;
		}
	}
	
	@FXML
	public void open(ActionEvent event) {
		if(saveIfNeeded(event)) {
			FileChooser chooser = new FileChooser();
			chooser.setTitle("Open graph");
			chooser.getExtensionFilters().add(
				new FileChooser.ExtensionFilter("Graph files (*.json)", "*.json")
			);
			Stage stage = (Stage) tableView.getScene().getWindow();
			file = chooser.showOpenDialog(stage);
			if(file == null) return;
			
			loadGraph();
		}
	}

	private boolean saveIfNeeded(ActionEvent event) {
		if(!canSave) return true;
		
		ButtonType choice = Alert.confirm("There are unsaved changes. Do you want to save?");
		
		if(choice == ButtonType.YES) {
			save(event);
			return !canSave;
		}
		
		return choice == ButtonType.NO;
	}
	
	@FXML
	public void save(ActionEvent event) {
		if(file == null) saveAs(event);
		else saveGraph(true);
	}
	
	@FXML
	public void saveAs(ActionEvent event) {
		FileChooser chooser = new FileChooser();
		chooser.setTitle("Save graph as");
		chooser.getExtensionFilters().add(
			new FileChooser.ExtensionFilter("Graph files (*.json)", "*.json")
		);
		chooser.setInitialFileName("graph.json");
		
		Stage stage = (Stage) tableView.getScene().getWindow();
		
		file = chooser.showSaveDialog(stage);
		if(file == null) return;
		
		saveGraph(true);
	}
	
	private void saveGraph(boolean force) {
		try {
			JSONGraphIO.getInstance().save(file.getPath(), graphModel.getGraph(), force);
			Alert.info("Graph saved successfully.");
			canSave = false;
		} catch (IOException e) {
			Alert.error("Graph could not be saved.");
		}
	}
	
	private void loadGraph() {
		try {
			Graph graph = JSONGraphIO.getInstance().load(file.getPath());
			graphModel.load(graph);
			Alert.info("Graph loaded successfully.");
			canSave = false;
		} catch (IOException e) {
			Alert.error("Graph could not be loaded.");
		}
	}
	
	private final GraphModel graphModel;
	
}
