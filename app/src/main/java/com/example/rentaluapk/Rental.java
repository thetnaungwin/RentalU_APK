package com.example.rentaluapk;
import android.graphics.Bitmap;
public class Rental {
    private String referenceNumber;
    private String propertyType;
    private String reporterName;
    private Bitmap imageBitmap;

    public Rental(String referenceNumber, String propertyType, String reporterName, Bitmap imageBitmap) {
        this.referenceNumber = referenceNumber;
        this.propertyType = propertyType;
        this.reporterName = reporterName;
        this.imageBitmap = imageBitmap;
    }

    public String getReferenceNumber() { return referenceNumber; }
    public String getPropertyType() { return propertyType; }
    public String getReporterName() { return reporterName; }
    public Bitmap getImageBitmap() { return imageBitmap; }
}
