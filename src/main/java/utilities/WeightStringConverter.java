package utilities;

import core.graph.exception.InvalidWeightException;
import javafx.util.StringConverter;
import ui.alert.Alert;

public class WeightStringConverter extends StringConverter<Integer> {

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

}
