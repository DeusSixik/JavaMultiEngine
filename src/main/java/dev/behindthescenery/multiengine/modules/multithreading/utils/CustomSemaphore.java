package dev.behindthescenery.multiengine.modules.multithreading.utils;

public class CustomSemaphore {

    protected Thread[] threads;

    public CustomSemaphore(int threads) {
        this.threads = new Thread[threads];
    }

    public boolean take() {
        for (int i = 0; i < this.threads.length; i++) {
            if(this.threads[i] == Thread.currentThread())
                return true;

            if(this.threads[i] == null) {
                this.threads[i] = Thread.currentThread();
                return true;
            }
        }

        return false;
    }

    public void takeWait() {
        while (!take()) {}
    }

    public boolean resolve() {
        for (int i = 0; i < this.threads.length; i++) {
            if(this.threads[i] == Thread.currentThread()) {
                this.threads[i] = null;
                return true;
            }
        }
        return false;
    }
}
