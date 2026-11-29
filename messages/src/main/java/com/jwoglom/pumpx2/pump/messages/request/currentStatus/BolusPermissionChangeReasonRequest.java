package com.jwoglom.pumpx2.pump.messages.request.currentStatus;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.models.KnownApiVersion;
import com.jwoglom.pumpx2.pump.messages.response.currentStatus.BolusPermissionChangeReasonResponse;

/**
 * TODO: causes an ErrorResponse!
 *
 * <p>Named {@code BolusPermissionChangeInfoRequest} in the Tandem Mobi and t:slim X2 apps (TDCBleKit).
 */
@MessageProps(
    opCode=-88, // 168
    size=2,
    type=MessageType.REQUEST,
    response=BolusPermissionChangeReasonResponse.class,
    minApi=KnownApiVersion.API_FUTURE
)
public class BolusPermissionChangeReasonRequest extends Message { 
    public BolusPermissionChangeReasonRequest() {

    }

    private int bolusId;
    public BolusPermissionChangeReasonRequest(int bolusId) {
        this.cargo = buildCargo(bolusId);
        this.bolusId = bolusId;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == props().size());
        this.cargo = raw;
        this.bolusId = Bytes.readShort(raw, 0);
    }

    public static byte[] buildCargo(int bolusId) {
        return Bytes.combine(
                Bytes.firstTwoBytesLittleEndian(bolusId));
    }

    
}