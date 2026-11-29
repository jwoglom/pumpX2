package com.jwoglom.pumpx2.pump.bluetooth;

import static com.jwoglom.pumpx2.pump.bluetooth.TandemPumpFinder.DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS;
import static com.jwoglom.pumpx2.pump.bluetooth.TandemPumpFinder.shouldLogDiscoveredPeripheral;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class TandemPumpFinderTest {
    private static final String PUMP_A = "00:11:22:33:44:AA";
    private static final String PUMP_B = "00:11:22:33:44:BB";
    private static final long START_MS = 123_456L;

    @Test
    public void testShouldLogDiscoveredPeripheral_logsFirstSightingImmediately() {
        Map<String, Long> lastLogged = new HashMap<>();
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS));
        assertEquals(Long.valueOf(START_MS), lastLogged.get(PUMP_A));
    }

    @Test
    public void testShouldLogDiscoveredPeripheral_suppressesRepeatsWithinInterval() {
        Map<String, Long> lastLogged = new HashMap<>();
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS));
        assertFalse(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS));
        assertFalse(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS + 250));
        assertFalse(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS + DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS - 1));
        // Suppressed sightings must not push the window forward.
        assertEquals(Long.valueOf(START_MS), lastLogged.get(PUMP_A));
    }

    @Test
    public void testShouldLogDiscoveredPeripheral_logsAgainOnceIntervalElapses() {
        Map<String, Long> lastLogged = new HashMap<>();
        long secondLog = START_MS + DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS;
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS));
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, secondLog));
        // The next window is measured from the second log.
        assertFalse(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, secondLog + DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS - 1));
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, secondLog + DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS));
    }

    @Test
    public void testShouldLogDiscoveredPeripheral_throttlesEachAddressIndependently() {
        Map<String, Long> lastLogged = new HashMap<>();
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS));
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_B, START_MS + 100));
        assertFalse(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS + 200));
        assertFalse(shouldLogDiscoveredPeripheral(lastLogged, PUMP_B, START_MS + 300));
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS + DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS));
        assertFalse(shouldLogDiscoveredPeripheral(lastLogged, PUMP_B, START_MS + DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS));
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_B, START_MS + 100 + DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS));
    }

    @Test
    public void testShouldLogDiscoveredPeripheral_logsAgainAfterStateCleared() {
        Map<String, Long> lastLogged = new HashMap<>();
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS));
        // startScan() clears the map, so a restarted scan logs the pump right away.
        lastLogged.clear();
        assertTrue(shouldLogDiscoveredPeripheral(lastLogged, PUMP_A, START_MS + 1));
    }
}
