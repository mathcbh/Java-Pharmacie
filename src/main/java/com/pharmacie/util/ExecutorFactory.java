package com.pharmacie.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Factory pour la création d'ExecutorService avec des threads daemon.
 * Les threads daemon sont automatiquement arrêtés à la fermeture de l'application.
 */
public class ExecutorFactory {

    /**
     * Crée un ExecutorService avec un pool de threads daemon.
     *
     * @param poolSize le nombre de threads dans le pool
     * @return un ExecutorService configuré avec des threads daemon
     */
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
