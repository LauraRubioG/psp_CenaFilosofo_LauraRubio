# El Problema de la Cena de los Filósofos

Simulación multihilo en **Java** del problema clásico de sincronización de procesos (*Dining Philosophers Problem*), desarrollada para el módulo de **Programación de Servicios y Procesos (PSP)** (2.º DAM — MEDAC).

---

## Descripción

Cinco filósofos están sentados alrededor de una mesa circular alternando entre **pensar** y **comer**. Entre cada par de platos adyacentes hay un único palillo (cinco en total), y para poder comer cada filósofo necesita disponer simultáneamente de dos palillos: el de su izquierda y el de su derecha.

El proyecto implementa una solución concurrente utilizando `java.util.concurrent.Semaphore` que garantiza:
* **Exclusión mutua:** Ningún palillo puede ser utilizado por dos filósofos al mismo tiempo.
* **Ausencia de interbloqueo (*Deadlock*):** Ningún ciclo de espera circular bloquea la ejecución.
* **Ausencia de inanición (*Starvation*):** Todos los filósofos acceden a los recursos y completan sus rondas de comida de manera equitativa.

---

## Estructura del Proyecto

```text
src/
└── com/
    └── medac/
        └── filosofos/
            ├── Principal.java   # Inicializa semáforos, crea y lanza los 5 hilos y espera su cierre
            └── Filosofo.java    # Implementa Runnable con el ciclo pensar/comer de cada filósofo
```

---

## Decisiones Técnicas de Sincronización

* **Semáforos binarios justos (`new Semaphore(1, true)`):** Cada palillo se modela como un semáforo con 1 permiso y política FIFO (`fair = true`), asegurando que los hilos en espera obtengan el recurso por estricto orden de llegada para evitar la inanición.
* **Jerarquía de recursos (`Math.min` / `Math.max`):** Para romper la espera circular y evitar el interbloqueo, cada filósofo adquiere siempre primero el palillo de menor índice y después el de mayor índice.
* **Liberación garantizada (`try / finally`):** Cada llamada a `acquire()` está emparejada con su correspondiente `release()` dentro de bloques `finally` anidados, evitando fugas de permisos ante cualquier interrupción.
* **Salida por consola sincronizada:** Se emplea un objeto monitor (`cerrojoConsola`) dentro de un bloque `synchronized` para evitar que las trazas de los distintos hilos se mezclen en pantalla.

---

## Ejecución

### Requisitos
* JDK 17 o superior.

### Desde terminal
```bash
# Compilar
javac -d out src/com/medac/filosofos/*.java

# Ejecutar
java -cp out com.medac.filosofos.Principal
```

---

## Ejemplo de Salida

```text
=== INICIO DE LA CENA DE LOS FILOSOFOS ===
Filosofo 1 esta pensando...
Filosofo 2 esta pensando...
Filosofo 3 esta pensando...
Filosofo 4 esta pensando...
Filosofo 5 esta pensando...
Filosofo 4 esta hambriento
Filosofo 4 esta comiendo (palillos 4 y 5)
Filosofo 1 esta hambriento
Filosofo 1 esta comiendo (palillos 1 y 2)
...
Filosofo 1 ha terminado de cenar (3 platos).
Filosofo 4 ha terminado de cenar (3 platos).
Filosofo 2 ha terminado de cenar (3 platos).
Filosofo 5 ha terminado de cenar (3 platos).
Filosofo 3 ha terminado de cenar (3 platos).
=== TODOS LOS FILOSOFOS HAN TERMINADO SIN INTERBLOQUEO ===
```

---

## Autora

* **Laura Rubio Gallardo** — 2.º Desarrollo de Aplicaciones Multiplataforma (MEDAC)