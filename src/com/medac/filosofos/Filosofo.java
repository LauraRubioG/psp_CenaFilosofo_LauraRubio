package com.medac.filosofos;

import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Representa a cada filósofo de la mesa mediante la interfaz Runnable,
 * separando la tarea de quién la ejecuta.
 * Alterna entre pensar, estar hambriento y comer garantizando la exclusión mutua
 * mediante semáforos justos y evitando el interbloqueo mediante jerarquía de recursos.
 */
public class Filosofo implements Runnable {

    private final int id; // Identificador del filósofo (del 1 al 5)
    private final int indiceIzq; // Índice en el array del palillo izquierdo (0 a 4)
    private final int indiceDer; // Índice en el array del palillo derecho (0 a 4)
    private final Semaphore[] palillos; // Array compartido de semáforos (uno por palillo)
    private final Object cerrojoConsola; // Monitor para evitar que se mezclen las trazas por consola

    // Número de veces que come cada filósofo para que los hilos acaben solos de forma ordenada
    private static final int RONDAS_COMIDA = 3;

    public Filosofo(int id, int indiceIzq, int indiceDer, Semaphore[] palillos, Object cerrojoConsola) {
        this.id = id;
        this.indiceIzq = indiceIzq;
        this.indiceDer = indiceDer;
        this.palillos = palillos;
        this.cerrojoConsola = cerrojoConsola;
    }

    @Override
    public void run() {
        int comidasRealizadas = 0;

        try {
            // Bucle cooperativo: se detiene al completar las rondas o si recibe una interrupción
            while (comidasRealizadas < RONDAS_COMIDA && !Thread.currentThread().isInterrupted()) {
                pensar();
                comer();
                comidasRealizadas++;
            }
            imprimir("Filosofo " + id + " ha terminado de cenar (" + comidasRealizadas + " platos).");
        } catch (InterruptedException e) {
            // Restauramos la marca de interrupción al capturar InterruptedException
            Thread.currentThread().interrupt();
            imprimir("Filosofo " + id + " ha sido interrumpido.");
        }
    }

    /**
     * Simula el tiempo que el filósofo pasa pensando antes de intentar comer.
     */
    private void pensar() throws InterruptedException {
        imprimir("Filosofo " + id + " esta pensando");
        Thread.sleep(ThreadLocalRandom.current().nextInt(500, 1200));
    }

    /**
     * Gestiona la adquisición y liberación de los dos palillos necesarios para comer.
     *
     * Prevención de interbloqueo (ruptura de espera circular de Coffman):
     * Cada filósofo adquiere siempre primero el palillo de índice menor y después
     * el de índice mayor. Al imponer un orden global sobre los recursos, es imposible
     * que se forme un ciclo de espera entre los 5 hilos.
     */
    private void comer() throws InterruptedException {
        imprimir("Filosofo " + id + " esta hambriento");

        // Calculamos cuál de los dos palillos tiene el índice menor y cuál el mayor
        int primero = Math.min(indiceIzq, indiceDer);
        int segundo = Math.max(indiceIzq, indiceDer);

        // 1. Adquirimos el palillo de índice menor (si está ocupado, el hilo pasa a WAITING)
        palillos[primero].acquire();
        try {
            // 2. Adquirimos el palillo de índice mayor
            palillos[segundo].acquire();
            try {
                // Sección crítica: ambos palillos en exclusión mutua
                imprimir("Filosofo " + id + " esta comiendo (palillos "
                        + (indiceIzq + 1) + " y " + (indiceDer + 1) + ")");
                Thread.sleep(ThreadLocalRandom.current().nextInt(500, 1200));
            } finally {
                // Liberamos SIEMPRE el segundo palillo en el bloque finally
                palillos[segundo].release();
            }
        } finally {
            // Liberamos SIEMPRE el primer palillo en el bloque finally
            palillos[primero].release();
            imprimir("Filosofo " + id + " ha terminado de comer, palillos libres: "
                    + (indiceIzq + 1) + ", " + (indiceDer + 1));
        }
    }

    /**
     * Garantiza la exclusión mutua al escribir por la salida estándar.
     */
    private void imprimir(String mensaje) {
        synchronized (cerrojoConsola) {
            System.out.println(mensaje);
        }
    }
}