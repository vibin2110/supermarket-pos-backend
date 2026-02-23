package com.supermarket;


import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class ZXingTest {

    public static void main(String[] args) {

        try {

            BufferedImage image =
                    ImageIO.read(new File("pub-ean-13-barcode-v1.png"));

            LuminanceSource source =
                    new BufferedImageLuminanceSource(image);

            BinaryBitmap bitmap =
                    new BinaryBitmap(new HybridBinarizer(source));

            Result result =
                    new MultiFormatReader().decode(bitmap);

            System.out.println("Barcode Text: " + result.getText());

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
