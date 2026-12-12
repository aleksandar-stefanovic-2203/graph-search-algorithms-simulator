package ui.stages.graphview.models;

import javafx.beans.property.*;

public class Edge {
	
	private final StringProperty destination = new SimpleStringProperty();
	private final IntegerProperty weight = new SimpleIntegerProperty();
	
	public Edge(String destination, int weight) {
		this.destination.set(destination);
		this.weight.set(weight);
	}
	
	public String getDestination() {
		return destination.get();
	}
	
	public void setDestination(String destination) {
		this.destination.set(destination);
	}
	
	public int getWeight() {
		return weight.get();
	}
	
	public void setWeight(int weight) {
		this.weight.set(weight);
	}
	
	public StringProperty destinationProperty() {
		return destination;
	}
	
	public IntegerProperty weightProperty() {
		return weight;
	}
	
}
