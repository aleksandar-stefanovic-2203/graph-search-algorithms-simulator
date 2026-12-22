package ui.stages.simulation.tree;

import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

public class TreePaneRenderer {

	private static final double NODE_RADIUS = 21.0;

	public void render(Pane treePane, TreeSnapshot snapshot) {
		treePane.getChildren().clear();
		treePane.setMinSize(snapshot.getPaneWidth(), snapshot.getPaneHeight());
		treePane.setPrefSize(snapshot.getPaneWidth(), snapshot.getPaneHeight());

		Map<String, TreeSnapshotNode> nodesById = new HashMap<>();
		for (TreeSnapshotNode node : snapshot.getNodes()) {
			nodesById.put(node.getId(), node);
		}

		for (TreeSnapshotEdge edge : snapshot.getEdges()) {
			TreeSnapshotNode from = nodesById.get(edge.getFromId());
			TreeSnapshotNode to = nodesById.get(edge.getToId());
			if (from == null || to == null) {
				continue;
			}

			Line line = new Line(from.getX(), from.getY(), to.getX(), to.getY());
			line.getStyleClass().add("tree-edge");
			treePane.getChildren().add(line);
		}

		for (TreeSnapshotNode node : snapshot.getNodes()) {
			Circle circle = new Circle(node.getX(), node.getY(), NODE_RADIUS);
			circle.getStyleClass().add("tree-node-circle");
			boolean isVisited = node.getSeqNum() > 0;
			if (isVisited) {
				circle.getStyleClass().add("tree-node-circle-visited");
			}

			Label nameLabel = new Label(node.getLabel());
			nameLabel.setAlignment(Pos.CENTER);
			nameLabel.setPrefWidth(NODE_RADIUS * 2.0);
			nameLabel.setLayoutX(node.getX() - NODE_RADIUS);
			nameLabel.setLayoutY(node.getY() - 10.0);
			nameLabel.getStyleClass().add("tree-node-name");
			if (isVisited) {
				nameLabel.getStyleClass().add("tree-node-name-visited");
			}

			treePane.getChildren().addAll(circle, nameLabel);

			if (isVisited) {
				Label seqLabel = new Label(Integer.toString(node.getSeqNum()));
				seqLabel.setLayoutX(node.getX() + NODE_RADIUS - 1.0);
				seqLabel.setLayoutY(node.getY() - NODE_RADIUS - 10.0);
				seqLabel.getStyleClass().add("tree-node-seq");
				treePane.getChildren().add(seqLabel);
			}

			if (node.getCost() >= 0) {
				Label costLabel = new Label("c=" + node.getCost());
				costLabel.setAlignment(Pos.CENTER);
				costLabel.setPrefWidth(66.0);
				costLabel.setLayoutX(node.getX() - 33.0);
				costLabel.setLayoutY(node.getY() + NODE_RADIUS + 4.0);
				costLabel.getStyleClass().add("tree-node-cost");
				treePane.getChildren().add(costLabel);
			}
		}
	}
}
