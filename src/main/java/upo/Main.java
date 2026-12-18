package upo;
import java.io.IOException;
import static upo.CsvUtils.*;

public class Main {
    public static final boolean DEBUG = false; // para activar comentarios en la ejecucion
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

    // region Problema 1: ruta simple de coste minimo desde (0,0) hasta (N-1,N-1)
    public static int solveMasterRoute(int[][] map, int[][] cameras, int[][] food) {
        return 0;
    }

    // endregion

    // region Problema 2: interseccion de celdas en todas las rutas simples de coste minimo
    public static int solveGuardedCorridors(int[][] map, int[][] cameras, int[][] food) {
        return 0;
    }
    // endregion

    //  region Problema 3: subconjunto de celdas cuya suma de intensidades sea igual a targetSum (M)

    /**
     * Metodo que resuelve el problema 3, buscando un subconjunto de celdas que sumen exactamente targetSum (M)
     * Metodo que devuelve todas las soluciones que encuentra
     * @param map
     * @param targetSum
     * @return lista enlazada de soluciones, cada una con una lista enlazada de coordenadas (fila, columna) de las celdas seleccionadas, o un array vacio si no hay solución
     */
    public static SolutionLinkedList solveSupremeColony(int[][] map, int targetSum) {
        SolutionLinkedList emptySol = new SolutionLinkedList();

        if (targetSum < 0) {
            throw new IllegalArgumentException("Error en problema 3: No se admiten sumas negativas");
        }

        if (targetSum == 0) {
            return emptySol;
        }

        int numOfRows = map.length;
        int numOfCols = map[0].length;

        if (DEBUG) System.out.println("-- Problema 3");
        SolutionLinkedList resultList = new SolutionLinkedList();
        supremeColonyBackTracking(map, resultList, 0, targetSum, 0);

        boolean found = resultList.getPrev() != null;

        if (!found) {
            System.out.println("Problema 3: No se ha encontrado ninguna solución para la suma de " + targetSum + " y un array de tamaño " + numOfRows + "x" + numOfCols);
        }

        if (DEBUG) {
            SolutionLinkedList resultListTemp = resultList.getPrev(); // saltar la solucion vacia inicial
            System.out.println("Solución encontrada:");
            int solI = 1;
            while (resultListTemp != null) {
                int sum = 0;

                CoordinatesLinkedList current = resultListTemp.getCoords();

                while (current != null) {
                    int[] coords = current.getCoordinates();
                    int value = map[coords[0]][coords[1]];
                    sum += value;
                    System.out.println("(" + coords[0] + ", " + coords[1] + ") con valor " + value);
                    current = current.getPrev();
                }
                System.out.println("Solucion " + solI + " con suma total: " + sum);
                resultListTemp = resultListTemp.getPrev();
                solI++;
            }
        }

        return emptySol;
    }

    public static void supremeColonyBackTracking(int[][] map, SolutionLinkedList solution, int currSum, int targetSum, int k) {
        if (currSum == targetSum) {
            if (DEBUG) System.out.println("Encontrado!");
            solution.setThisAsPrevSolution();
            return;
        } else if (currSum > targetSum) {
            if (DEBUG)  System.out.println("Se pasa en " + (currSum - targetSum) + " :(");
            return;
        }

        int numOfRows = map.length;
        int numOfCols = map[0].length;

        int row = k / numOfRows;
        int col = k % numOfCols;

        // Ha llegado al final sin encontrar nada
        if (row >= map.length) {
            if (DEBUG) System.out.println("Llegamos al final... ");
            return;
        }

        if (DEBUG) System.out.println("k=" + k + " Sum=" + currSum);
        CoordinatesLinkedList tempSolution = solution.getCoords();


        // Si su valor es 0, no cogerlo
        if (map[row][col] > 0) {
            // Caso de cogerlo
            if (DEBUG) System.out.println("\t cojo " + map[row][col] + " en (" + row + ", " + col + ")");
            solution.pushCoordinates(row, col);
            supremeColonyBackTracking(map, solution, currSum + map[row][col], targetSum, k + 1);
        }

        // En caso de no encontrarlo, deshacer acciones
        if (DEBUG) System.out.println("Volviendo atras desde " + k);
        solution.setCoords(tempSolution);

        // Caso de no cogerlo
        if (DEBUG) System.out.println("\t no cojo " + map[row][col] + " en (" + row + ", " + col + ")");
        supremeColonyBackTracking(map, solution, currSum, targetSum, k+1);
    }

    /**
     * Metodo que resuelve el problema 3, buscando un subconjunto de celdas que sumen exactamente targetSum (M)
     * Metodo que devuelve la primera solución que encuentra
     *
     * @param map
     * @param targetSum no puede ser negativo, si es 0 devuelve un array vacio
     * @return lista enlazada de coordenadas (fila, columna) de las celdas seleccionadas, o un array vacio si no hay solución
     */
    public static CoordinatesLinkedList solveSupremeColonyFirstSol(int[][] map, int targetSum) {
        CoordinatesLinkedList emptySol = new CoordinatesLinkedList();

        if (targetSum < 0) {
            throw new IllegalArgumentException("Error en problema 3: No se admiten sumas negativas");
        }

        if (targetSum == 0) {
            return emptySol;
        }

        int numOfRows = map.length;
        int numOfCols = map[0].length;


        if (DEBUG) System.out.println("-- Problema 3");
        CoordinatesLinkedList resultList = new CoordinatesLinkedList();
        boolean found = supremeColonyBackTrackingFirstSol(map, resultList, 0, targetSum, 0);

        if (!found) {
            System.out.println("Problema 3: No se ha encontrado una solución para la suma de " + targetSum + " y un array de tamaño " + numOfRows+"x"+numOfCols);
            return emptySol;
        }

        if (DEBUG) {
            int sum = 0;
            System.out.println("Solución encontrada:");
            CoordinatesLinkedList current = resultList;
            while (current != null) {
                int value = map[current.getCoordinates()[0]][current.getCoordinates()[1]];
                sum += value;
                int[] coords = current.getCoordinates();
                System.out.println("(" + coords[0] + ", " + coords[1] + ") con valor " + value);
                current = current.getNext();
            }
            System.out.println("Suma total: " + sum);
        }

        return resultList;
    }

    /**
     * Metodo recursivo que hace la busqueda del subconjunto de suma
     *
     * @param map
     * @param solution Lista enlazada de coordenadas que forman la solucion
     * @param currSum
     * @param targetSum
     * @param k Nivel en el que nos encontramos, su cálculo sería fila*numElemFila + numCol, va subiendo de 1 en 1
     * @return boolean si lo ha encontrado
     */
    public static boolean supremeColonyBackTrackingFirstSol(int[][] map, CoordinatesLinkedList solution, int currSum, int targetSum, int k) {
        if (currSum == targetSum) {
            if (DEBUG) System.out.println("Encontrado!");
            return true;
        } else if (currSum > targetSum) {
            if (DEBUG)  System.out.println("Se pasa en " + (currSum - targetSum) + " :(");
            return false;
        }

        int numOfRows = map.length;
        int numOfCols = map[0].length;

        int row = k / numOfRows;
        int col = k % numOfCols;

        // Ha llegado al final sin encontrar nada
        if (row >= map.length) {
            if (DEBUG) System.out.println("Llegamos al final... ");
            return false;
        }

        if (DEBUG) System.out.println("k=" + k + " Sum=" + currSum);
        boolean found;
        CoordinatesLinkedList tempSolution = solution;

        // Si su valor es 0, no cogerlo
        if (map[row][col] > 0) {
            // Caso de cogerlo
            if (DEBUG) System.out.println("\t cojo " + map[row][col] + " en (" + row + ", " + col + ")");
            solution.setNextFromCoordinates(row, col);
            solution = solution.getNextOrThis();
            found = supremeColonyBackTrackingFirstSol(map, solution, currSum + map[row][col], targetSum, k + 1);

            if (found) {
                return true;
            }
        }

        // En caso de no encontrarlo, deshacer acciones
        if (DEBUG) System.out.println("Volviendo atras desde " + k);
        solution = tempSolution;

        // Caso de no cogerlo
        if (DEBUG) System.out.println("\t no cojo " + map[row][col] + " en (" + row + ", " + col + ")");
        found = supremeColonyBackTrackingFirstSol(map, solution, currSum, targetSum, k+1);

        return found;
    }

    // endregion

    // region Problema 4: ciclo de coste minimo (distancia Manhattan) visitando todas las camaras
    public static int solveQueenTour(int[][] cameras) {
        return 0;
    }
    // endregion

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