package com.banking.utility;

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
        System.out.print(prompt + ": ");
        return sc.nextLine();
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

    public double nextDouble(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            try {
                double result = sc.nextDouble();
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
