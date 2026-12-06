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

public class SetLocalizationRequestTest {
    // No capture yet: this round-trips a signed request through the packetizer and parser.
    @Test
    public void testSetLocalizationRequest_signedRoundTrip() {
        initPumpState(PacketArrayList.IGNORE_INVALID_HMAC, 0L);

        SetLocalizationRequest expected = new SetLocalizationRequest(1, 2, 3);
        TronMessageWrapper tron = new TronMessageWrapper(expected, (byte) 10);
        List<String> packets = tron.packets().stream()
                .map(p -> Hex.encodeHexString(p.build()))
                .collect(Collectors.toList());

        SetLocalizationRequest parsed = (SetLocalizationRequest) MessageTester.testMultiplePackets(
                packets, 10, CharacteristicUUID.CONTROL_CHARACTERISTICS, expected);

        assertHexEquals(expected.getCargo(), parsed.getCargo());
        assertEquals(1, parsed.getGlucoseUOM());
        assertEquals(2, parsed.getLanguageSelected());
        assertEquals(3, parsed.getRegionSetting());
    }
}
