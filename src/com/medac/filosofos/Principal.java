package com.medac.filosofos;

import java.util.concurrent.Semaphore;

/**
 * Clase principal que configura la mesa circular, inicializa los recursos compartidos
 * (palillos modelados con semáforos justos) y coordina el arranque y espera ordenada
 * de los hilos correspondientes a cada filósofo.
 */
public class Principal {

    private static final int NUM_FILOSOFOS = 5;

    public static void main(String[] args) {
        // Array de 5 semáforos binarios, uno por cada palillo de la mesa.
        // Usamos el parámetro fair = true para garantizar equidad (cola FIFO) y prevenir la inanición:
        // ningún filósofo quedará esperando indefinidamente si otros hilos son más rápidos.
        Semaphore[] palillos = new Semaphore[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            palillos[i] = new Semaphore(1, true);
        }

        // Cerrojo compartido para sincronizar las salidas por consola y evitar que se mezclen líneas
        Object cerrojoConsola = new Object();

        // Array para guardar las referencias a los hilos y poder esperarlos con join()
        Thread[] hilosFilosofos = new Thread[NUM_FILOSOFOS];

        System.out.println("=== INICIO DE LA CENA DE LOS FILOSOFOS ===");

        // Creación y arranque de los 5 hilos
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            int idFilosofo = i + 1;
            int palilloIzquierdo = i;
            int palilloDerecho = (i + 1) % NUM_FILOSOFOS; // El filósofo 5 comparte el palillo 0 con el filósofo 1

            Runnable tareaFilosofo = new Filosofo(
                    idFilosofo,
                    palilloIzquierdo,
                    palilloDerecho,
                    palillos,
                    cerrojoConsola
            );

            // Nombramos explícitamente cada hilo para facilitar su identificación en depuración y volcados
            hilosFilosofos[i] = new Thread(tareaFilosofo, "Filosofo-" + idFilosofo);
            hilosFilosofos[i].start();
        }

        // Terminación ordenada: el hilo main espera a que todos los filósofos acaben su cena
        for (Thread hilo : hilosFilosofos) {
            try {
                hilo.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("El hilo principal fue interrumpido esperando a " + hilo.getName());
            }
        }

        System.out.println("=== TODOS LOS FILOSOFOS HAN TERMINADO SIN INTERBLOQUEO ===");
    }
}