package ui.stages.graphview;

import java.io.File;
import java.io.IOException;
import java.util.List;

import core.graph.exception.InvalidWeightException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import model.Event;
import model.Observant;
import model.graph.GraphModel;
import ui.alert.Alert;
import ui.stages.graphview.models.*;
import utilities.Validator;
import utilities.exception.BlankArgumentException;
import io.JSONGraphIO;

public class GraphRepresentationController implements Observant {
	@FXML
	private TableView<Node> tableView;
	
	@FXML
	private TableColumn<Node, String> nodeColumn;
	
	private ObservableList<Node> data = FXCollections.observableArrayList();
	
	public GraphRepresentationController(GraphModel graphModel) {
		this.graphModel = graphModel;
		graphModel.subscribe(this);
	}
	
	@FXML
	private void initialize() {
		tableView.getSelectionModel().setCellSelectionEnabled(true);
		nodeColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
		nodeColumn.setCellFactory(TextFieldTableCell.forTableColumn());
		nodeColumn.setOnEditCommit(event -> { // TODO: extract to method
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
		});
		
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
			weightColumn.setCellFactory(TextFieldTableCell.forTableColumn(new StringConverter<Integer>() {

				@Override
				public String toString(Integer value) {
					return value == null ? "" : value.toString();
				}

				@Override
				public Integer fromString(String string) {
					try {
						return Integer.parseInt(string.trim());
					} catch (NumberFormatException e) {
						Alert.error(InvalidWeightException.MESSAGE);
						return null;
					}
				}
			}));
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
		String eventType = event.getType();
		List<Object> eventArgs = event.getArgs();
		switch (eventType) {
			case "NODE_ADDED" -> {
				String nodeName = (String) eventArgs.get(0);
				data.add(data.size() - 1, new Node(nodeName));
			}
			
			case "NODE_REMOVED" -> {
				String nodeName = (String) eventArgs.get(0);
				data.removeIf(node -> node.getName().equals(nodeName));
				data.forEach(node -> {
					node.getEdges().removeIf(edge -> edge.getDestination().equals(nodeName));
				});
			}
			
			case "EDGE_ADDED" -> {
				String sourceNodeName = (String) eventArgs.get(0);
				String targetNodeName = (String) eventArgs.get(1);
				Integer edgeWeight = (Integer) eventArgs.get(2);
				Node source = findNode(sourceNodeName);
				if (source != null)
					source.getEdges().add(new Edge(targetNodeName, edgeWeight));
			}
			
			case "EDGE_REMOVED" -> {
				String sourceNodeName = (String) eventArgs.get(0);
				String targetNodeName = (String) eventArgs.get(1);
				Node source = findNode(sourceNodeName);
				if (source != null)
					source.getEdges().removeIf(edge -> edge.getDestination().equals(targetNodeName));
			}
			
			case "UPDATE_NODE_NAME" -> {
				String oldNodeName = (String) eventArgs.get(0);
				String newNodeName = (String) eventArgs.get(1);
				
				Node source = findNode(oldNodeName);
				if (source == null || oldNodeName.equals(newNodeName))
					break;
				
				source.setName(newNodeName);
				data.forEach(node -> {
					node.getEdges().forEach(edge -> {
						if(edge.getDestination().equals(oldNodeName))
							edge.setDestination(newNodeName);
					});
				});
			}
			
			case "UPDATE_NEIGHBOR_NAME" -> {
				String nodeName = (String) eventArgs.get(0);
				String oldNeighborName = (String) eventArgs.get(1);
				String newNeighborName = (String) eventArgs.get(2);
				Node source = findNode(nodeName);
				if (source != null) source.getEdges().stream()
					.filter(edge -> edge.getDestination().equals(oldNeighborName)).findFirst()
					.ifPresent(edge -> edge.setDestination(newNeighborName));
			}
			
			case "UPDATE_EDGE_WEIGHT" -> {
				String sourceNodeName = (String) eventArgs.get(0);
				String targetNodeName = (String) eventArgs.get(1);
				Integer newEdgeWeight = (Integer) eventArgs.get(2);
				Node source = findNode(sourceNodeName);
				if (source != null) source.getEdges().stream()
					.filter(edge -> edge.getDestination().equals(targetNodeName)).findFirst()
					.ifPresent(edge -> edge.setWeight(newEdgeWeight));
			}
		}
		
		refreshTableView();
	}
	
	protected Node findNode(String name) {
		return data.stream().filter(node -> node.getName().equals(name)).findFirst().orElse(null);
	}
	
	@FXML
	public void createNew(ActionEvent event) {
		System.out.println("New");
	}
	
	@FXML
	public void open(ActionEvent event) {
		System.out.println("Open");
	}
	
	@FXML
	public void save(ActionEvent event) {
		System.out.println("Save");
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
		File file = chooser.showSaveDialog(stage);
		
		if(file == null) return;
		
		try {
			JSONGraphIO.getInstance().save(file.getPath(), graphModel.getGraph(), true);
			Alert.info("Graph saved successfully.");
		} catch (IOException e) {
			Alert.error("Graph could not be saved.");
		}
	}
	
	private final GraphModel graphModel;
}
