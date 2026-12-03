package com.example.expense;

import java.time.LocalDate;

/**
 * 一条收支记录。
 */
public class Record {
    private final int id;            // 编号
    private final LocalDate date;    // 日期
    private final boolean income;    // true=收入, false=支出
    private final String category;   // 分类，如 餐饮、交通
    private final double amount;     // 金额（正数）
    private final String note;       // 备注

    public Record(int id, LocalDate date, boolean income, String category, double amount, String note) {
        this.id = id;
        this.date = date;
        this.income = income;
        this.category = category;
        this.amount = amount;
        this.note = note;
    }

    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public boolean isIncome() { return income; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getNote() { return note; }

    /** 转为 CSV 一行 */
    public String toCsv() {
        return id + "," + date + "," + (income ? "收入" : "支出") + "," + category + "," + amount + "," + note;
    }

    /** 从 CSV 一行还原（备注中的逗号在输入时已被替换，所以最多拆 6 段） */
    public static Record fromCsv(String line) {
        String[] p = line.split(",", 6);
        return new Record(Integer.parseInt(p[0]), LocalDate.parse(p[1]),
                p[2].equals("收入"), p[3], Double.parseDouble(p[4]), p.length > 5 ? p[5] : "");
    }

    @Override
    public String toString() {
        return String.format("%-4d %-10s %-4s %-6s %9.2f  %s",
                id, date, income ? "收入" : "支出", category, amount, note);
    }
}
