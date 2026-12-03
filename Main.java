package com.example.expense;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * 程序入口：个人记账本的控制台菜单。
 */
public class Main {
    private static final String DATA_FILE = "ledger.csv";
    private static final String HEADER =
            String.format("%-4s %-10s %-4s %-6s %9s  %s", "编号", "日期", "类型", "分类", "金额", "备注");

    public static void main(String[] args) {
        Ledger ledger = new Ledger();
        try {
            ledger.load(DATA_FILE);
        } catch (IOException | RuntimeException e) {
            System.out.println("读取数据失败：" + e.getMessage());
        }

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n===== 个人记账本 =====");
            System.out.println("1. 记一笔收入");
            System.out.println("2. 记一笔支出");
            System.out.println("3. 查看全部记录");
            System.out.println("4. 按分类查询");
            System.out.println("5. 月度汇总");
            System.out.println("6. 删除记录");
            System.out.println("0. 保存并退出");
            System.out.print("请选择：");
            switch (sc.nextLine().trim()) {
                case "1": addRecord(ledger, sc, true); break;
                case "2": addRecord(ledger, sc, false); break;
                case "3": printList(ledger.getAll()); break;
                case "4":
                    System.out.print("请输入分类：");
                    printList(ledger.byCategory(sc.nextLine().trim()));
                    break;
                case "5": monthSummary(ledger, sc); break;
                case "6":
                    System.out.print("请输入要删除的编号：");
                    try {
                        int id = Integer.parseInt(sc.nextLine().trim());
                        System.out.println(ledger.remove(id) ? "删除成功。" : "未找到该编号。");
                    } catch (NumberFormatException e) {
                        System.out.println("请输入数字编号。");
                    }
                    break;
                case "0":
                    try {
                        ledger.save(DATA_FILE);
                        System.out.println("已保存，再见！");
                    } catch (IOException e) {
                        System.out.println("保存失败：" + e.getMessage());
                    }
                    return;
                default: System.out.println("无效选项。");
            }
        }
    }

    private static void addRecord(Ledger ledger, Scanner sc, boolean income) {
        LocalDate date = readDate(sc);
        System.out.print("分类（如 餐饮/交通/工资）：");
        String category = clean(sc.nextLine());
        double amount = readAmount(sc);
        System.out.print("备注：");
        String note = clean(sc.nextLine());
        Record r = ledger.add(date, income, category, amount, note);
        System.out.println("已记录，编号 " + r.getId());
    }

    /** 去掉逗号和首尾空格，避免破坏 CSV 格式 */
    private static String clean(String s) {
        return s.replace(",", " ").trim();
    }

    private static LocalDate readDate(Scanner sc) {
        while (true) {
            System.out.print("日期（yyyy-MM-dd，直接回车=今天）：");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) return LocalDate.now();
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("日期格式不正确。");
            }
        }
    }

    private static double readAmount(Scanner sc) {
        while (true) {
            System.out.print("金额：");
            try {
                double v = Double.parseDouble(sc.nextLine().trim());
                if (v > 0) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("请输入大于 0 的数字。");
        }
    }

    private static void printList(List<Record> list) {
        if (list.isEmpty()) {
            System.out.println("暂无记录。");
            return;
        }
        System.out.println(HEADER);
        for (Record r : list) System.out.println(r);
    }

    private static void monthSummary(Ledger ledger, Scanner sc) {
        System.out.print("请输入月份（yyyy-MM）：");
        String month = sc.nextLine().trim();
        List<Record> list = ledger.byMonth(month);
        if (list.isEmpty()) {
            System.out.println("该月没有记录。");
            return;
        }
        double in = ledger.totalIncome(list);
        double out = ledger.totalExpense(list);
        System.out.printf("%s 收入 %.2f，支出 %.2f，结余 %.2f%n", month, in, out, in - out);
        for (Map.Entry<String, Double> e : ledger.expenseByCategory(list).entrySet()) {
            System.out.printf("  %-6s %9.2f (%.1f%%)%n", e.getKey(), e.getValue(), out == 0 ? 0 : e.getValue() / out * 100);
        }
    }
}
