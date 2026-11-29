package com.jwoglom.pumpx2.pump.bluetooth;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelUuid;
import android.os.SystemClock;
import android.util.SparseArray;

import androidx.annotation.Nullable;

import com.jwoglom.pumpx2.pump.messages.bluetooth.BluetoothConstants;
import com.jwoglom.pumpx2.pump.messages.bluetooth.ServiceUUID;
import com.jwoglom.pumpx2.shared.Hex;
import com.jwoglom.pumpx2.util.timber.DebugTree;
import com.jwoglom.pumpx2.util.timber.LConfigurator;
import com.welie.blessed.BluetoothCentralManager;
import com.welie.blessed.BluetoothCentralManagerCallback;
import com.welie.blessed.BluetoothPeripheral;
import com.welie.blessed.ScanFailure;

import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import timber.log.Timber;

/**
 * An abstract class containing callback methods which are invoked when a Tandem pump is found.
 * Should be used for situations where a list of available devices is listed before connecting
 * to one of them.
 */
public abstract class TandemPumpFinder {
    // Keep dedupe disabled by default while we debug ready-state transitions.
    private static final boolean ENABLE_DEDUPED_READY_STATE_UPDATES = false;

    // BLE scanning reports the same pump several times per second, so the PUMP-FINDER-DISCOVERED
    // log line is emitted at most once per this interval per peripheral address. The first
    // sighting of an address is always logged.
    static final long DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS = 10_000;

    private final Context context;
    private final Handler handler;

    /**
     * Initializes TandemPumpFinder.
     *
     * @param context    Android context
     * @param timberTree the {@link Timber.Tree} which is initialized for logging with Timber.
     *                   Timber initialization is skipped if null. See {@link LConfigurator}
     */
    public TandemPumpFinder(Context context, @Nullable Timber.Tree timberTree) {
        this.context = context;
        this.handler = new Handler(Looper.getMainLooper());

        if (timberTree != null) {
            // Plant a tree
            Timber.plant(timberTree);
        } else {
            Timber.d("Skipped Timber tree initialization");
        }

        // Create BluetoothCentral
        central = new BluetoothCentralManager(context, bluetoothCentralManagerCallback, new Handler());
    }

    /**
     * Initializes TandemPumpFinder.
     *
     * @param context    Android context
     */
    public TandemPumpFinder(Context context) {
        this(context, Timber.Tree.class.cast(new DebugTree()));
    }

    /**
     * When a pump is discovered, this callback is invoked. It may be invoked multiple times for
     * the same bluetooth device.
     *
     * @param peripheral the BluetoothPeripheral for the discovered pump
     * @param scanResult the ScanResult for the discovered pump
     */
    public abstract void onDiscoveredPump(BluetoothPeripheral peripheral, ScanResult scanResult, PumpReadyState readyState);
    public abstract void onBluetoothState(boolean isBluetoothEnabled);

    private BluetoothCentralManager central;
    private final TandemPumpFinder instance = this;
    private final Map<String, PumpReadyState> pumpReadyStateByAddress = new HashMap<>();
    // Last SystemClock.elapsedRealtime() at which PUMP-FINDER-DISCOVERED was logged, per address.
    private final Map<String, Long> discoveredPeripheralLogTimeByAddress = new HashMap<>();

    // Callback for generic BT events
    private final BluetoothCentralManagerCallback bluetoothCentralManagerCallback = new BluetoothCentralManagerCallback() {

        @Override
        public void onDiscoveredPeripheral(@NotNull BluetoothPeripheral peripheral, @NotNull ScanResult scanResult) {
            if (shouldLogDiscoveredPeripheral(peripheral.getAddress())) {
                Timber.i("PUMP-FINDER-DISCOVERED(%s): addr=%s connState=%s bondState=%s", peripheral.getName(), peripheral.getAddress(), peripheral.getState(), peripheral.getBondState());
            }
            PumpReadyState readyState = parsePumpReadyState(scanResult);
            if (ENABLE_DEDUPED_READY_STATE_UPDATES && !shouldEmitPumpReadyStateUpdate(peripheral.getAddress(), readyState)) {
                return;
            }
            Timber.i("PUMP-FINDER-READY-STATE(%s): addr=%s readyState=%s", peripheral.getName(), peripheral.getAddress(), readyState);
            instance.onDiscoveredPump(peripheral, scanResult, readyState);
        }

        @Override
        public void onBluetoothAdapterStateChanged(int state) {
            Timber.d("TandemPumpFinder: bluetooth adapter changed state to %d", state);
            if (state == BluetoothAdapter.STATE_ON) {
                // Bluetooth is on now, start scanning again
                // Scan for peripherals with a certain service UUIDs
                startScan();
                instance.onBluetoothState(true);
            } else {
                instance.onBluetoothState(false);
            }
        }

        @Override
        public void onScanFailed(@NotNull ScanFailure scanFailure) {
            Timber.i("TandemPumpFinder: scanning failed with error %s", scanFailure);
        }
    };

    public Optional<BluetoothPeripheral> getAlreadyBondedPump() {
        // the BLESSED library doesn't include a function to get a list of all
        // bonded devices, and we want to check for a bonded Tandem device which
        // might have been done by the t:connect app itself outside of our knowledge.
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();

        @SuppressLint("MissingPermission")
        Set<BluetoothDevice> bondedDevices = adapter.getBondedDevices();
        for (BluetoothDevice device : bondedDevices) {
            @SuppressLint("MissingPermission")
            String name = device.getName();
            @SuppressLint("MissingPermission")
            String address = device.getAddress();
            if (StringUtils.isNotBlank(name) && BluetoothConstants.isTandemBluetoothDevice(name)) {
                BluetoothPeripheral peripheral = central.getPeripheral(address);
                Timber.d("TandemPumpFinder: bondedDevice on adapter '%s' (%s) appears to be a Tandem device, returning", name, address);
                return Optional.of(peripheral);
            }
        }
        Timber.d("TandemPumpFinder: no bonded Tandem device found");
        return Optional.empty();
    }

    private void immediateScanForPeripherals() {
        Timber.d("TandemPumpFinder: Scanning for all Tandem peripherals");
        Optional<BluetoothPeripheral> alreadyBondedPump = getAlreadyBondedPump();
        ArrayList<ScanFilter> scanFilters = new ArrayList<>();
        scanFilters.add(new ScanFilter.Builder()
                .setServiceUuid(ParcelUuid.fromString(ServiceUUID.PUMP_SERVICE_UUID.toString()))
                .build());
        alreadyBondedPump.ifPresent(alreadyBonded -> {
            scanFilters.add(new ScanFilter.Builder()
                    .setDeviceName(alreadyBonded.getName())
                    .build());
            scanFilters.add(new ScanFilter.Builder()
                    .setDeviceAddress(alreadyBonded.getAddress())
                    .build());
        });
        Timber.i("TandemPumpFinder: using ScanFilters: %s", scanFilters);
        central.scanForPeripheralsUsingFilters(scanFilters);
    }

    public void startScan() {
        Timber.i("TandemPumpFinder: startScan");
        synchronized (pumpReadyStateByAddress) {
            pumpReadyStateByAddress.clear();
        }
        synchronized (discoveredPeripheralLogTimeByAddress) {
            discoveredPeripheralLogTimeByAddress.clear();
        }
        // Scan for peripherals with a certain service UUIDs
        central.startPairingPopupHack();

        handler.postDelayed(this::immediateScanForPeripherals, 1000);
    }


    /**
     * Stops the pump finder operation. Should be completed before continuing to connect to the pump
     * using TandemPump.
     */
    public void stop() {
        central.stopScan();
        central.close();
    }

    private boolean shouldEmitPumpReadyStateUpdate(String peripheralAddress, PumpReadyState readyState) {
        synchronized (pumpReadyStateByAddress) {
            PumpReadyState previous = pumpReadyStateByAddress.get(peripheralAddress);
            if (previous == readyState) {
                return false;
            }
            pumpReadyStateByAddress.put(peripheralAddress, readyState);
            return true;
        }
    }

    private boolean shouldLogDiscoveredPeripheral(String peripheralAddress) {
        synchronized (discoveredPeripheralLogTimeByAddress) {
            return shouldLogDiscoveredPeripheral(discoveredPeripheralLogTimeByAddress, peripheralAddress, SystemClock.elapsedRealtime());
        }
    }

    /**
     * Decides whether the PUMP-FINDER-DISCOVERED line should be logged for this address now, and
     * records nowMs as the address's last-logged time when it should. Not thread-safe: callers
     * must synchronize on lastLoggedMsByAddress.
     *
     * @param lastLoggedMsByAddress last-logged time per address, from a monotonic clock
     * @param peripheralAddress the discovered peripheral's address
     * @param nowMs current time in milliseconds, from the same monotonic clock
     * @return true for the first sighting of an address, or once at least
     *         {@link #DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS} has passed since it was last logged
     */
    static boolean shouldLogDiscoveredPeripheral(Map<String, Long> lastLoggedMsByAddress, String peripheralAddress, long nowMs) {
        Long lastLoggedMs = lastLoggedMsByAddress.get(peripheralAddress);
        if (lastLoggedMs != null && nowMs - lastLoggedMs < DISCOVERED_PERIPHERAL_LOG_INTERVAL_MS) {
            return false;
        }
        lastLoggedMsByAddress.put(peripheralAddress, nowMs);
        return true;
    }

    private static <C> List<C> sparseArrayToList(SparseArray<C> sparseArray) {
        if (sparseArray == null) {
            return null;
        }
        List<C> arrayList = new ArrayList<C>(sparseArray.size());
        for (int i = 0; i < sparseArray.size(); i++) {
            arrayList.add(sparseArray.valueAt(i));
        }
        return arrayList;
    }

    private PumpReadyState parsePumpReadyState(@Nullable ScanResult scanResult) {
        if (scanResult == null || scanResult.getScanRecord() == null) {
            return PumpReadyState.UNKNOWN;
        }

        SparseArray<byte[]> manufacturerSpecificData = scanResult.getScanRecord().getManufacturerSpecificData();
        if (manufacturerSpecificData == null || manufacturerSpecificData.size() == 0) {
            return PumpReadyState.UNKNOWN;
        }

        for (int i = 0; i < manufacturerSpecificData.size(); i++) {
            byte[] payload = manufacturerSpecificData.valueAt(i);
            if (payload == null || payload.length == 0) {
                continue;
            }
            PumpReadyState state = decodePumpReadyStateFromPayload(payload);
            if (state != PumpReadyState.UNKNOWN) {
                return state;
            }
        }
        return PumpReadyState.UNKNOWN;
    }

    private PumpReadyState decodePumpReadyStateFromPayload(byte[] payload) {
        // Match TandemKit parsing: use the trailing manufacturer-data byte as the ready-state.
        return PumpReadyState.fromManufacturerStateByte(payload[payload.length - 1]);
    }
}
