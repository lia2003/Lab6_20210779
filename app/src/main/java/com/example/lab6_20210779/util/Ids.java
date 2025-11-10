package com.example.lab6_20210779.util;

import java.util.Locale;
import java.util.Random;

public class Ids {
    public static String random5() {
        int n = new Random().nextInt(100000);
        return String.format(Locale.US, "%05d", n);
    }
}
