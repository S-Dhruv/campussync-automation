package com.cognizant.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class PropertyFileReader {
	private static Properties properties;

	private static void loadProperties() {
		properties = new Properties();
		try {
			FileInputStream input = new FileInputStream(FrameworkConstants.CONFIG_FILE_PATH);
			properties.load(input);
			input.close();
		} catch (IOException e) {
			throw new RuntimeException("Unable to read config file: " + FrameworkConstants.CONFIG_FILE_PATH, e);
		}
	}

	public static String getProperty(String key) {
		if (properties == null) {
			loadProperties();
		}
		return properties.getProperty(key);
	}
}
