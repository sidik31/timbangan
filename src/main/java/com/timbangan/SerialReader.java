// FILE: src/main/java/com/timbangan/serial/SerialReader.java
package com.timbangan.serial;

import com.fazecast.jSerialComm.SerialPort;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class SerialReader {
    private SerialPort port;
    private InputStream in;

    public SerialReader(String portName) {
        try {
            port = SerialPort.getCommPort(portName);
            port.setBaudRate(9600); // sesuaikan baud timbangan
            port.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 1000, 0);

            if (port.openPort()) {
                System.out.println("Port " + portName + " berhasil dibuka");
                in = port.getInputStream();
            } else {
                System.out.println("Gagal membuka port " + portName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String readWeight() {
        if (in == null) return "";

        try {
            byte[] buffer = new byte[64];
            int len = in.read(buffer);
            if (len > 0) {
                String data = new String(buffer, 0, len, StandardCharsets.UTF_8).trim();
                // parsing angka dari string timbangan (contoh: "W= 12.34 kg")
                data = data.replaceAll("[^0-9.]", "");
                if (!data.isEmpty()) {
                    return data;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public void close() {
        try {
            if (in != null) in.close();
            if (port != null && port.isOpen()) port.closePort();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
