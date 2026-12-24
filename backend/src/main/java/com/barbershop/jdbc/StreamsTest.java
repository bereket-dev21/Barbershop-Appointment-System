package com.barbershop.jdbc;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class StreamsTest {

    public static void main(String[] args) {

        List<String> appointments = Arrays.asList(
                "Abebe - Haircut - 09:00",
                "Kebede - Beard Trim - 10:00",
                "Dawit - Haircut - 11:00",
                "Mekdes - Facial Care - 13:00",
                "Sara - Haircut - 14:00"
        );

        System.out.println("ALL APPOINTMENTS:");

        appointments.forEach(System.out::println);

        System.out.println("\nHAIRCUT APPOINTMENTS:");

        List<String> haircuts = appointments.stream()
                .filter(a -> a.contains("Haircut"))
                .collect(Collectors.toList());

        haircuts.forEach(System.out::println);

        System.out.println("\nSORTED APPOINTMENTS:");

        appointments.stream()
                .sorted()
                .forEach(System.out::println);

        System.out.println("\nTOTAL APPOINTMENTS:");

        long total = appointments.stream().count();

        System.out.println("Total: " + total);
    }
}