package ru.aston.hometask;

import java.util.concurrent.locks.ReentrantLock;

public class LiveLockExample {
    private static final ReentrantLock lockOne = new ReentrantLock(true);
    private static final ReentrantLock lockTwo = new ReentrantLock(true);

    public static void main(String[] args) {
        Thread firstThread = new Thread(() -> {
            boolean isOperationDone = false;
            while (!isOperationDone) {
                try {
                    if (lockOne.tryLock()) {
                        System.out.println("First thread locked first lock, trying to lock second lock.");
                    }
                    Thread.sleep(1000);
                    if (lockTwo.tryLock()) {
                        System.out.println("First thread locked second lock.");
                    } else {
                        System.out.println("First thread can not lock second lock.");
                        lockOne.unlock();
                        continue;
                    }

                    System.out.println("First thread processed operation.");
                    isOperationDone = true;
                    lockOne.unlock();
                    lockTwo.unlock();
                } catch (InterruptedException e) {
                    throw new RuntimeException();
                }
            }
        });

        Thread secondThread = new Thread(() -> {
            boolean isOperationDone = false;
            while (!isOperationDone) {
                try {
                    if (lockTwo.tryLock()) {
                        System.out.println("Second thread locked second lock, trying to lock first lock.");
                    }
                    Thread.sleep(1000);
                    if (lockOne.tryLock()) {
                        System.out.println("Second thread locked first lock.");
                    } else {
                        System.out.println("Second thread can not lock first lock.");
                        lockTwo.unlock();
                        continue;
                    }

                    System.out.println("Second thread processed operation.");
                    lockTwo.unlock();
                    lockOne.unlock();
                    isOperationDone = true;
                } catch (InterruptedException e) {
                    throw new RuntimeException();
                }
            }
        });

        firstThread.start();
        secondThread.start();
    }

}
