package com.cognizant.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class TestDataReader {
	private Properties properties = new Properties();

	public TestDataReader(String filePath) {
		try (FileInputStream input = new FileInputStream(filePath)) {
			properties.load(input);
		} catch (IOException e) {
			throw new RuntimeException("Unable to read test data file: " + filePath, e);
		}
	}

	public String getValue(String key) {
		String value = properties.getProperty(key);
		if (value == null) {
			throw new RuntimeException("Test data key not found: " + key);
		}
		return value;
	}
}
