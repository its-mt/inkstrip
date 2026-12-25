package local.inkstrip;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.graphics.Bitmap;
import android.graphics.Color;
import java.io.OutputStream;
import java.util.UUID;

final class D30 implements PrinterDriver {
    private static final UUID SERIAL = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb");
    public String description() { return "D30     /     14 × 50 mm"; }
    public int width() { return 400; }
    public int height() { return 96; }
    public int paperHeight() { return 112; }

    public void send(BluetoothDevice device, Bitmap image) throws Exception {
        if (image.getWidth() != width() || image.getHeight() != height())
            throw new IllegalArgumentException("Unexpected D30 image size");
        byte[] job = Raster.encode((x,y) -> image.getPixel(x,y) == Color.BLACK);
        try (BluetoothSocket socket = device.createRfcommSocketToServiceRecord(SERIAL)) {
            socket.connect();
            OutputStream out = socket.getOutputStream();
            for (int k=0; k<job.length; k+=128) {
                out.write(job,k,Math.min(128,job.length-k));
                out.flush();
                Thread.sleep(16);
            }
            Thread.sleep(1000);
        }
    }
}
