package com.jwoglom.pumpx2.pump.messages.response.currentStatus;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.request.currentStatus.CGMInfoStringsRequest;

/**
 * CGM transmitter info strings, in reply to {@link CGMInfoStringsRequest}.
 *
 * <p>Named {@code CGMInfoStringsResponse} in the Tandem Mobi and t:slim X2 apps (TDCBleKit); not
 * previously modelled by pumpx2. The app's Swift metadata exposes six byte-array fields
 * (transmitterFwVersion, transmitterHwVersion, transmitterBleHwId, transmitterSwNumber, pairingCode,
 * serialNumber), so the on-wire length is variable. The per-field encoding is not yet confirmed, so
 * the raw cargo is retained via {@link #getRawCargo()}; typed accessors should be added once a packet
 * capture confirms the layout.
 */
@MessageProps(
    opCode=-121,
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
    }

    public byte[] getRawCargo() {
        return cargo;
    }
}
