package com.jwoglom.pumpx2.pump.messages.request.currentStatus;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.currentStatus.CGMInfoStringsResponse;

/**
 * Requests the CGM transmitter info strings (firmware/hardware versions, IDs) from the pump. Distinct
 * from {@link com.jwoglom.pumpx2.pump.messages.request.currentStatus.CGMHardwareInfoRequest}.
 *
 * <p>Named {@code CGMInfoStringsRequest} in the Tandem Mobi and t:slim X2 apps (TDCBleKit); not
 * previously modelled by pumpx2. The request carries no cargo.
 */
@MessageProps(
    opCode=-122,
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
