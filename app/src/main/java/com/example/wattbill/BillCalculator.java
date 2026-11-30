package com.example.wattbill;

public class BillCalculator {

    public static double calculateTotalCharges(int units) {
        if (units <= 0) return 0.0;

        double totalSen = 0.0;

        // Block 1: 1 - 200 kWh @ 21.8 sen
        int block1 = Math.min(units, 200);
        totalSen += block1 * 21.8;

        // Block 2: 201 - 300 kWh (next 100 units) @ 33.4 sen
        if (units > 200) {
            int block2 = Math.min(units - 200, 100);
            totalSen += block2 * 33.4;
        }

        // Block 3: 301 - 600 kWh (next 300 units) @ 51.6 sen
        if (units > 300) {
            int block3 = Math.min(units - 300, 300);
            totalSen += block3 * 51.6;
        }

        // Block 4: 601 - 1000+ kWh @ 54.6 sen
        if (units > 600) {
            int block4 = units - 600;
            totalSen += block4 * 54.6;
        }

        return totalSen / 100.0; // Convert sen to RM
    }

    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        return totalCharges - (totalCharges * (rebatePercent / 100.0));
    }
}
