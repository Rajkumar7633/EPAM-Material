package org.example.StaticInitializer;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CountryCodeMap {
    public static final Map<String, String> CODES;

    static {
        Map<String, String> map = new HashMap<>();
        map.put("IN", "India");
        map.put("US", "United States");
        map.put("UK", "United Kingdom");
        CODES = Collections.unmodifiableMap(map);
        System.out.println("Loaded: " + CODES.size() + " country codes");
        System.out.println("Second static block run ");
    }

    public static void main(String[] args) {
        // Trigger class loading and show initialized content.
        System.out.println(CODES);
    }
}
