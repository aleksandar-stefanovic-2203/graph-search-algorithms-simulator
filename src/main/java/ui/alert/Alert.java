package ui.alert;

public class Alert {
	
	public static void error(String message) {
		javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
    	alert.setTitle("Error");
    	alert.setHeaderText(null);
    	alert.setContentText(message);
    	alert.showAndWait();
	}
	
	public static void info(String message) {
		javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
    	alert.setTitle("Info");
    	alert.setHeaderText(null);
    	alert.setContentText(message);
    	alert.showAndWait();
	}
	
}
