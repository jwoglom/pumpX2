package com.jwoglom.pumpx2.pump.messages.response.currentStatus;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.request.currentStatus.CGMInfoStringsRequest;

/**
 * CGM transmitter info strings, in reply to {@link CGMInfoStringsRequest}.
 *
 * <p>Discovered in the Tandem Mobi / t:slim X2 apps (TDCBleKit name {@code CGMInfoStrings}). The
 * app's Swift type metadata (mock response layout) exposes six string-valued properties, in this
 * order: {@code transmitterFwVersion, transmitterHwVersion, transmitterBleHwId, transmitterSwNumber,
 * pairingCode, serialNumber}.
 *
 * <p>Opcode 135 (CURRENT_STATUS) is firm. Runtime inspection of the app's Swift metadata (via Frida)
 * shows these six properties are each a byte array ({@code [UInt8]}), so the on-wire total length is
 * variable. TODO (needs packet capture to confirm): the per-field encoding (fixed-width vs
 * length-prefixed vs NUL-terminated) is still unknown. For now the raw cargo is retained and
 * {@link #getRawCargo()} exposes it; typed accessors should be added once the encoding is captured.
 * {@code variableSize=true} keeps parsing lenient.
 */
// Tandem app (TDCBleKit) name: CGMInfoStringsResponse
@MessageProps(
    opCode=-121, // 135
    size=0,
    variableSize=true,
    type=MessageType.RESPONSE,
    characteristic=Characteristic.CURRENT_STATUS,
    request=CGMInfoStringsRequest.class
)
public class CGMInfoStringsResponse extends Message {
    public CGMInfoStringsResponse() {}

    public CGMInfoStringsResponse(byte[] raw) {
        parse(raw);
    }

    public void parse(byte[] raw) {
        this.cargo = raw;
        // TODO: decode the six string fields once the on-wire string encoding is confirmed.
    }

    public byte[] getRawCargo() {
        return cargo;
    }
}
