package com.jansetu.util;

import java.util.Scanner;

public class ConsoleUtil {

    private static Scanner sc = new Scanner(System.in);
    public static String text(String p) {
        System.out.print(p);
        return sc.nextLine().trim();
    }

    public static int intInput(String p) {
        while (true) {
            try {
                return Integer.parseInt(text(p));
            }
            catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }
}
