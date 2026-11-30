/**
 * Read-only decoding of the Tandem Mobi's TDU (software update) characteristics.
 *
 * <p>The TDU service ({@code FDFA}) has two characteristics:
 * <ul>
 *   <li>The control point ({@code 7B83FFE8}) carries signed request/response messages,
 *       {@code [opCode][txId][len][payload][24-byte signature][CRC16]} with
 *       {@code len = payload + 24}. Unlike the other Tandem characteristics there is no two-byte
 *       packet header: each message is a single write or notification. Even opcodes are requests
 *       and odd opcodes responses. See {@link TduCommand} and {@link TduControlPointMessage}.</li>
 *   <li>The file point ({@code 7B83FFE7}) carries the update binaries as raw 111-byte writes,
 *       {@code [packetIndex][110 bytes]}, with no framing, signature or CRC of their own. 38 packets
 *       make one 4096-byte slice, which the control point confirms with a CRC-32.</li>
 * </ul>
 *
 * <p>Command, field and status names are those of the Tandem Mobi Android app. They were checked
 * against captured updates: every payload length matches the app, and every slice CRC-32 matches
 * the data sent on the file point.
 *
 * <p>This package only decodes. It deliberately has no builders for these commands: they install
 * pump firmware, which Tandem encrypts and authenticates, and an update requires insulin delivery
 * to be stopped. Even {@link TduCommand#CANCEL_TRANSFER}, which Tandem's app sends on every start,
 * would cut short an update the app is running if a second client sent it on the shared link.
 * The history records the pump writes during an update are parsed by the {@code SoftwareUpdate*}
 * classes in {@code response.historyLog}.
 */
package com.jwoglom.pumpx2.pump.messages.tdu;
