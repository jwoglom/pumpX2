package com.jwoglom.pumpx2.pump.messages.response.control;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.models.KnownApiVersion;
import com.jwoglom.pumpx2.pump.messages.models.StatusMessage;
import com.jwoglom.pumpx2.pump.messages.request.control.SetG6TransmitterIdRequest;

import java.math.BigInteger;

/**
 * <p>Named {@code SetCGMTransmitterIDResponse} in the Tandem Mobi and t:slim X2 apps (TDCBleKit).
 */
@MessageProps(
    opCode=-79,
    size=1,
    type=MessageType.RESPONSE,
    characteristic=Characteristic.CONTROL,
    signed=true,
    request=SetG6TransmitterIdRequest.class,
    minApi=KnownApiVersion.MOBI_API_V3_5
)
public class SetG6TransmitterIdResponse extends StatusMessage {
    private int status;

    public SetG6TransmitterIdResponse() {
        this.cargo = EMPTY;
        
    }

    public SetG6TransmitterIdResponse(int status) {
        this.cargo = buildCargo(status);
        this.status = status;

    }

    public void parse(byte[] raw) {
        raw = this.removeSignedRequestHmacBytes(raw);
        Validate.isTrue(raw.length == props().size());
        this.cargo = raw;
        this.status = raw[0];

    }

    public static byte[] buildCargo(int status) {
        return Bytes.combine(
                new byte[]{ (byte) status });
    }

    /**
     * @return 0 if successful
     */
    public int getStatus() {
        return status;
    }
}