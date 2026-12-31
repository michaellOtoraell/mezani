package com.ottech.mezani.hotel.helper;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;

public final class QrCardHelper {
  public static byte[] card(String hotel, String table, String url) throws Exception {
    var image = new BufferedImage(600, 780, BufferedImage.TYPE_INT_RGB);
    var g = image.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, 600, 780);
    g.setColor(new Color(0xC6A15B));
    g.fillRect(0, 0, 600, 12);
    centre(g, hotel, Font.BOLD, 40, 75, new Color(0x171717));
    centre(g, "Scan to order", Font.PLAIN, 22, 112, new Color(0x777777));
    g.drawImage(MatrixToImageWriter.toBufferedImage(new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, 500, 500)), 50, 130, null);
    var label = table.toLowerCase().startsWith("table") ? table : "Table " + table;
    centre(g, label, Font.BOLD, 46, 690, new Color(0x171717));
    centre(g, "Powered by Mezani", Font.PLAIN, 18, 745, new Color(0xA98442));
    g.dispose();
    var out = new ByteArrayOutputStream();
    ImageIO.write(image, "PNG", out);
    return out.toByteArray();
  }

  // Shrinks long names until they fit the card.
  private static void centre(Graphics2D g, String text, int style, int size, int y, Color colour) {
    do g.setFont(new Font(Font.SERIF, style, size--));
    while (g.getFontMetrics().stringWidth(text) > 540 && size > 12);
    g.setColor(colour);
    g.drawString(text, (600 - g.getFontMetrics().stringWidth(text)) / 2, y);
  }
}
