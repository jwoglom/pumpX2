package com.jwoglom.pumpx2.pump.messages.response.control;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.request.control.FuelGaugeDataRequest;

/**
 * Battery fuel-gauge readings, in reply to {@link FuelGaugeDataRequest}.
 *
 * <p>Discovered in the Tandem Mobi / t:slim X2 apps (TDCBleKit name {@code FuelGaugeData}).
 *
 * <p>Cargo layout (8 bytes, little-endian) — confirmed from the app's Swift type metadata (the four
 * stored properties and their exact widths were read at runtime via Frida; the technique was
 * validated against {@code LocalizationResponse}, whose metadata sizes reproduce pumpx2's known
 * 7-byte layout):
 * <pre>
 *   [0-1] batteryVoltage          uint16
 *   [2-3] batteryCurrent          int16   (signed; negative while charging)
 *   [4-5] remainingChargeCapacity uint16
 *   [6-7] fullChargeCapacity      uint16
 * </pre>
 * TODO (needs packet capture to confirm): the units (mV / mA / mAh assumed) are not yet verified.
 */
// Tandem app (TDCBleKit): FuelGaugeDataResponse (opcode 209, CONTROL)
@MessageProps(
    opCode=-47, // 209
    size=8,
    type=MessageType.RESPONSE,
    characteristic=Characteristic.CONTROL,
    request=FuelGaugeDataRequest.class
)
public class FuelGaugeDataResponse extends Message {
    private int batteryVoltage;
    private int batteryCurrent;
    private int remainingChargeCapacity;
    private int fullChargeCapacity;

    public FuelGaugeDataResponse() {}

    public FuelGaugeDataResponse(byte[] raw) {
        parse(raw);
    }

    public FuelGaugeDataResponse(int batteryVoltage, int batteryCurrent, int remainingChargeCapacity, int fullChargeCapacity) {
        this.batteryVoltage = batteryVoltage;
        this.batteryCurrent = batteryCurrent;
        this.remainingChargeCapacity = remainingChargeCapacity;
        this.fullChargeCapacity = fullChargeCapacity;
        this.cargo = buildCargo(batteryVoltage, batteryCurrent, remainingChargeCapacity, fullChargeCapacity);
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == props().size());
        this.cargo = raw;
        this.batteryVoltage = Bytes.readShort(raw, 0);
        this.batteryCurrent = (short) Bytes.readShort(raw, 2); // signed int16
        this.remainingChargeCapacity = Bytes.readShort(raw, 4);
        this.fullChargeCapacity = Bytes.readShort(raw, 6);
    }

    public static byte[] buildCargo(int batteryVoltage, int batteryCurrent, int remainingChargeCapacity, int fullChargeCapacity) {
        return Bytes.combine(
            Bytes.firstTwoBytesLittleEndian(batteryVoltage),
            Bytes.firstTwoBytesLittleEndian(batteryCurrent),
            Bytes.firstTwoBytesLittleEndian(remainingChargeCapacity),
            Bytes.firstTwoBytesLittleEndian(fullChargeCapacity));
    }

    /** Battery voltage (uint16; units assumed mV, unconfirmed). */
    public int getBatteryVoltage() {
        return batteryVoltage;
    }

    /** Battery current (signed int16; negative while charging; units assumed mA, unconfirmed). */
    public int getBatteryCurrent() {
        return batteryCurrent;
    }

    /** Remaining charge capacity (uint16; units assumed mAh, unconfirmed). */
    public int getRemainingChargeCapacity() {
        return remainingChargeCapacity;
    }

    /** Full charge capacity (uint16; units assumed mAh, unconfirmed). */
    public int getFullChargeCapacity() {
        return fullChargeCapacity;
    }
}
