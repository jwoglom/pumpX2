package com.jwoglom.pumpx2.pump.messages.tdu;

/**
 * The status byte that starts every TDU control point response. Also the first field of
 * {@code SoftwareUpdateSliceCrcErrorHistoryLog}.
 */
public enum TduStatus {
    SUCCESS(0),
    LOAD_INVALID_IMAGE_TYPE(1),
    LOAD_INVALID_HASH_LENGTH(2),
    LOAD_IMAGE_ALREADY_LOADED(3),
    IMAGE_NOT_FOUND(4),
    FILE_TOO_LARGE(5),
    WORD_ALIGN_ERROR(6),
    SHA1_CHECK_FAILED(7),
    BAD_COMMIT_NO_APP(8),
    BAD_COMMIT_NO_FILE(9),
    INVALID_FILE_TYPE(10),
    NVM_BINARY_FILE_CORRUPTED(11),
    IMAGE_METADATA_CORRUPTED(12),
    INVALID_ERASE_START(13),
    FILE_TRANSFER_COMPLETED(14),
    FILE_TRANSFER_NOT_INITIALIZED(15),
    FILE_ADDRESS_ERROR(16),
    INVALID_STATE(17),
    NO_VALID_DECRYPT_KEY(18),
    DECRYPT_KEY_NOT_MATCHED(19),
    HMAC_CHECK_FAILED(20),
    INSUFFICIENT_CHARGE(21),
    CRYPTO_FAILURE(24),
    PUMP_NOT_SUSPENDED(25),
    STREAMING_HISTORY_LOG(26),
    INVALID_SOFTWARE_UPDATE_TYPE(28),
    INVALID_MESSAGE_PARAMETER(29),
    NVM_READ_FAILURE(30),
    BAD_SLICE_INDEX(50),
    BAD_PACKET_INDEX(51),
    BAD_SLICE_CRC32(52),
    UPDATE_FAULT(90),
    UPDATE_ERROR(91),
    UNKNOWN(255),
    ;

    private final int id;

    TduStatus(int id) {
        this.id = id;
    }

    public int id() {
        return id;
    }

    /**
     * @return the status with this id, or {@link #UNKNOWN} for an id Tandem's app does not name
     */
    public static TduStatus fromId(int id) {
        for (TduStatus s : values()) {
            if (s.id == id) {
                return s;
            }
        }
        return UNKNOWN;
    }
}
