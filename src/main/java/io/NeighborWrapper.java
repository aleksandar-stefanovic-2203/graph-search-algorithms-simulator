package io;

public class NeighborWrapper {

	public NeighborWrapper() {}

	public NeighborWrapper(String destination, int weight) {
		this.destination = destination;
		this.weight = weight;
	}

	public String getDestination() {
		return destination;
	}

	public void setDestination(String destination) {
		this.destination = destination;
	}

	public int getWeight() {
		return weight;
	}

	public void setWeight(int weight) {
		this.weight = weight;
	}

	private String destination;
	private int weight;
}
