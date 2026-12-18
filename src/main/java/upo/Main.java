package upo;
import java.io.IOException;
import static upo.CsvUtils.*;

public class Main {

    public static final int MAP_SIZE = 4; // tamaños validos: 2, 3, 4
    public static final int NUM_CAMERAS = 4; // cantidad de camaras validas: 2, 3, 4
    public static final int M = 15; // cualquier numero entero no negativo es válido aqui
    public static final int JVM_WARMUP_ITERATIONS = 3; // en principio 3 tal y como se pide, pero puedes cambiarlo a cualquier entero no negativo

    public static void main(String[] args) {

        // para facilitar el manejo del acceso a los archivos .csv, usaremos el tamaño como parte del nombre
        // es decir, si un mapa tiene tamaño 4, su nombre sera mapa4.csv, aunque sea el tercer mapa en la lista
        String mapFile = "datos/mapa" + MAP_SIZE + ".csv";
        String camerasFile = "datos/camaras" + NUM_CAMERAS + ".csv";
        String foodFile = "datos/alimento.csv";

        int[][] map;
        try {
            map = readCSV(mapFile);
            validateMap(map);
        } catch (Exception e){
            System.out.println("Error al cargar el mapa (" + mapFile + "): " + e.getMessage());
            return;
        }

        System.out.println("Cargado mapa de tamaño: " + map.length + "x" + map[0].length);
        printMatrix(map);
        System.out.println("--------");

        int[][] cameras;
        try {
            cameras = readCSV(camerasFile);
            validateCameras(cameras);
        } catch (Exception e){
            System.out.println("Error al cargar el mapa (" + camerasFile + "): " + e.getMessage());
            return;
        }

        System.out.println("Camaras cargadas: " + cameras.length);
        printCameras(cameras);
        System.out.println("-------");

        // la comida, aunque sea una coordenada con x e y, tambien se guardara como una matriz para poder reusar leerCSV
        int[][] food;
        try {
            food = readCSV(foodFile);
            validateFood(food);
        } catch (Exception e){
            System.out.println("Error al cargar el mapa (" + foodFile + "): " + e.getMessage());
            return;
        }

        System.out.println("Alimento cargado correctamente");
        printFood(food);
        System.out.println("--------");

        warmup();

        // Medir tiempo del problema 1 en milisegundos
        long start_masterRoute = System.nanoTime();
        solveMasterRoute(map, cameras, food);
        long end_masterRoute = System.nanoTime();
        double time_masterRoute = (end_masterRoute - start_masterRoute) / 1_000_000.0;

        // Medir tiempo del problema 2 en milisegundos
        long start_guardedCorridors = System.nanoTime();
        solveGuardedCorridors(map, cameras, food);
        long end_guardedCorridors = System.nanoTime();
        double time_guardedCorridors = (end_guardedCorridors - start_guardedCorridors) / 1_000_000.0;

        // Medir tiempo del problema 3 en milisegundos
        long start_supremeColony = System.nanoTime();
        solveSupremeColony(map, M);
        long end_supremeColony = System.nanoTime();
        double time_supremeColony = (end_supremeColony - start_supremeColony) / 1_000_000.0;

        // Medir tiempo del problema 4 en milisegundos
        long start_queenTour = System.nanoTime();
        solveQueenTour(cameras);
        long end_queenTour = System.nanoTime();
        double time_queenTour = (end_queenTour - start_queenTour) / 1_000_000.0;

        try {
            exportComparison("datos/comparacion.csv", MAP_SIZE, NUM_CAMERAS, M, "Problema 1", "Base", time_masterRoute);
            exportComparison("datos/comparacion.csv", MAP_SIZE, NUM_CAMERAS, M, "Problema 2", "Base", time_guardedCorridors);
            exportComparison("datos/comparacion.csv", MAP_SIZE, NUM_CAMERAS, M, "Problema 3", "Base", time_supremeColony);
            exportComparison("datos/comparacion.csv", MAP_SIZE, NUM_CAMERAS, M, "Problema 4", "Base", time_queenTour);
            System.out.println("Resultados exportados correctamente a datos/comparacion.csv");
        } catch (IOException e) {
            System.out.println("Error al exportar el CSV: " + e.getMessage());
        }
    }

    // Problema 1: ruta simple de coste minimo desde (0,0) hasta (N-1,N-1)
    public static int solveMasterRoute(int[][] map, int[][] cameras, int[][] food) {
        return 0;
    }

    // Problema 2: interseccion de celdas en todas las rutas simples de coste minimo
    public static int solveGuardedCorridors(int[][] map, int[][] cameras, int[][] food) {
        return 0;
    }

    // Problema 3: subconjunto de celdas cuya suma de intensidades sea igual a targetSum (M)
    public static int solveSupremeColony(int[][] map, int targetSum) {
        return 0;
    }

    // Problema 4: ciclo de coste minimo (distancia Manhattan) visitando todas las camaras
    public static int solveQueenTour(int[][] cameras) {
        return 0;
    }

    // region Validaciones y utilidades
    // comprobamos que el mapa sea cuadrado y tenga el tamano esperado
    public static void validateMap(int[][] map) {
        // primero, que el mapa no este vacio (que no venga como null, o sin filas)
        if (map == null || map.length == 0) {
            throw new IllegalArgumentException("El mapa esta vacio");
        }

        if (map.length != MAP_SIZE) {
            throw new IllegalArgumentException("El mapa tiene " + map.length + " filas y se esperaban " + MAP_SIZE);
        }

        for (int i = 0; i < map.length; i++) {
            if (map[i] == null || map[i].length != MAP_SIZE) {
                throw new IllegalArgumentException("La fila " + i + " no tiene " + MAP_SIZE + " columnas");
            }

            for (int j = 0; j < map[i].length; j++) {

                if (map[i][j] < 0) {
                    throw new IllegalArgumentException("Valor negativo en (" + i + "," + j + ")");
                }
            }
        }
    }

    // Comprueba que haya las camaras esperadas, dentro del mapa y sin repetir
    public static void validateCameras(int[][] cameras) {
        if (cameras == null || cameras.length != NUM_CAMERAS) {
            throw new IllegalArgumentException("Numero de camaras incorrecto");
        }
        for (int i = 0; i < cameras.length; i++) {
            if (cameras[i] == null || cameras[i].length != 2) {
                throw new IllegalArgumentException("Cada camara debe tener 2 valores (fila, columna)");
            }
            int row = cameras[i][0];
            int col = cameras[i][1];
            if (row < 0 || col < 0 || row >= MAP_SIZE || col >= MAP_SIZE) {
                throw new IllegalArgumentException("Camara fuera del mapa en (" + row + "," + col + ")");
            }
            for (int j = 0; j < i; j++) {
                if (cameras[j][0] == row && cameras[j][1] == col) {
                    throw new IllegalArgumentException("Camara duplicada en (" + row + "," + col + ")");
                }
            }
        }
    }

    // comprobar que el alimento tenga formato valido y caiga dentro del mapa, food es la coordenada donde esta la comida
    public static void validateFood(int[][] food) {
        if (food == null || food.length != 1) {
            throw new IllegalArgumentException("El archivo de alimento debe tener 1 fila");
        }

        if (food[0] == null || food[0].length != 2) {
            throw new IllegalArgumentException("El alimento debe tener fila y columna");
        }

        int row = food[0][0];
        int col = food[0][1];
        if (row < 0 || col < 0 || row >= MAP_SIZE || col >= MAP_SIZE) {
            throw new IllegalArgumentException("Alimento fuera del mapa en (" + row + "," + col + ")");
        }
    }

    // funcion para el warmup del JVM
    public static void warmup(){
        // variable que usaremos para hacer una operacion cualquiera en los bucles
        int suma = 0;

        for(int i = 0; i < JVM_WARMUP_ITERATIONS; i++){
            suma++;
        }

        System.out.println("Cantidad de operaciones de warmup: " + suma);
    }

    // imprimir la posicion de la comida
    public static void printFood(int[][] food) {
        // Comprobamos que exista al menos una fila con fila y columna
        if (food == null || food.length == 0 || food[0].length < 2) {
            return;
        }
        System.out.println("Alimento: (" + food[0][0] + "," + food[0][1] + ")");
    }

    // imprimir las coordenadas (fila y columna) de cada camara
    public static void printCameras(int[][] cameras) {
        if (cameras == null) {
            return;
        }

        for (int i = 0; i < cameras.length; i++) {
            System.out.println("Camara " + (i + 1) + ": (" + cameras[i][0] + ", " + cameras[i][1] + ")");
        }
    }

    public static void printMatrix(int[][] matrix) {
        if (matrix == null) {
            return;
        }
        for (int row = 0; row < matrix.length; row++) {
            System.out.print("{");
            for (int col = 0; col < matrix[row].length; col++) {
                System.out.print(matrix[row][col]);
                if (col < matrix[row].length - 1) {
                    System.out.print(",");
                }
            }
            System.out.println("}");
        }
    }

    // endregion
}