package com.example.musicweb.service.transactions;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.Base64;

import static com.example.musicweb.common.utils.HashUtils.BANK_ACCOUNT_NUMBER;

@Service
public class BankQrGenerator {

    // ===== Constants =====
    private static final String PAYLOAD_FORMAT_INDICATOR = "000201";
    private static final String POINT_OF_INITIATION_METHOD = "010212";
    private static final String GUID = "0010A000000727";
    private static final String SERVICE_CODE = "0208QRIBFTTA";
    private static final String TRANSACTION_CURRENCY = "5303704"; // VND
    private static final String COUNTRY_CODE = "5802VN";
    private static final String ACQUIRER_ID = "970407";

    // ===== Fields =====
    private String consumerAccountInformation = "";
    private String transactionAmount = "";
    private String additionalDataFieldTemplate = "";

    // ===== Builder Methods =====
    private String convertLength(int num) {
        return String.format("%02d", num);
    }

    public BankQrGenerator setTransactionAmount(String money) {
        this.transactionAmount = "54" + convertLength(money.length()) + money;
        return this;
    }

    public BankQrGenerator setBeneficiaryOrganization() {
        String acquirer = "00" + convertLength(ACQUIRER_ID.length()) + ACQUIRER_ID;
        String consumer = "01" + convertLength(BANK_ACCOUNT_NUMBER.length()) + BANK_ACCOUNT_NUMBER;
        String beneficiary = acquirer + consumer;

        String beneficiaryLength = convertLength(beneficiary.length());
        String consumerAccountInfoLength = convertLength(beneficiary.length() + 30);

        this.consumerAccountInformation =
                "38" + consumerAccountInfoLength +
                        GUID +
                        "01" + beneficiaryLength + beneficiary +
                        SERVICE_CODE;
        return this;
    }

    public BankQrGenerator setAdditionalDataFieldTemplate(String content) {
        this.additionalDataFieldTemplate =
                "62" + convertLength(content.length() + 4) +
                        "08" + convertLength(content.length()) +
                        content;
        return this;
    }

    // ===== Build =====
    public String build() {
        StringBuilder qrBuilder = new StringBuilder();
        qrBuilder.append(PAYLOAD_FORMAT_INDICATOR)
                .append(POINT_OF_INITIATION_METHOD)
                .append(consumerAccountInformation)
                .append(TRANSACTION_CURRENCY)
                .append(transactionAmount)
                .append(COUNTRY_CODE)
                .append(additionalDataFieldTemplate)
                .append("6304");

        int crcValue = CRC16.calcCRC(qrBuilder.toString().getBytes(StandardCharsets.UTF_8));
        String crcHex = String.format("%04X", crcValue);
        return qrBuilder.append(crcHex).toString();
    }

    // ===== QR Image Generator =====
    public static void generateQrImage(String qrContent, String filePath, int size) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, size, size);
        Path path = FileSystems.getDefault().getPath(filePath);
        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
    }

    public static BufferedImage generateQrImage(String qrContent, int size) throws WriterException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, size, size);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }

    // Tạo Base64 từ QR Content
    public String generateQrBase64(String qrContent, int size) throws WriterException, IOException {
        BufferedImage bufferedImage = generateQrImage(qrContent, size);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "PNG", baos);
        byte[] imageBytes = baos.toByteArray();
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
    }

    // ===== CRC Utility Inner Class =====
    private static class CRC16 {
        private static final int POLYNOMIAL = 0x1021;

        static int calcCRC(byte[] bytes) {
            int[] crcTable = new int[256];
            for (int i = 0; i < 256; i++) {
                int crc = i << 8;
                for (int j = 0; j < 8; j++) {
                    crc = ((crc & 0x8000) != 0) ? (crc << 1) ^ POLYNOMIAL : (crc << 1);
                }
                crcTable[i] = crc & 0xFFFF;
            }

            int crc = 0xFFFF;
            for (byte b : bytes) {
                int data = (b ^ (crc >> 8)) & 0xFF;
                crc = crcTable[data] ^ (crc << 8);
                crc &= 0xFFFF;
            }
            return crc & 0xFFFF;
        }
    }

}
