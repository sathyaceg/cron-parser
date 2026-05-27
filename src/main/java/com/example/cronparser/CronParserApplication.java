package com.example.cronparser;

import java.util.Scanner;

public class CronParserApplication {
    public static void main(String[] args) {
        CronExpressionParser parser = new CronExpressionParser(new CronFieldParser());
        CronFormatPrinter printer = new CronFormatPrinter();

        String expression = args.length > 0 ? String.join(" ", args) : readFromStdin();

        try {
            CronExpression parsed = parser.parse(expression);
            System.out.print(printer.format(parsed));
        } catch (InvalidCronExpressionException ex) {
            System.err.println("Invalid cron expression: " + ex.getMessage());
            System.exit(1);
        }
    }

    private static String readFromStdin() {
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine();
    }
}
