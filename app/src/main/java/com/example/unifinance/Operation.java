package com.example.unifinance;

public class Operation {

    public String category;
    public String amount;
    public boolean isIncome;

    public Operation(String category, String amount, boolean isIncome) {
        this.category = category;
        this.amount = amount;
        this.isIncome = isIncome;
    }
}