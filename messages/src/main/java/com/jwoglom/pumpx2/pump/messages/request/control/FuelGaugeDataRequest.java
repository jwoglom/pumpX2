package com.jwoglom.pumpx2.pump.messages.request.control;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.control.FuelGaugeDataResponse;

/**
 * Requests the battery fuel-gauge readings from the pump.
 *
 * <p>Discovered in the Tandem Mobi / t:slim X2 apps (TDCBleKit), where this message pair is named
 * {@code FuelGaugeData}. Not previously modelled by pumpx2.
 *
 * <p>The opcode (208 request / 209 response, CONTROL characteristic) was read directly from the
 * app's control-message opcode table and is firm. The request appears to carry no cargo.
 */
// Tandem app (TDCBleKit) name: FuelGaugeDataRequest
@MessageProps(
    opCode=-48, // 208
    size=0,
    type=MessageType.REQUEST,
    characteristic=Characteristic.CONTROL,
    response=FuelGaugeDataResponse.class,
    signed=true
)
public class FuelGaugeDataRequest extends Message {
    public FuelGaugeDataRequest() {
        this.cargo = EMPTY;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == props().size());
        this.cargo = raw;
    }
}
