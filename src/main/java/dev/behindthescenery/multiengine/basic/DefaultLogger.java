package dev.behindthescenery.multiengine.basic;

import dev.behindthescenery.multiengine.EngineLogger;

public class DefaultLogger implements EngineLogger {
    @Override
    public void info(String message) {
        System.out.println(message);
    }

    @Override
    public void info(String message, Object... args) {
        System.out.printf((message) + "%n", args);
    }

    @Override
    public void info(String message, Throwable throwable) {
        System.out.printf((message) + "%n", throwable);
    }

    @Override
    public void error(String message) {
        info("[ERROR]: " +message);
    }

    @Override
    public void error(String message, Object... args) {
        info("[ERROR]: " +message, args);
    }

    @Override
    public void error(String message, Throwable throwable) {
        info("[ERROR]: " +message, throwable);
    }

    @Override
    public void warn(String message) {
        info("[WARN]: " + message);
    }

    @Override
    public void warn(String message, Object... args) {
        info("[WARN]: " +message, args);
    }

    @Override
    public void warn(String message, Throwable throwable) {
        info("[WARN]: " +message, throwable);
    }

    @Override
    public void debug(String message) {
        info("[DEBUG]: " +message);
    }

    @Override
    public void debug(String message, Object... args) {
        info("[DEBUG]: " +message, args);
    }

    @Override
    public void debug(String message, Throwable throwable) {
        info("[DEBUG]: " +message, throwable);
    }
}
