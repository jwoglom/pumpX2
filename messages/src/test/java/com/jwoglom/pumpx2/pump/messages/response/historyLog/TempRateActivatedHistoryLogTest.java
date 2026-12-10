package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import static com.jwoglom.pumpx2.pump.messages.MessageTester.assertHexEquals;
import static org.junit.Assert.assertEquals;

import org.apache.commons.codec.DecoderException;
import org.junit.Test;

public class TempRateActivatedHistoryLogTest {
    @Test
    public void testTempRateActivatedHistoryLog1() throws DecoderException {
        TempRateActivatedHistoryLog expected = (TempRateActivatedHistoryLog) new TempRateActivatedHistoryLog(
            // long pumpTimeSec, long sequenceNum, float percent, float duration, int unknown18, int tempRateId
            579777478L, 449311L, 50.0F, 7200000.0F, 2, 21
        ).withHeaderHighNibble(1);

        TempRateActivatedHistoryLog parsedRes = (TempRateActivatedHistoryLog) HistoryLogMessageTester.testSingle(
                "0210c6b38e221fdb06000000484200badb4a0200150000000000",
                expected
        );
        assertEquals(50.0F, parsedRes.getPercent(), 0);
        assertEquals(7200000.0F, parsedRes.getDuration(), 0);
        assertEquals(2, parsedRes.getUnknown18());
        assertEquals(21, parsedRes.getTempRateId());
        assertHexEquals(expected.getCargo(), parsedRes.getCargo());
    }

    // buildCargo must write each field at the offset parse() reads it from. Before this was
    // fixed, the legacy constructor wrote tempRateId at bytes 18-19 while parse() read 20-21.
    @Test
    public void testLegacyConstructorRoundTrip() {
        TempRateActivatedHistoryLog built = new TempRateActivatedHistoryLog(
            579777478L, 449311L, 50.0F, 7200000.0F, 21
        );

        TempRateActivatedHistoryLog parsed = (TempRateActivatedHistoryLog) HistoryLogParser.parse(built.getCargo());
        assertEquals(579777478L, parsed.getPumpTimeSec());
        assertEquals(449311L, parsed.getSequenceNum());
        assertEquals(50.0F, parsed.getPercent(), 0);
        assertEquals(7200000.0F, parsed.getDuration(), 0);
        assertEquals(0, parsed.getUnknown18());
        assertEquals(21, parsed.getTempRateId());
        assertHexEquals(built.getCargo(), parsed.getCargo());
    }

    // Recent pumps write a nonzero float at bytes 22-25 (meaning unknown); built records must
    // carry it through to parse().
    @Test
    public void testAllFieldsRoundTrip() {
        TempRateActivatedHistoryLog built = new TempRateActivatedHistoryLog(
            579777478L, 449311L, 0.0F, 7200000.0F, 2, 4248, 11.5F
        );

        TempRateActivatedHistoryLog parsed = (TempRateActivatedHistoryLog) HistoryLogParser.parse(built.getCargo());
        assertEquals(0.0F, parsed.getPercent(), 0);
        assertEquals(7200000.0F, parsed.getDuration(), 0);
        assertEquals(2, parsed.getUnknown18());
        assertEquals(4248, parsed.getTempRateId());
        assertEquals(11.5F, parsed.getUnknown22(), 0);
        assertHexEquals(built.getCargo(), parsed.getCargo());
    }
}
