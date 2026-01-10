package ru.aston.hometask;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class AlternatingThreadsExample {
    private static final Lock lock = new ReentrantLock();
    private static final Condition condition = lock.newCondition();
    private static boolean hasFirstThreadPrinted = false;
    private static boolean toContinuePrinting = true;

    public static void main(String[] args) {
        ScheduledExecutorServiceExample();
        ReentrantLockWithConditionExample();
    }

    public static void ScheduledExecutorServiceExample() {
        System.out.println("Example of alternating printing threads with ScheduledExecutorService");
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> System.out.println("1"),
                0, 2, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(() -> System.out.println("2"),
                1, 2, TimeUnit.SECONDS);
        try {
            if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdown();
        }
    }

    public static void ReentrantLockWithConditionExample() {
        System.out.println("Example of alternating printing threads with ReentrantLock and Condition");

        Thread printingOneThread = new Thread(() -> {
            while (toContinuePrinting) {
                lock.lock();
                try {
                    while (hasFirstThreadPrinted) {
                        condition.await();
                    }
                    System.out.println("1");
                    Thread.sleep(1000);
                    hasFirstThreadPrinted = true;
                    condition.signal();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } finally {
                    lock.unlock();
                }
            }
        });

        Thread printingTwoThread = new Thread(() -> {
            while (toContinuePrinting) {
                lock.lock();
                try {
                    while (!hasFirstThreadPrinted) {
                        condition.await();
                    }
                    System.out.println("2");
                    Thread.sleep(1000);
                    hasFirstThreadPrinted = false;
                    condition.signal();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } finally {
                    lock.unlock();
                }
            }
        });

        printingOneThread.start();
        printingTwoThread.start();

        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        toContinuePrinting = false;
    }
}
