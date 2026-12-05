package com.trading.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import com.trading.model.Candle;

/** Reads comma- or tab-delimited OHLCV data. Invalid rows are skipped with a warning. */
public class CsvDataReader {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

    public List<Candle> read(Path path) throws IOException {
        Map<String, Candle> unique = new LinkedHashMap<>();
        List<String> lines = Files.readAllLines(path);
        for (int lineNo = 0; lineNo < lines.size(); lineNo++) {
            String line = lines.get(lineNo).trim();
            if (line.isEmpty()) continue;
            if (lineNo == 0 && line.toLowerCase(Locale.ROOT).startsWith("timestamp")) continue;
            String[] f = line.split("\\s*,\\s*|\\t+", -1);
            if (f.length != 6) { warn(lineNo, "expected 6 columns", line); continue; }
            try {
                String timestamp = f[0].trim();
                if (timestamp.isEmpty()) throw new IllegalArgumentException("missing timestamp");
                double open = Double.parseDouble(f[1].trim());
                double high = Double.parseDouble(f[2].trim());
                double low = Double.parseDouble(f[3].trim());
                double close = Double.parseDouble(f[4].trim());
                long volume = Long.parseLong(f[5].trim());
                if (!finitePositive(open) || !finitePositive(high) || !finitePositive(low) || !finitePositive(close)
                        || volume < 0 || high < Math.max(open, Math.max(low, close))
                        || low > Math.min(open, Math.min(high, close))) {
                    throw new IllegalArgumentException("invalid OHLCV values");
                }
                Candle candle = new Candle(timestamp, open, high, low, close, volume);
                // Keep the first valid occurrence of a duplicate timestamp.
                if (unique.putIfAbsent(timestamp, candle) != null) warn(lineNo, "duplicate timestamp ignored", line);
            } catch (IllegalArgumentException ex) {
                warn(lineNo, ex.getMessage(), line);
            }
        }
        List<Candle> result = new ArrayList<>(unique.values());
        result.sort(Comparator.comparing(Candle::timestamp, CsvDataReader::compareTimestamps));
        return result;
    }

    private static boolean finitePositive(double value) { return Double.isFinite(value) && value > 0; }
    private static void warn(int line, String reason, String content) {
        System.err.printf("Skipping CSV line %d (%s): %s%n", line + 1, reason, content);
    }
    private static int compareTimestamps(String a, String b) {
        try { return LocalDateTime.parse(a, DATE_TIME_FORMAT).compareTo(LocalDateTime.parse(b, DATE_TIME_FORMAT)); }
        catch (DateTimeParseException ignored) {
            try { return java.time.LocalTime.parse(a, TIME_FORMAT).compareTo(java.time.LocalTime.parse(b, TIME_FORMAT)); }
            catch (DateTimeParseException ignoredAgain) { return a.compareTo(b); }
        }
    }
}
