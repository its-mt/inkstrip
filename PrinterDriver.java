package local.inkstrip;

import android.bluetooth.BluetoothDevice;
import android.graphics.Bitmap;

// Drivers own paper geometry, encoding and transport for a paired device.
interface PrinterDriver {
    String description();
    int width();
    int height();
    int paperHeight();
    void send(BluetoothDevice device, Bitmap image) throws Exception;
}
