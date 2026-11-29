package com.jwoglom.pumpx2.pump.messages.request.control;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Dates;
import com.jwoglom.pumpx2.pump.messages.response.control.ChangeTimeDateResponse;

import java.time.Instant;

/**
 * <p>Named {@code SetPumpTimeRequest} in the Tandem Mobi and t:slim X2 apps (TDCBleKit).
 */
@MessageProps(
    opCode=-42,
    size=4,
    type=MessageType.REQUEST,
    characteristic=Characteristic.CONTROL,
    signed=true,
    response=ChangeTimeDateResponse.class
)
public class ChangeTimeDateRequest extends Message {

    private long tandemEpochTime;
    private Instant instant;

    public ChangeTimeDateRequest() {
        this.cargo = EMPTY;
    }

    public ChangeTimeDateRequest(long tandemEpochTime) {
        this.cargo = buildCargo(tandemEpochTime);
        parse(cargo);
    }

    public ChangeTimeDateRequest(Instant timestamp) {
        this(Dates.fromInstantToJan12008EpochSeconds(timestamp));
    }

    public ChangeTimeDateRequest(byte[] raw) {
        parse(raw);
    }

    public void parse(byte[] raw) { 
        raw = this.removeSignedRequestHmacBytes(raw);
        Validate.isTrue(raw.length == props().size());
        this.cargo = raw;
        this.tandemEpochTime = Bytes.readUint32(raw, 0);
        this.instant = getInstant();
        
    }


    public static byte[] buildCargo(long tandemEpochTime) {
        return Bytes.combine(
                Bytes.toUint32(tandemEpochTime)
        );
    }


    public long getTandemEpochTime() {
        return tandemEpochTime;
    }


    public Instant getInstant() {
        return Dates.fromJan12008EpochSecondsToDate(tandemEpochTime);
    }

}