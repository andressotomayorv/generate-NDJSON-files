package org.bbva.com;

import org.bbva.com.execute.FileProcessingService;
import org.bbva.com.read.ValidationRead;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.AtomicReferenceArray;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static void main(String[] args) {

//        List<String> countries = Arrays.asList("US","MEXICO","RUSIA","ALEMANIA","BELGICA","FRANCIA","ESPAÑA","ITALIA","HAITI","MALASIA","CHINA");
//        AtomicReferenceArray<String> addCountries = new AtomicReferenceArray<>(countries.size());
//        final ExecutorService executor = Executors.newFixedThreadPool(5);
//        final AtomicInteger counter = new AtomicInteger();
//
//        countries.forEach(value -> {
//            CompletableFuture.supplyAsync(() -> value.toLowerCase(), executor).thenAcceptAsync( value2-> {
//                System.out.println(value2);
//                counter.incrementAndGet();
//
//                System.out.println(counter.get());
//            });
//        });
//        executor.shutdown();

        FileProcessingService execute = new FileProcessingService();
        execute.executeProcess(args);

    }
}