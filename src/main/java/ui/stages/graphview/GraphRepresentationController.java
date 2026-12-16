package ui.stages.graphview;

import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.*;
import model.Event;
import model.Observant;
import model.graph.GraphModel;
import ui.alert.Alert;
import ui.stages.graphview.handlers.GraphFileHandler;
import ui.stages.graphview.handlers.GraphTableSynchronizer;
import ui.stages.graphview.models.*;
import utilities.Validator;
import utilities.WeightStringConverter;
import utilities.exception.BlankArgumentException;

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
	private final GraphFileHandler fileHandler = new GraphFileHandler(this);
	
	public GraphRepresentationController(GraphModel graphModel) {
		this.graphModel = graphModel;
		graphModel.subscribe(this);
	}
	
	public ObservableList<Node> getData() {
		return data;
	}
	
	public GraphModel getGraphModel() {
		return graphModel;
	}
	
	public TableView<Node> getTableView() {
		return tableView;
	}
	
	public GraphFileHandler getFileHandler() {
		return fileHandler;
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
		fileHandler.markUnsavedChanges();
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
	
	private final GraphModel graphModel;
	
}
