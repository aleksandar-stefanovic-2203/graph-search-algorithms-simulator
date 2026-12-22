package ui.stages.simulation.tree;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import core.simulation.Node;
import core.simulation.Step;

// TODO: Refactor this class to use a more efficient layout algorithm, such as Reingold-Tilford or Buchheim's algorithm, for better tree visualization and performance.
public class TreeSnapshotFactory {

	private static final double TOP_PADDING = 36.0;
	private static final double BOTTOM_PADDING = 56.0;
	private static final double HORIZONTAL_GAP = 90.0;
	private static final double VERTICAL_GAP = 96.0;
	private static final String ROOT_ID = "0";

	public TreeSnapshot create(Step currentStep, Step layoutStep, double minWidth, double minHeight) {
		Node currentRoot = currentStep != null ? currentStep.getTreeRoot() : null;
		if (currentRoot == null) {
			return new TreeSnapshot(List.of(), List.of(), Math.max(0.0, minWidth), Math.max(0.0, minHeight));
		}

		Node layoutRoot = layoutStep != null && layoutStep.getTreeRoot() != null ? layoutStep.getTreeRoot() : currentRoot;

		LayoutTree layoutTree = buildLayoutTree(layoutRoot, ROOT_ID, 0);
		IndexCounter leafCounter = new IndexCounter();
		computeRawX(layoutTree, leafCounter);

		Extents extents = new Extents();
		Map<String, LayoutPoint> layoutPoints = new HashMap<>();
		collectLayoutPoints(layoutTree, layoutPoints, extents);

		double leftSpan = layoutTree.rawX - extents.minX;
		double rightSpan = extents.maxX - layoutTree.rawX;
		double halfSpan = Math.max(leftSpan, rightSpan);
		double paneWidth = Math.max(Math.max(0.0, minWidth), halfSpan * 2.0 + HORIZONTAL_GAP);
		double paneHeight = Math.max(Math.max(0.0, minHeight), extents.maxDepth * VERTICAL_GAP + TOP_PADDING + BOTTOM_PADDING);

		double centerX = paneWidth / 2.0;
		List<TreeSnapshotNode> nodes = new ArrayList<>();
		List<TreeSnapshotEdge> edges = new ArrayList<>();
		collectCurrentSnapshot(currentRoot, ROOT_ID, null, layoutPoints, layoutTree.rawX, centerX, nodes, edges);

		return new TreeSnapshot(nodes, edges, paneWidth, paneHeight);
	}

	private LayoutTree buildLayoutTree(Node node, String id, int depth) {
		List<LayoutTree> children = new ArrayList<>();
		List<Node> childNodes = node.getChildren();
		for (int i = 0; i < childNodes.size(); i++) {
			children.add(buildLayoutTree(childNodes.get(i), id + "." + i, depth + 1));
		}
		return new LayoutTree(id, depth, children);
	}

	private double computeRawX(LayoutTree tree, IndexCounter counter) {
		if (tree.children.isEmpty()) {
			tree.rawX = counter.next() * HORIZONTAL_GAP;
			return tree.rawX;
		}

		double sum = 0.0;
		for (LayoutTree child : tree.children) {
			sum += computeRawX(child, counter);
		}
		tree.rawX = sum / tree.children.size();
		return tree.rawX;
	}

	private void collectLayoutPoints(LayoutTree tree, Map<String, LayoutPoint> points, Extents extents) {
		points.put(tree.id, new LayoutPoint(tree.rawX, tree.depth));
		extents.include(tree.rawX, tree.depth);
		for (LayoutTree child : tree.children) {
			collectLayoutPoints(child, points, extents);
		}
	}

	private void collectCurrentSnapshot(Node node, String id, String parentId, Map<String, LayoutPoint> layoutPoints,
			double rawRootX, double centerX, List<TreeSnapshotNode> nodes, List<TreeSnapshotEdge> edges) {
		LayoutPoint point = layoutPoints.get(id);
		double x;
		double y;
		if (point != null) {
			x = centerX + (point.rawX - rawRootX);
			y = TOP_PADDING + point.depth * VERTICAL_GAP;
		} else {
			x = centerX;
			y = TOP_PADDING;
		}

		nodes.add(new TreeSnapshotNode(id, node.getName(), node.getSeqNum(), node.getValue(), x, y));
		if (parentId != null) {
			edges.add(new TreeSnapshotEdge(parentId, id));
		}

		List<Node> children = node.getChildren();
		for (int i = 0; i < children.size(); i++) {
			collectCurrentSnapshot(children.get(i), id + "." + i, id, layoutPoints, rawRootX, centerX, nodes, edges);
		}
	}

	private static class LayoutTree {
		private LayoutTree(String id, int depth, List<LayoutTree> children) {
			this.id = id;
			this.depth = depth;
			this.children = children;
		}

		private final String id;
		private final int depth;
		private final List<LayoutTree> children;
		private double rawX;
	}

	private static class LayoutPoint {
		private LayoutPoint(double rawX, int depth) {
			this.rawX = rawX;
			this.depth = depth;
		}

		private final double rawX;
		private final int depth;
	}

	private static class Extents {
		private double minX = Double.POSITIVE_INFINITY;
		private double maxX = Double.NEGATIVE_INFINITY;
		private int maxDepth = 0;

		private void include(double x, int depth) {
			minX = Math.min(minX, x);
			maxX = Math.max(maxX, x);
			maxDepth = Math.max(maxDepth, depth);
		}
	}

	private static class IndexCounter {
		private int value = 0;

		private int next() {
			int current = value;
			value++;
			return current;
		}
	}
}
