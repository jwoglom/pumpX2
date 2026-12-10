package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import static com.jwoglom.pumpx2.pump.messages.MessageTester.assertHexEquals;
import static org.junit.Assert.assertEquals;

import org.apache.commons.codec.DecoderException;
import org.junit.Test;

public class TempRateCompletedHistoryLogTest {
    @Test
    public void testTempRateCompletedHistoryLog1() throws DecoderException {
        TempRateCompletedHistoryLog expected = (TempRateCompletedHistoryLog) new TempRateCompletedHistoryLog(
            // long pumpTimeSec, long sequenceNum, int stopReason, int tempRateId, long timeLeft
            579784686L, 449606L, 3, 21, 0L
        ).withHeaderHighNibble(1);

        TempRateCompletedHistoryLog parsedRes = (TempRateCompletedHistoryLog) HistoryLogMessageTester.testSingle(
                "0f10eecf8e2246dc060003001500000000000000000000000000",
                expected
        );
        assertEquals(3, parsedRes.getStopReason());
        assertEquals(21, parsedRes.getTempRateId());
        assertEquals(0L, parsedRes.getTimeLeft());
        assertHexEquals(expected.getCargo(), parsedRes.getCargo());
    }

    // buildCargo must write each field at the offset parse() reads it from. Before this was
    // fixed, the legacy constructor wrote tempRateId at bytes 10-11 and timeLeft at 12-15 while
    // parse() read 12-13 and 14-17, so a nonzero timeLeft came back as a different tempRateId.
    @Test
    public void testLegacyConstructorRoundTrip() {
        TempRateCompletedHistoryLog built = new TempRateCompletedHistoryLog(
            579784686L, 449606L, 21, 300000L
        );

        TempRateCompletedHistoryLog parsed = (TempRateCompletedHistoryLog) HistoryLogParser.parse(built.getCargo());
        assertEquals(579784686L, parsed.getPumpTimeSec());
        assertEquals(449606L, parsed.getSequenceNum());
        assertEquals(0, parsed.getStopReason());
        assertEquals(21, parsed.getTempRateId());
        assertEquals(300000L, parsed.getTimeLeft());
        assertHexEquals(built.getCargo(), parsed.getCargo());
    }
}
