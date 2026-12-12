package ui.stages.graphview.models;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Node {
	
	private final StringProperty name = new SimpleStringProperty();
	private final ObservableList<Edge> edges = FXCollections.observableArrayList();
	
	public Node(String name) {
		this.name.set(name);
	}
	
	public String getName() {
		return name.get();
	}
	
	public void setName(String name) {
		this.name.set(name);
	}
	
	public StringProperty nameProperty() {
		return name;
	}
	
	public ObservableList<Edge> getEdges() {
		return edges;
	}
}
