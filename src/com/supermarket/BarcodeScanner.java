package com.supermarket;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class BarcodeScanner {

    public static String scan(String imagePath) {

        try {
            BufferedImage image =
                    ImageIO.read(new File(imagePath));

            LuminanceSource source =
                    new BufferedImageLuminanceSource(image);

            BinaryBitmap bitmap =
                    new BinaryBitmap(new HybridBinarizer(source));

            Result result =
                    new MultiFormatReader().decode(bitmap);

            return result.getText();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
