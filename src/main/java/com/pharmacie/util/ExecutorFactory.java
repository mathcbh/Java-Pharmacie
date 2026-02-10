package com.pharmacie.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/** Crée des ExecutorService avec threads daemon (arrêtés automatiquement à la fermeture). */
public class ExecutorFactory {

    public static ExecutorService creerExecutor(int poolSize) {
        return Executors.newFixedThreadPool(poolSize, new ThreadFactory() {
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r);
                t.setDaemon(true);
                return t;
            }
        });
    }
}
