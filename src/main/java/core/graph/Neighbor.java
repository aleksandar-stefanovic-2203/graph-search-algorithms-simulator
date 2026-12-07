package core.graph;

import utilities.Validator;

public class Neighbor {
	
	public String getDestination() {
		return destination;
	}
	
	public int getWeight() {
		return weight;
	}
	
	void setDestination(String destination) {
		this.destination = destination;
	}

	void setWeight(int weight) {		
		this.weight = weight;
	}
	
	@Override
	public String toString() {
		return String.format("(%s, %d)", destination, weight);
	}
	
	public Neighbor() {}
	
	public Neighbor(String destination, int weight) {
		Validator.requireNonBlank(destination);
		this.destination = destination;
		this.weight = weight;
	}
	
	private String destination;
	private int weight;
}
