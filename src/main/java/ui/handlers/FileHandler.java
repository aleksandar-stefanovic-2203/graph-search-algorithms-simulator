package ui.handlers;

import java.io.File;
import java.io.IOException;
import java.util.List;

import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;
import model.*;
import ui.alert.Alert;
import ui.stages.Window;

public abstract class FileHandler<C extends Controller<? extends Window>> { // TODO: fix a bug where the file chooser asks for a file name even when saving an existing file
	
	public final void createNewFile() {
		if(saveFileIfNeeded()) {
			clear();
			file = null;
			hasUnsavedChanges = false;
		}
	}

	public final void openFile() {
		if(saveFileIfNeeded()) {
			FileChooser chooser = new FileChooser();
			chooser.setTitle("Open");
			chooser.getExtensionFilters().addAll(
				getFileChooserExtensionFilters()
			);
			Stage stage = controller.getWindow().getStage();
			file = chooser.showOpenDialog(stage);
			if(file == null) return;
			
			try {
				load();
				Alert.info("File loaded successfully");
				hasUnsavedChanges = false;
			} catch(IOException e) {
				Alert.error("Error loading file: " + e.getMessage());
			}
		}
	}

	public final void saveFile() {
		if(file == null) saveFileAs();
		else handleSave();
	}
	
	public final void saveFileAs() {
		FileChooser chooser = new FileChooser();
		chooser.setTitle("Save As");
		chooser.getExtensionFilters().addAll(
			getFileChooserExtensionFilters()
		);
		Stage stage = controller.getWindow().getStage();
		chooser.setInitialFileName(getInitialFileName());
		
		file = chooser.showSaveDialog(stage);
		if(file == null) return;
		
		handleSave();
	}
	
	public boolean hasUnsavedChanges() {
		return hasUnsavedChanges;
	}
	
	public void markUnsavedChanges() {
		hasUnsavedChanges = true;
	}
	
	public final boolean saveFileIfNeeded() {
		if(!hasUnsavedChanges) return true;
		
		ButtonType choice = Alert.confirm("There are unsaved changes. Do you want to save?");
		
		if(choice == ButtonType.YES) {
			saveFile();
			return !hasUnsavedChanges;
		}
		
		return choice == ButtonType.NO;
	}
	
	private final void handleSave() {
		try {
			save();
			Alert.info("File saved successfully");
			hasUnsavedChanges = false;
		} catch(IOException e) {
			Alert.error("Error saving file: " + e.getMessage());
		}
	}
	
	protected abstract void clear();
	protected abstract void load() throws IOException;
	protected abstract void save() throws IOException;
	
	protected abstract List<ExtensionFilter> getFileChooserExtensionFilters();
	protected abstract String getInitialFileName();
	
	protected FileHandler(C controller) {
		this.controller = controller;
	}
	
	protected File getFile() {
		return file;
	}
	
	protected C controller;
	private boolean hasUnsavedChanges = false;
	private File file = null;
}
