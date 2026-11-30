package com.example.wattbill;

public class BillRecord {
    private int id;
    private String month;
    private int units;
    private double rebate;
    private double totalCharges;
    private double finalCost;

    public BillRecord() {}

    public BillRecord(int id, String month, int units, double rebate, double totalCharges, double finalCost) {
        this.id = id;
        this.month = month;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public int getUnits() { return units; }
    public void setUnits(int units) { this.units = units; }

    public double getRebate() { return rebate; }
    public void setRebate(double rebate) { this.rebate = rebate; }

    public double getTotalCharges() { return totalCharges; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }

    public double getFinalCost() { return finalCost; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}
