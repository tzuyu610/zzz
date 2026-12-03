package com.example.expense;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * 账本类：管理所有记录，提供增删、筛选、汇总与文件读写。
 */
public class Ledger {
    private final List<Record> records = new ArrayList<>();
    private int nextId = 1;   // 下一条记录的编号

    /** 添加记录，返回新记录 */
    public Record add(LocalDate date, boolean income, String category, double amount, String note) {
        Record r = new Record(nextId++, date, income, category, amount, note);
        records.add(r);
        return r;
    }

    /** 按编号删除 */
    public boolean remove(int id) {
        return records.removeIf(r -> r.getId() == id);
    }

    public List<Record> getAll() { return records; }

    /** 按分类筛选 */
    public List<Record> byCategory(String category) {
        List<Record> result = new ArrayList<>();
        for (Record r : records) {
            if (r.getCategory().equals(category)) result.add(r);
        }
        return result;
    }

    /** 按月份筛选，month 格式 yyyy-MM */
    public List<Record> byMonth(String month) {
        List<Record> result = new ArrayList<>();
        for (Record r : records) {
            if (r.getDate().toString().startsWith(month)) result.add(r);
        }
        return result;
    }

    /** 总收入 */
    public double totalIncome(List<Record> list) {
        double sum = 0;
        for (Record r : list) if (r.isIncome()) sum += r.getAmount();
        return sum;
    }

    /** 总支出 */
    public double totalExpense(List<Record> list) {
        double sum = 0;
        for (Record r : list) if (!r.isIncome()) sum += r.getAmount();
        return sum;
    }

    /** 各分类的支出合计（按分类名排序） */
    public Map<String, Double> expenseByCategory(List<Record> list) {
        Map<String, Double> map = new TreeMap<>();
        for (Record r : list) {
            if (!r.isIncome()) map.merge(r.getCategory(), r.getAmount(), Double::sum);
        }
        return map;
    }

    /** 保存到文件 */
    public void save(String path) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (Record r : records) pw.println(r.toCsv());
        }
    }

    /** 从文件读取；文件不存在则跳过 */
    public void load(String path) throws IOException {
        File f = new File(path);
        if (!f.exists()) return;
        records.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Record r = Record.fromCsv(line);
                records.add(r);
                nextId = Math.max(nextId, r.getId() + 1);
            }
        }
    }
}
