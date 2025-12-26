package org.example;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyExecutorService {
    public static ExecutorService executorService = Executors.newFixedThreadPool(20);
}
