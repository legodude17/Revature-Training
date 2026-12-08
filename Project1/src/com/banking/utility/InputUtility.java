package com.banking.utility;

import java.math.BigDecimal;
import java.util.InputMismatchException;
import java.util.Scanner;

public class InputUtility {
    private Scanner sc;

    public InputUtility(Scanner sc) {
        this.sc = sc;
    }

    public void nextLine() {
        sc.nextLine();
    }

    public String nextLine(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String result = sc.nextLine();
            if (result.length() == 0) {
                System.out.println("Invalid input. This field is required and cannot be empty.");
                continue;
            }
            return result;
        }
    }

    public int nextInt(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            try {
                int result = sc.nextInt();
                return result;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter an integer.");
            } finally {
                nextLine();
            }
        }
    }

    public BigDecimal nextBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            try {
                double answer = sc.nextDouble();
                BigDecimal result = BigDecimal.valueOf(answer);
                if (result.stripTrailingZeros().scale() > 2) {
                    System.out.println("Invalid input. Please enter no more than 2 decimal places.");
                    continue;
                }
                return result;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
            } finally {
                nextLine();
            }
        }
    }

    public long nextLong(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            try {
                long result = sc.nextLong();
                return result;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            } finally {
                nextLine();
            }
        }
    }

    public boolean nextBoolean(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            try {
                boolean result = sc.nextBoolean();
                return result;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter 'true' or 'false'.");
            } finally {
                nextLine();
            }
        }
    }
}
