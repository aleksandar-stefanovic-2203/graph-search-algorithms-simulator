package ui.stages.graphview.handlers;

import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.TextFieldTableCell;
import ui.stages.graphview.GraphRepresentationController;
import ui.stages.graphview.models.Node;
import utilities.WeightStringConverter;

public class EdgeColumnFactory {

	private final GraphRepresentationController controller;

	public EdgeColumnFactory(GraphRepresentationController controller) {
		this.controller = controller;
	}

	public TableColumn<Node, String> create(int index) {
		TableColumn<Node, String> neighborColumn = new TableColumn<>("Neighbor");
		neighborColumn.setCellValueFactory(cellData -> controller.neighborCellValue(index, cellData.getValue()));
		neighborColumn.setCellFactory(TextFieldTableCell.forTableColumn());
		neighborColumn.setOnEditCommit(event -> controller.onNeighborEditCommit(event, index));
		neighborColumn.setSortable(false);
		neighborColumn.setReorderable(false);

		TableColumn<Node, Integer> weightColumn = new TableColumn<>("Weight");
		weightColumn.setCellValueFactory(cellData -> {
			var weightProperty = controller.weightCellValue(index, cellData.getValue());
			return weightProperty == null ? null : weightProperty.asObject();
		});
		weightColumn.setCellFactory(TextFieldTableCell.forTableColumn(new WeightStringConverter()));
		weightColumn.setOnEditCommit(event -> controller.onWeightEditCommit(event, index));
		weightColumn.setSortable(false);
		weightColumn.setReorderable(false);

		TableColumn<Node, String> edgeColumn = new TableColumn<>("Edge " + (index + 1));
		edgeColumn.getColumns().add(neighborColumn);
		edgeColumn.getColumns().add(weightColumn);
		edgeColumn.setSortable(false);
		edgeColumn.setReorderable(false);

		return edgeColumn;
	}
	
}
