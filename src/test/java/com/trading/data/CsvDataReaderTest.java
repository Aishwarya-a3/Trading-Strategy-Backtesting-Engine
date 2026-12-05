package com.trading.data;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;

class CsvDataReaderTest {
    @TempDir Path temp;
    @Test void sortsRowsAndSkipsInvalidAndDuplicateRows() throws Exception {
        Path file = temp.resolve("data.csv");
        Files.writeString(file, "Timestamp,Open,High,Low,Close,Volume\n09:16,100,102,99,101,10\n09:15,100,102,99,101,10\n09:15,100,102,99,101,10\n09:17,100,99,98,101,10\n");
        var candles = new CsvDataReader().read(file);
        assertEquals(2, candles.size());
        assertEquals("09:15", candles.get(0).timestamp());
        assertEquals("09:16", candles.get(1).timestamp());
    }
}
