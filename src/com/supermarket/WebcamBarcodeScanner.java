package com.supermarket;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.google.zxing.Result;
import com.google.zxing.NotFoundException;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.LuminanceSource;

import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

public class WebcamBarcodeScanner {

    public static void scanWithPreview(Consumer<String> callback) {

        new Thread(() -> {

            Webcam webcam = Webcam.getDefault();

            if (webcam == null) {
                JOptionPane.showMessageDialog(null, "No webcam detected!");
                return;
            }

            webcam.setViewSize(new Dimension(640, 480));
            webcam.open();

            // Create preview window
            JFrame frame = new JFrame("Scan Barcode - Camera");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setLayout(new BorderLayout());

            WebcamPanel panel = new WebcamPanel(webcam);
            panel.setFPSDisplayed(true);
            panel.setMirrored(true);

            frame.add(panel, BorderLayout.CENTER);
            frame.setSize(700, 550);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            while (frame.isVisible()) {
                try {
                    BufferedImage image = webcam.getImage();
                    if (image == null) continue;

                    LuminanceSource source = new BufferedImageLuminanceSource(image);
                    BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

                    Result result = new MultiFormatReader().decode(bitmap);

                    String barcodeText = result.getText();

                    // Close everything after successful scan
                    webcam.close();
                    frame.dispose();

                    if (callback != null) {
                        callback.accept(barcodeText);
                    }

                    break;

                } catch (NotFoundException e) {
                    // No barcode found, keep scanning
                } catch (Exception e) {
                    e.printStackTrace();
                    break;
                }
            }

            if (webcam.isOpen()) {
                webcam.close();
            }

        }).start();
    }
}
