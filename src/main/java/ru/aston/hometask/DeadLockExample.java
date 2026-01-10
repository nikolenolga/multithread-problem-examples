package ru.aston.hometask;

public class DeadLockExample {
    public static void main(String[] args) {
        System.out.println("Example of Deadlock");
        Resource resourceA = new Resource("Resource A");
        Resource resourceB = new Resource("Resource B");
        Thread firstThread = new ResourceRequiringThread("First thread", resourceA, resourceB);
        Thread secondThread = new ResourceRequiringThread("Second thread", resourceB, resourceA);

        firstThread.start();
        secondThread.start();
    }

    private static class ResourceRequiringThread extends Thread {
        private final Resource resourceA;
        private final Resource resourceB;

        public ResourceRequiringThread(String name, Resource resourceA, Resource resourceB) {
            super(name);
            this.resourceA = resourceA;
            this.resourceB = resourceB;
        }

        @Override
        public void run() {
            synchronized (resourceA) {
                System.out.printf("%s captured the resource %s%n", getName(), resourceA.name());
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                synchronized (resourceB) {
                    System.out.printf("%s captured the resource %s%n", getName(), resourceB.name());
                }
            }
            System.out.printf("%s finished %n", getName());
        }
    }

    private record Resource(String name) {
    }
}
