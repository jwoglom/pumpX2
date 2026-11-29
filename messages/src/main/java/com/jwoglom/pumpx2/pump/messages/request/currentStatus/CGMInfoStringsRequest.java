package com.jwoglom.pumpx2.pump.messages.request.currentStatus;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.currentStatus.CGMInfoStringsResponse;

/**
 * Requests the CGM transmitter info strings (firmware/hardware versions, IDs) from the pump.
 *
 * <p>Discovered in the Tandem Mobi / t:slim X2 apps (TDCBleKit name {@code CGMInfoStrings}). Distinct
 * from the existing {@code CGMHardwareInfo} message. Not previously modelled by pumpx2.
 *
 * <p>Opcode 134 request / 135 response (CURRENT_STATUS) is firm. The request appears to carry no
 * cargo.
 */
// Tandem app (TDCBleKit) name: CGMInfoStringsRequest
@MessageProps(
    opCode=-122, // 134
    size=0,
    type=MessageType.REQUEST,
    characteristic=Characteristic.CURRENT_STATUS,
    response=CGMInfoStringsResponse.class
)
public class CGMInfoStringsRequest extends Message {
    public CGMInfoStringsRequest() {
        this.cargo = EMPTY;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == props().size());
        this.cargo = raw;
    }
}
