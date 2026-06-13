package com.example.individualassignment_alec5b;

public class Bill {
    String id;
    String month;
    int unit;
    double totalCharges;
    double rebate;
    double finalCost;

    public Bill(String id, String month, int unit, double totalCharges, double rebate, double finalCost) {
        this.id = id;
        this.month = month;
        this.unit = unit;
        this.totalCharges = totalCharges;
        this.rebate = rebate;
        this.finalCost = finalCost;
    }
}