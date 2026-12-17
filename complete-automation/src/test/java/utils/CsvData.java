package utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import config.ConfigReader;

/**
 * Reads a CSV file from src/test/resources for a data-driven test. The first line names the columns; each later line
 * is one row, read as column name to value. A value may be "quoted" to hold commas, and may contain ${config.key},
 * which is replaced by that config setting (e.g. ${admin.username}). Empty cells are empty strings.
 */
public final class CsvData {

	private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)}");

	private CsvData() {
	}

	/** The rows of the file, e.g. CsvData.rows("testdata/invalid-logins.csv"). */
	public static List<Map<String, String>> rows(String resource) {
		List<String> lines = lines(resource);
		if (lines.isEmpty()) {
			throw new IllegalStateException(resource + " is empty: its first line must name the columns");
		}
		List<String> header = split(lines.get(0));
		List<Map<String, String>> rows = new ArrayList<>();
		for (int i = 1; i < lines.size(); i++) {
			List<String> cells = split(lines.get(i));
			if (cells.size() > header.size()) {
				throw new IllegalStateException(resource + " line " + (i + 1) + " has more cells than columns");
			}
			Map<String, String> row = new LinkedHashMap<>();
			for (int c = 0; c < header.size(); c++) {
				row.put(header.get(c), c < cells.size() ? resolve(cells.get(c)) : "");
			}
			rows.add(row);
		}
		return rows;
	}

	/** The rows as a TestNG data provider's array, one row (a Map) per test run. */
	public static Object[][] asDataProvider(String resource) {
		return rows(resource).stream().map(row -> new Object[] { row }).toArray(Object[][]::new);
	}

	private static List<String> lines(String resource) {
		InputStream in = CsvData.class.getClassLoader().getResourceAsStream(resource);
		if (in == null) {
			throw new IllegalStateException(resource + " was not found on the test classpath (src/test/resources)");
		}
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			return reader.lines().filter(line -> !line.isBlank()).toList();
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + resource, e);
		}
	}

	/** Splits a line at commas, except inside double quotes; "" inside quotes is a quote. */
	private static List<String> split(String line) {
		List<String> cells = new ArrayList<>();
		StringBuilder cell = new StringBuilder();
		boolean quoted = false;
		for (int i = 0; i < line.length(); i++) {
			char ch = line.charAt(i);
			if (quoted && ch == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
				cell.append('"');
				i++;
			} else if (ch == '"') {
				quoted = !quoted;
			} else if (ch == ',' && !quoted) {
				cells.add(cell.toString());
				cell.setLength(0);
			} else {
				cell.append(ch);
			}
		}
		cells.add(cell.toString());
		return cells;
	}

	private static String resolve(String value) {
		Matcher matcher = PLACEHOLDER.matcher(value);
		StringBuilder resolved = new StringBuilder();
		while (matcher.find()) {
			matcher.appendReplacement(resolved, Matcher.quoteReplacement(ConfigReader.get(matcher.group(1))));
		}
		return matcher.appendTail(resolved).toString();
	}
}
