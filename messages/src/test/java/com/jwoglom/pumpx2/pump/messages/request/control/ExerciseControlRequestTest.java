package com.jwoglom.pumpx2.pump.messages.request.control;

import static com.jwoglom.pumpx2.pump.messages.MessageTester.assertHexEquals;
import static com.jwoglom.pumpx2.pump.messages.MessageTester.initPumpState;
import static org.junit.Assert.assertEquals;

import com.jwoglom.pumpx2.pump.messages.MessageTester;
import com.jwoglom.pumpx2.pump.messages.PacketArrayList;
import com.jwoglom.pumpx2.pump.messages.bluetooth.CharacteristicUUID;
import com.jwoglom.pumpx2.pump.messages.bluetooth.TronMessageWrapper;
import com.jwoglom.pumpx2.shared.Hex;

import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;

public class ExerciseControlRequestTest {
    // No capture yet: this round-trips a signed request through the packetizer and parser.
    @Test
    public void testExerciseControlRequest_signedRoundTrip() {
        initPumpState(PacketArrayList.IGNORE_INVALID_HMAC, 0L);

        ExerciseControlRequest expected = new ExerciseControlRequest(ExerciseControlRequest.REQUEST_TYPE_STOP, ExerciseControlRequest.CHOICE_DURATION);
        TronMessageWrapper tron = new TronMessageWrapper(expected, (byte) 10);
        List<String> packets = tron.packets().stream()
                .map(p -> Hex.encodeHexString(p.build()))
                .collect(Collectors.toList());

        ExerciseControlRequest parsed = (ExerciseControlRequest) MessageTester.testMultiplePackets(
                packets, 10, CharacteristicUUID.CONTROL_CHARACTERISTICS, expected);

        assertHexEquals(expected.getCargo(), parsed.getCargo());
        assertEquals(ExerciseControlRequest.REQUEST_TYPE_STOP, parsed.getRequestType());
        assertEquals(ExerciseControlRequest.CHOICE_DURATION, parsed.getChoiceType());
    }
}
