package upo;
import java.io.IOException;
import java.io.File;
import static upo.CsvUtils.*;

public class Main {
    public static final boolean PRINT_TIMES = true; // para imprimir los tiempos de ejecucion de cada problema
    public static final boolean RESULTS_DEBUG = false; // para imprimir los resultados de cada problema (DEJAR EN FALSE AL MEDIR TIEMPOS)
    public static final boolean USE_EMOJIS = true; // para imprimir los mapas con emojis en lugar de ASCII (DEJAR EN FALSE AL MEDIR TIEMPOS)
    public static final int[] MAP_SIZE = {2,3,4,5}; // tamaños validos: 2, 3, 4, 5
    public static final int M = 15; // cualquier numero entero no negativo es válido aqui
    public static final int JVM_WARMUP_ITERATIONS = 3; // en principio 3 tal y como se pide, pero puedes cambiarlo a cualquier entero no negativo

    public static final int timeout = 5; // tiempo limite en segundos para los metodos de backtracking, que experimentalmente se hagan sin poda

    // Variables para estadisticas de ejecucion en backtracking
    static int recursiveCalls = 0;
    static int prunedBranches = 0;

    public static void main(String[] args) {

        // borramos el archivo de comparacion si ya existia, para obtener resultados nuevos
        File comparisonFile = new File("datos/comparacion.csv");
        if (comparisonFile.exists()) {
            if (!comparisonFile.delete()) {
                System.out.println("Error al borrar el archivo de comparacion, se abortara la ejecucion");
                return;
            }
        }

        // para saber si se han exportado correctamente todos los csv
        boolean resCsv = true;

        for(int size : MAP_SIZE){
            // para facilitar el manejo del acceso a los archivos .csv, usaremos el tamaño como parte del nombre
            // es decir, si un mapa tiene tamaño 4, su nombre sera mapa4.csv, aunque sea el tercer mapa en la lista
            // por motivos de diseño, hemos decidido que el numero de camaras sera igual al tamaño del mapa
            if (PRINT_TIMES || RESULTS_DEBUG) System.out.println("\n---- Tamaño " + size + "x" + size);

            String mapFile = "datos/mapa" + size + ".csv";
            String camerasFile = "datos/camaras" + size + ".csv";
            String foodFile = "datos/alimento.csv";

            int[][] map;
            try {
                map = readCSV(mapFile);
                validateMap(map, size);
            } catch (Exception e){
                System.out.println("Error al cargar el mapa (" + mapFile + "): " + e.getMessage());
                return;
            }

            int[][] cameras;
            try {
                cameras = readCSV(camerasFile);
                validateCameras(cameras, size);
            } catch (Exception e){
                System.out.println("Error al cargar el mapa (" + camerasFile + "): " + e.getMessage());
                return;
            }

            // la comida, aunque sea una coordenada con x e y, tambien se guardara como una matriz para poder reusar leerCSV
            int[][] food;
            try {
                food = readCSV(foodFile);
                validateFood(food, size);
            } catch (Exception e){
                System.out.println("Error al cargar el mapa (" + foodFile + "): " + e.getMessage());
                return;
            }

            warmup();
            System.out.println("Warmup ejecutado con " + JVM_WARMUP_ITERATIONS + " iteraciones");

            // Medir tiempo del problema 1 en milisegundos (CON PODA)
            long start_masterRoute = System.nanoTime();
            solveMasterRoute(map, cameras, food, true);
            long end_masterRoute = System.nanoTime();
            double time_masterRoute = (end_masterRoute - start_masterRoute) / 1_000_000.0;
            if (PRINT_TIMES) System.out.println("Tiempo de ejecución del problema 1 (con poda): " + time_masterRoute + " ms");

            // Medir tiempo del problema 1 en milisegundos (SIN PODA)
            long start_masterRoute2 = System.nanoTime();
            solveMasterRoute(map, cameras, food, false);
            long end_masterRoute2 = System.nanoTime();
            double time_masterRoute2 = (end_masterRoute2 - start_masterRoute2) / 1_000_000.0;
            if (PRINT_TIMES) System.out.println("Tiempo de ejecución del problema 1 (sin poda): " + time_masterRoute2 + " ms");

            // Medir tiempo del problema 2 en milisegundos (CON PODA)
            long start_guardedCorridors = System.nanoTime();
            solveGuardedCorridors(map, cameras, food, true);
            long end_guardedCorridors = System.nanoTime();
            double time_guardedCorridors = (end_guardedCorridors - start_guardedCorridors) / 1_000_000.0;
            if (PRINT_TIMES) System.out.println("Tiempo de ejecución del problema 2 (con poda): " + time_guardedCorridors + " ms");

            // Medir tiempo del problema 2 en milisegundos (SIN PODA)
            long start_guardedCorridors2 = System.nanoTime();
            solveGuardedCorridors(map, cameras, food, false);
            long end_guardedCorridors2 = System.nanoTime();
            double time_guardedCorridors2 = (end_guardedCorridors2 - start_guardedCorridors2) / 1_000_000.0;
            if (PRINT_TIMES) System.out.println("Tiempo de ejecución del problema 2 (sin poda): " + time_guardedCorridors2 + " ms");

            // Medir tiempo del problema 3 en milisegundos (CON PODA)
            long start_supremeColony = System.nanoTime();
            solveSupremeColony(map, M, true);
            long end_supremeColony = System.nanoTime();
            double time_supremeColony = (end_supremeColony - start_supremeColony) / 1_000_000.0;
            if (PRINT_TIMES) System.out.println("Tiempo de ejecución del problema 3 (con poda): " + time_supremeColony + " ms");

            // Medir tiempo del problema 3 en milisegundos (SIN PODA)
            long start_supremeColony2 = System.nanoTime();
            solveSupremeColony(map, M, false);
            long end_supremeColony2 = System.nanoTime();
            double time_supremeColony2 = (end_supremeColony2 - start_supremeColony2) / 1_000_000.0;
            if (PRINT_TIMES) System.out.println("Tiempo de ejecución del problema 3 (sin poda): " + time_supremeColony2 + " ms");

            // Medir tiempo del problema 4 en milisegundos (CON PODA)
            long start_queenTour_backtrack = System.nanoTime();
            solveQueenTourBacktracking(cameras, true);
            long end_queenTour_backtrack = System.nanoTime();
            double time_queenTourBacktrack = (end_queenTour_backtrack - start_queenTour_backtrack) / 1_000_000.0;
            if (PRINT_TIMES) System.out.println("Tiempo de ejecución del problema 4 (con poda): " + time_queenTourBacktrack + " ms");

            // Medir tiempo del problema 4 en milisegundos (SIN PODA)
            long start_queenTour_backtrack2 = System.nanoTime();
            solveQueenTourBacktracking(cameras, false);
            long end_queenTour_backtrack2 = System.nanoTime();
            double time_queenTourBacktrack2 = (end_queenTour_backtrack2 - start_queenTour_backtrack2) / 1_000_000.0;
            if (PRINT_TIMES) System.out.println("Tiempo de ejecución del problema 4 (sin poda): " + time_queenTourBacktrack2 + " ms");

            // Medir tiempo del problema 4 en milisegundos (Voraz)
            long start_queenTour_greedy = System.nanoTime();
            solveQueenTourGreedy(cameras);
            long end_queenTour_greedy = System.nanoTime();
            double time_queenTourGreedy = (end_queenTour_greedy - start_queenTour_greedy) / 1_000_000.0;
            if (PRINT_TIMES) System.out.println("Tiempo de ejecución del problema 4 (Voraz): " + time_queenTourGreedy + " ms");


            try {
                exportComparison("datos/comparacion.csv", size, size, M, "Problema 1", "Backtracking_ConPoda", time_masterRoute);
                exportComparison("datos/comparacion.csv", size, size, M, "Problema 1", "Backtracking_SinPoda", time_masterRoute2);
                exportComparison("datos/comparacion.csv", size, size, M, "Problema 2", "Backtracking_ConPoda", time_guardedCorridors);
                exportComparison("datos/comparacion.csv", size, size, M, "Problema 2", "Backtracking_SinPoda", time_guardedCorridors2);
                exportComparison("datos/comparacion.csv", size, size, M, "Problema 3", "Backtracking_ConPoda", time_supremeColony);
                exportComparison("datos/comparacion.csv", size, size, M, "Problema 3", "Backtracking_SinPoda", time_supremeColony2);
                exportComparison("datos/comparacion.csv", size, size, M, "Problema 4", "Backtracking_ConPoda", time_queenTourBacktrack);
                exportComparison("datos/comparacion.csv", size, size, M, "Problema 4", "Backtracking_SinPoda", time_queenTourBacktrack2);
                exportComparison("datos/comparacion.csv", size, size, M, "Problema 4", "Voraz", time_queenTourGreedy);
            } catch (IOException e) {
                System.out.println("Error al exportar el CSV: " + e.getMessage());
                resCsv = false;
            }

        }

        if(resCsv){
            System.out.println("\n--> Resultados exportados correctamente a datos/comparacion.csv");
        }
    }

    // region Problema 1: ruta simple de coste minimo desde (0,0) hasta (N-1,N-1)
    public static int bestCostP1;
    public static boolean[][] bestPathP1;
    public static int[][] bestCoordsP1;
    public static int bestLengthP1;

    // Movimientos: abajo, derecha, arriba, izquierda
    public static final int[] DR = {1, 0, -1, 0};
    public static final int[] DC = {0, 1, 0, -1};

    public static long startTimeNanoP1;
    public static long timeLimitNanoP1;
    public static boolean timedOutP1;

    /**
     * Metodo para resolver el ejercicio 1. Este metodo es el que prepara la recursividad, y muestra el resultado
     * 
     * @param map el mapa de feromonas
     * @param cameras las coordenadas de donde se encuentran las camaras en el mapa
     * @param food las coordenadas de donde se encuentra la comida en el mapa
     * @param pruning para decidir si usamos poda o no
     */
    public static void solveMasterRoute(int[][] map, int[][] cameras, int[][] food, boolean pruning) {
        int n = map.length;
        bestCostP1 = Integer.MAX_VALUE;
        bestPathP1 = new boolean[n][n];
        bestCoordsP1 = new int[n * n][2];
        bestLengthP1 = 0;
        timedOutP1 = false;

        // Estadisticas backtracking
        recursiveCalls = 0;
        prunedBranches = 0;

        boolean[][] visited = new boolean[n][n];
        int[][] currentCoords = new int[n * n][2];

        // Empezamos en (0,0) incluyendo su intensidad
        visited[0][0] = true;
        currentCoords[0][0] = 0;
        currentCoords[0][1] = 0;
        startTimeNanoP1 = System.nanoTime();
        timeLimitNanoP1 = (long) timeout * 1_000_000_000;

        // true = con poda, false = sin poda
        backtrackMasterRoute(map, 0, 0, map[0][0], visited, currentCoords, 1, pruning);

        if (RESULTS_DEBUG) {
            if(timedOutP1){
                return;
            }
            System.out.println("\n-- Problema 1: La Ruta Maestra de Twilight --");
            System.out.print("Metodo usado: backtracking");
            if(pruning){
                System.out.println(" (con poda)");
            } else {
                System.out.println(" (sin poda)");
            }
            System.out.println("Llamadas recursivas: " + recursiveCalls);
            System.out.println("Ramas podadas: " + prunedBranches);
            System.out.println("Coste minimo encontrado: " + bestCostP1);
            System.out.print("Coordenadas: ");
            for (int i = 0; i < bestLengthP1; i++) {
                System.out.print("(" + bestCoordsP1[i][0] + "," + bestCoordsP1[i][1] + ")");
                if (i < bestLengthP1 - 1) System.out.print(" -> ");
            }
            System.out.println();
            printMapWithPath(n, bestPathP1, cameras, food, USE_EMOJIS);
        }

    }

    /** 
     * Metodo recursivo para encontrar un camino optimo
     * 
     * @param map el mapa de feromonas
     * @param row la fila actual, lo usamos para movernos por el mapa mediante recursividad
     * @param col la columna actual
     * @param currentCost coste actual, para poder comparar con el mejor
     * @param visited para saber que celdas estan ya visitadas
     * @param currentCoords coordenadas actuales
     * @param length longitud del camino
     * @param pruning valor booleano para saber si podamos o no
     */
    public static void backtrackMasterRoute(int[][] map, int row, int col, int currentCost, boolean[][] visited, int[][] currentCoords, int length, boolean pruning) {
        recursiveCalls++;
        if(timedOutP1){
            return;
        }
        if ((System.nanoTime() - startTimeNanoP1) >= timeLimitNanoP1) {
            timedOutP1 = true;
            if(pruning){
                System.out.println("El backtracking con poda ha tardado mucho, cancelando... ");
            } else {
                System.out.println("El backtracking sin poda ha tardado mucho, cancelando... ");
            }
            return;
        }

        int n = map.length;

        // Poda: si ya igualamos o superamos el mejor coste (y no hay valores negativos), cortamos
        // si pruning es false es que estamos experimentando sin poda, nunca se hara return y sera en esencia una busqueda por la fuerza bruta
        if (pruning && currentCost >= bestCostP1) {
            prunedBranches++;
            return;
        }

        // Caso base: llegamos al destino (N-1, N-1)
        if (row == n - 1 && col == n - 1) {
            if (currentCost < bestCostP1) {
                bestCostP1 = currentCost;
                bestLengthP1 = length;
                // Guardar copia de la mejor ruta
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        bestPathP1[i][j] = visited[i][j];
                    }
                }
                for (int i = 0; i < length; i++) {
                    bestCoordsP1[i][0] = currentCoords[i][0];
                    bestCoordsP1[i][1] = currentCoords[i][1];
                }
            }
            return;
        }

        // Probar los 4 movimientos posibles
        for (int d = 0; d < 4; d++) {
            int newRow = row + DR[d];
            int newCol = col + DC[d];

            if (newRow >= 0 && newRow < n && newCol >= 0 && newCol < n && !visited[newRow][newCol]) {
                visited[newRow][newCol] = true;
                currentCoords[length][0] = newRow;
                currentCoords[length][1] = newCol;

                backtrackMasterRoute(map, newRow, newCol, currentCost + map[newRow][newCol], visited, currentCoords, length + 1, pruning);

                // Deshacer el movimiento (backtrack)
                visited[newRow][newCol] = false;
            }
        }
    }
    // endregion

    // region Problema 2: interseccion de celdas en todas las rutas simples de coste minimo
    public static int bestCostP2;
    public static int optimalRoutesCountP2;
    public static boolean[][] intersectionP2;
    public static long visitedStatesP2;

    public static long startTimeNanoP2;
    public static long timeLimitNanoP2;
    public static boolean timedOutP2;

    /**
     * Metodo para resolver el ejercicio 2. Este metodo es el que prepara la recursividad, y muestra el resultado
     * 
     * @param map el mapa de feromonas
     * @param cameras las coordenadas de donde se encuentran las camaras en el mapa
     * @param food las coordenadas de donde se encuentra la comida en el mapa
     * @param pruning para decidir si usamos poda o no
     */
    public static void solveGuardedCorridors(int[][] map, int[][] cameras, int[][] food, boolean pruning) {
        int n = map.length;
        bestCostP2 = Integer.MAX_VALUE;
        optimalRoutesCountP2 = 0;
        intersectionP2 = new boolean[n][n];
        visitedStatesP2 = 0;
        timedOutP2 = false;

        // Estadisticas de backtracking
        recursiveCalls = 0;
        prunedBranches = 0;

        boolean[][] visited = new boolean[n][n];
        visited[0][0] = true;

        startTimeNanoP2 = System.nanoTime();
        timeLimitNanoP2 = (long) timeout * 1_000_000_000;

        // iniciar backtracking
        backtrackGuardedCorridors(map, 0, 0, map[0][0], visited, pruning);

        if (timedOutP2) {
            return;
        }

        if (RESULTS_DEBUG) {
            System.out.println("\n-- Problema 2: Los Corredores Vigilados por Anya --");
            System.out.print("Metodo usado: backtracking");
            if(pruning){
                System.out.println(" (con poda)");
            } else {
                System.out.println(" (sin poda)");
            }
            System.out.println("Llamadas recursivas: " + recursiveCalls);
            System.out.println("Ramas podadas: " + prunedBranches);
            System.out.println("Coste minimo encontrado: " + bestCostP2);
            System.out.println("Numero de rutas optimas encontradas (K): " + optimalRoutesCountP2);
            System.out.println("Estados explorados: " + visitedStatesP2);
            
            System.out.print("Celdas obligatorias (interseccion): ");
            boolean first = true;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (intersectionP2[i][j]) {
                        if (!first) System.out.print(", ");
                        System.out.print("(" + i + "," + j + ")");
                        first = false;
                    }
                }
            }
            System.out.println();

            // Reutilizamos tu metodo de visualizacion respetando I > F > * > C > A > .
            printMapWithPath(n, intersectionP2, cameras, food, USE_EMOJIS);
        }

    }

    /**
     * Metodo recursivo que encontrara todas las rutas optimas, y obtendra las celdas comunes entre ellas
     * 
     * @param map el mapa de feromonas
     * @param row la fila actual, lo usamos para movernos por el mapa mediante recursividad
     * @param col la columna actual
     * @param currentCost coste actual, para poder comparar con el mejor
     * @param visited para saber que celdas estan ya visitadas
     * @param pruning valor booleano para saber si podamos o no
     */
    public static void backtrackGuardedCorridors(int[][] map, int row, int col, int currentCost, boolean[][] visited, boolean pruning) {
        recursiveCalls++;
        if (timedOutP2) {
            return;
        }
        if ((System.nanoTime() - startTimeNanoP2) >= timeLimitNanoP2) {
            timedOutP2 = true;
            System.out.println("El backtracking del Problema 2 ha tardado mucho, cancelando...");
            return;
        }

        visitedStatesP2++;
        int n = map.length;

        // Poda: estrictamente mayor (>) porque queremos TODAS las rutas que igualen el coste minimo
        if (pruning && currentCost > bestCostP2) {
            prunedBranches++;
            return;
        }

        // Caso base: llegamos al destino (N-1, N-1)
        if (row == n - 1 && col == n - 1) {
            if (currentCost < bestCostP2) {
                // Nuevo minimo encontrado: reiniciamos contador e interseccion con esta ruta
                bestCostP2 = currentCost;
                optimalRoutesCountP2 = 1;
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        intersectionP2[i][j] = visited[i][j];
                    }
                }
            } else if (currentCost == bestCostP2) {
                // Empate en el coste minimo: acumulamos la interseccion (AND logico)
                optimalRoutesCountP2++;
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        intersectionP2[i][j] = intersectionP2[i][j] && visited[i][j];
                    }
                }
            }
            return;
        }

        // Probar los 4 movimientos posibles (DR y DC ya definidos en Main)
        for (int d = 0; d < 4; d++) {
            int newRow = row + DR[d];
            int newCol = col + DC[d];

            if (newRow >= 0 && newRow < n && newCol >= 0 && newCol < n && !visited[newRow][newCol]) {
                visited[newRow][newCol] = true;

                backtrackGuardedCorridors(map, newRow, newCol, currentCost + map[newRow][newCol], visited, pruning);

                // Deshacer el movimiento (backtrack)
                visited[newRow][newCol] = false;
            }
        }
    }
    // endregion

    //  region Problema 3: subconjunto de celdas cuya suma de intensidades sea igual a targetSum (M)
    /**
     * Metodo que resuelve el problema 3, buscando un subconjunto de celdas que sumen exactamente targetSum (M)
     * Metodo que devuelve todas las soluciones que encuentra
     *
     * @param map       Mapa ya validado
     * @param targetSum no puede ser negativo, si es 0 devuelve un array vacio
     * @param pruning   true para resolver con poda, false para resolver sin poda
     */
    public static void solveSupremeColony(int[][] map, int targetSum, boolean pruning) {
        if (targetSum < 0) {
            throw new IllegalArgumentException("Error en problema 3: No se admiten sumas negativas");
        }

        if (targetSum == 0) {
            return;
        }

        // Estadisticas de backtracking
        recursiveCalls = 0;
        prunedBranches = 0;

        int numOfColsAndRows = map[0].length;
        int mapSize = numOfColsAndRows * numOfColsAndRows;

        // 1 << n es una funcion que desplaza 1 bit n posiciones a la izquierda
        // 2^mapSize, el numero maximo de combinaciones posibles
        int numOfSolutions = 1 << mapSize;

        // Creo un array para la maxima cantidad de combinaciones posibles que permite map
        String[] result = new String[numOfSolutions];

        // Para llevar la cuenta de cuántas soluciones se han encontrado
        int[] resultIndex = new int[1];

        supremeColonyBackTracking(map, result, resultIndex, new int[numOfColsAndRows * numOfColsAndRows], 0, targetSum, 0, pruning);

        if (RESULTS_DEBUG) {
            System.out.println("\n-- Problema 3: La Colonia Suprema de Twilight --");
            System.out.print("Metodo usado: backtracking");
            if (pruning) {
                System.out.println(" (con poda)");
            } else {
                System.out.println(" (sin poda)");
            }
            System.out.println("Llamadas recursivas: " + recursiveCalls);
            System.out.println("Ramas podadas: " + prunedBranches);
            System.out.println("Numero de soluciones encontradas: " + resultIndex[0]);
        }
    }

    /**
     * Metodo que codifica un array de enteros en un String separado por comas
     * @param combination array de enteros a codificar
     * @return String codificado
     */
    public static String encodeCombination(int[] combination) {
        String result = "";
        for (int i = 0; i < combination.length; i++) {
            if (combination[i] == -1 || (combination[i] == 0 && i != 0)) {
                continue; // Saltar los elementos no utilizados
            }
            result += combination[i];
            if (i < combination.length - 1) {
                result += ",";
            }
        }
        if (result.endsWith(",")) {
            result = result.substring(0, result.length() - 1); // Eliminar la última coma si existe
        }
        return result;
    }


    /**
     * Metodo recursivo que hace la busqueda del subconjunto de suma
     * @param map Mapa ya validado
     * @param result Array para almacenar las soluciones encontradas
     * @param resultIndex Array de tamaño 1 para llevar la cuenta de cuantas soluciones se han encontrado
     * @param current Array para almacenar la solucion actual
     * @param currSum Suma actual
     * @param targetSum Suma objetivo, no puede ser negativo, si es 0 devuelve un array vacio
     * @param k Nivel en el que nos encontramos, es fila*numElemFila + numCol, va subiendo de 1 en 1
     * @param pruning true para descartar sumas que superen el objetivo, false para continuar sin poda
     */
    public static void supremeColonyBackTracking(int[][] map, String[] result, int[] resultIndex, int[] current, int currSum, int targetSum, int k, boolean pruning) {
        int numOfCols = map[0].length;
        recursiveCalls++;

        if (currSum == targetSum) {
            int index = resultIndex[0];

            result[index] = encodeCombination(current);
            resultIndex[0]++;

            return;
        } else if (pruning && currSum > targetSum) {
            prunedBranches++;
            return;
        }

        int row = k / numOfCols;
        int col = k % numOfCols;

        // Ha llegado al final sin encontrar nada
        if (row >= map.length) {
            return;
        }

        // Si su valor es 0, no cogerlo
        if (map[row][col] > 0) {
            // Caso de cogerlo
            current[k] = numOfCols * row + col; // Guardar la posición en current
            supremeColonyBackTracking(map, result, resultIndex, current, currSum + map[row][col], targetSum, k + 1, pruning);
        }

        // En caso de no encontrarlo, deshacer acciones
        current[k] = -1;


        // Caso de no cogerlo
        supremeColonyBackTracking(map, result, resultIndex, current, currSum, targetSum, k + 1, pruning);
    }

    /**
     * Metodo que resuelve el problema 3, buscando un subconjunto de celdas que sumen exactamente targetSum (M)
     * Metodo que devuelve la primera solución que encuentra
     *
     * @param map Mapa ya validado
     * @param targetSum no puede ser negativo, si es 0 devuelve un array vacio
     * @param pruning true para resolver con poda, false para resolver sin poda
     */
    public static void solveSupremeColonyFirstSol(int[][] map, int targetSum, boolean pruning) {
        if (targetSum < 0) {
            throw new IllegalArgumentException("Error en problema 3: No se admiten sumas negativas");
        }

        if (targetSum == 0) {
            return;
        }

        int numOfRows = map.length;
        int numOfCols = map[0].length;

        boolean [][] visited = new boolean[numOfRows][numOfCols];

        boolean found = supremeColonyBackTrackingFirstSol(map, visited, 0, targetSum, 0, pruning);

        if (!found) {
            System.out.println("Problema 3: No se ha encontrado una solución para la suma de " + targetSum + " y un array de tamaño " + numOfRows+"x"+numOfCols);
            return;
        }

        if (RESULTS_DEBUG) {
            System.out.println("\n-- Problema 3: Colonia Suprema (primera solucion) --");
            System.out.print("Metodo usado: backtracking");
            if (pruning) {
                System.out.println(" (con poda)");
            } else {
                System.out.println(" (sin poda)");
            }
            System.out.println("Solucion encontrada para la suma de " + targetSum + ":");
            for (int i = 0; i < numOfRows; i++) {
                for (int j = 0; j < numOfCols; j++) {
                    if (visited[i][j]) {
                        System.out.print("(" + i + "," + j + ")=" + map[i][j] + " ");
                    }
                }
            }
            System.out.println();
        }
    }

    /**
     * Metodo recursivo que hace la busqueda del subconjunto de suma
     *
     * @param map Mapa validado
     * @param visited Matriz del mismo tamaño que map, en la que se va marcando los que se seleccionan
     * @param currSum Suma actual
     * @param targetSum Suma objetivo, no puede ser negativo, si es 0 devuelve un array vacio
     * @param k Nivel en el que nos encontramos, su cálculo sería fila*numElemFila + numCol, va subiendo de 1 en 1
     * @param pruning true para descartar sumas que superen el objetivo, false para continuar sin poda
     * @return boolean si lo ha encontrado
     */
    public static boolean supremeColonyBackTrackingFirstSol(int[][] map, boolean[][] visited, int currSum, int targetSum, int k, boolean pruning) {
        if (currSum == targetSum) {
            return true;
        } else if (currSum > targetSum && pruning) {
            return false;
        }

        int numOfRows = map.length;
        int numOfCols = map[0].length;

        int row = k / numOfRows;
        int col = k % numOfCols;

        // Ha llegado al final sin encontrar nada
        if (row >= map.length) {
            System.out.println("Llegamos al final... ");
            return false;
        }

        boolean found;

        // Si su valor es 0, no cogerlo
        if (map[row][col] > 0) {
            // Caso de cogerlo
            visited[row][col] = true;
            found = supremeColonyBackTrackingFirstSol(map, visited, currSum + map[row][col], targetSum, k + 1, pruning);
            if (found) {
                return true;
            }
        }

        // En caso de no encontrarlo, deshacer acciones
        visited[row][col] = false;

        // Caso de no cogerlo
        found = supremeColonyBackTrackingFirstSol(map, visited, currSum, targetSum, k+1, pruning);

        return found;
    }
    // endregion

    // region Problema 4: ciclo de coste minimo (distancia Manhattan) visitando todas las camaras
    static int[] bestPath;
    static int bestCost;

    /**
     * Metodo que resuelve el problema 4, buscando un ciclo de coste minimo (distancia Manhattan) visitando todas las camaras
     *
     * @param cameras Matriz de coordenadas de las camaras, ya validada
     * @param pruning true para descartar rutas cuyo coste ya iguale o supere el mejor, false para resolver sin poda
     */
    public static void solveQueenTourBacktracking(int[][] cameras, boolean pruning) {
        if (cameras.length == 0) {
            return;
        }

        boolean[] visited = new boolean[cameras.length];
        int[][] costs = new int[cameras.length][cameras.length];

        // Estadisticas de backtracking
        recursiveCalls = 0;
        prunedBranches = 0;

        // Construir grafo de costes
        for (int i = 0; i < cameras.length; i++) {
            for (int j = 0; j < cameras.length; j++) {
                if (i != j) {
                    costs[i][j] = Math.abs(cameras[i][0] - cameras[j][0]) + Math.abs(cameras[i][1] - cameras[j][1]);
                }else {
                    costs[i][j] = Integer.MAX_VALUE;
                }
            }
        }

        // Inicializacion
        bestPath = new int[cameras.length];
        bestCost = Integer.MAX_VALUE;
        visited[0] = true; // Empezamos en el 0

        sortQueenTourRecursive(costs, visited, 0, 0, new int[cameras.length], 1, pruning);

        if (RESULTS_DEBUG) {
            System.out.println("\n-- Problema 4: Recorrido de las Camaras --");
            System.out.print("Metodo usado: backtracking");
            if (pruning) {
                System.out.println(" (con poda)");
            } else {
                System.out.println(" (sin poda)");
            }
            System.out.println("Llamadas recursivas: " + recursiveCalls);
            System.out.println("Ramas podadas: " + prunedBranches);
            System.out.println("Coste minimo encontrado: " + bestCost);
            System.out.print("Coordenadas: ");
            for (int i = 0; i < bestPath.length; i++) {
                int[] camera = cameras[bestPath[i]];
                System.out.print("(" + camera[0] + "," + camera[1] + ")");
                if (i < bestPath.length - 1) System.out.print(" -> ");
            }
            int[] firstCamera = cameras[bestPath[0]];
            System.out.println(" -> (" + firstCamera[0] + "," + firstCamera[1] + ")");
        }
    }

    /**
     * Metodo recursivo que hace la busqueda del ciclo de coste minimo (distancia Manhattan) visitando todas las camaras
     *
     * @param costs Matriz de costes entre camaras
     * @param visited Array de booleanos indicando si una camara ha sido visitada
     * @param current Camara actual
     * @param cost Coste acumulado hasta ahora
     * @param path Camino recorrido hasta ahora
     * @param k Nivel en el que nos encontramos, es el numero de camaras visitadas hasta ahora
     * @param pruning true para descartar rutas cuyo coste ya iguale o supere el mejor, false para resolver sin poda
     */
    public static void sortQueenTourRecursive(int[][] costs, boolean[] visited, int current, int cost,  int[] path, int k, boolean pruning) {
        recursiveCalls++;
        // Poda
        if (pruning && cost >= bestCost) {
            prunedBranches++;
            return;
        }

        // Se acabo la lista, volver al inicio
        if (k == costs.length) {
            int value = cost + costs[current][0];

            if (value < bestCost) {
                bestCost = value;

                // Copiar el array para evitar que las referencias lo cambien
                for (int i = 0; i < path.length; i++) {
                    bestPath[i] = path[i];
                }
            }

            return;
        }

        for (int i = 0; i < costs.length; i++) {
            if (visited[i]) continue;

            int value = costs[current][i];
            path[k] = i;

            visited[i] = true;
            sortQueenTourRecursive(costs, visited, i, cost + value, path, k+1, pruning);
            visited[i] = false;
        }
    }

    /**
     * Metodo voraz que resuelve el problema 4, buscando un ciclo de coste minimo (distancia Manhattan) visitando todas las camaras
     *
     * @param cameras Matriz de coordenadas de las camaras, ya validada
     */
    public static void solveQueenTourGreedy(int[][] cameras) {
        if (cameras.length == 0) {
            return;
        }

        int[][] costs = new int[cameras.length][cameras.length];

        // Construir grafo de costes
        for (int i = 0; i < cameras.length; i++) {
            for (int j = 0; j < cameras.length; j++) {
                if (i != j) {
                    costs[i][j] = Math.abs(cameras[i][0] - cameras[j][0]) + Math.abs(cameras[i][1] - cameras[j][1]);
                }else {
                    costs[i][j] = Integer.MAX_VALUE;
                }
            }
        }

        int[] result = sortQueenTourGreedy(costs);


        if (RESULTS_DEBUG) {
            int totalCost = 0;

            for (int i = 0; i < result.length; i++) {
                int from = result[i];
                int to = result[(i + 1) % result.length]; // Volvemos al inicio
                totalCost += costs[from][to];
            }

            System.out.println("\n-- Problema 4: Recorrido de las Camaras --");
            System.out.println("Metodo usado: Algoritmo Voraz");
            System.out.println("Coste encontrado: " + totalCost);
            System.out.print("Coordenadas: ");
            for (int i = 0; i < result.length; i++) {
                int[] camera = cameras[result[i]];
                System.out.print("(" + camera[0] + "," + camera[1] + ")");
                if (i < result.length - 1) System.out.print(" -> ");
            }
            int[] firstCamera = cameras[result[0]];
            System.out.println(" -> (" + firstCamera[0] + "," + firstCamera[1] + ")");
        }
    }

    /**
     * Metodo voraz que resuelve el problema 4, buscando un ciclo de coste minimo (distancia Manhattan) visitando todas las camaras
     *
     * @param costs
     * @return
     */
    public static int[] sortQueenTourGreedy(int[][] costs) {
        boolean[] visited = new boolean[costs.length];
        visited[0] = true;

        int[] result = new int[costs.length];
        result[0] = 0;

        for (int i = 1; i < costs.length; i++) {
            int min = Integer.MAX_VALUE;

            for (int j = 1; j < costs.length; j++) {
                if (visited[j]) continue;
                int prev = result[i-1];
                int value = costs[prev][j];

                if (value < min) {
                    min = value;
                    result[i] = j;
                }
            }

            visited[result[i]] = true;
        }

        return result;
    }
    // endregion

    // region Validaciones y utilidades
    // comprobamos que el mapa sea cuadrado y tenga el tamano esperado
    public static void validateMap(int[][] map, int size) {
        // primero, que el mapa no este vacio (que no venga como null, o sin filas)
        if (map == null || map.length == 0) {
            throw new IllegalArgumentException("El mapa esta vacio");
        }

        if (map.length != size) {
            throw new IllegalArgumentException("El mapa tiene " + map.length + " filas y se esperaban " + size);
        }

        for (int i = 0; i < map.length; i++) {
            if (map[i] == null || map[i].length != size) {
                throw new IllegalArgumentException("La fila " + i + " no tiene " + size + " columnas");
            }

            for (int j = 0; j < map[i].length; j++) {

                if (map[i][j] < 0) {
                    throw new IllegalArgumentException("Valor negativo en (" + i + "," + j + ")");
                }
            }
        }
    }

    // Comprueba que haya las camaras esperadas, dentro del mapa y sin repetir
    public static void validateCameras(int[][] cameras, int size) {
        if (cameras == null || cameras.length != size) {
            throw new IllegalArgumentException("Numero de camaras incorrecto");
        }
        for (int i = 0; i < cameras.length; i++) {
            if (cameras[i] == null || cameras[i].length != 2) {
                throw new IllegalArgumentException("Cada camara debe tener 2 valores (fila, columna)");
            }
            int row = cameras[i][0];
            int col = cameras[i][1];
            if (row < 0 || col < 0 || row >= size || col >= size) {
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
    public static void validateFood(int[][] food, int size) {
        if (food == null || food.length != 1) {
            throw new IllegalArgumentException("El archivo de alimento debe tener 1 fila");
        }

        if (food[0] == null || food[0].length != 2) {
            throw new IllegalArgumentException("El alimento debe tener fila y columna");
        }

        int row = food[0][0];
        int col = food[0][1];
        if (row < 0 || col < 0 || row >= size || col >= size) {
            throw new IllegalArgumentException("Alimento fuera del mapa en (" + row + "," + col + ")");
        }
    }

    // funcion para el warmup del JVM
    @SuppressWarnings("unused")
    public static void warmup(){
        // variable que usaremos para hacer una operacion cualquiera en los bucles
        int suma = 0;

        for(int i = 0; i < JVM_WARMUP_ITERATIONS; i++){
            suma++;
        }
    }

    public static String getMapSymbol(int index, boolean useEmoji) {
        // Posiciones
        // 0 -> Camino seleccionado
        // 1 -> Tunel normal
        // 2 -> Alimento
        // 3 -> Camara
        // 4 -> Inicio
        // 5 -> Destino
        String[] ASCII = new String[]{"*", ".", "A", "C", "I", "F"};
        String[] emoji = new String[]{"🐜", "🟫", "🍞", "✴️", "🚩", "🎯"};

        return useEmoji ? emoji[index] : ASCII[index];
    }

    // Visualizacion respetando la prioridad del enunciado: I > F > * > C > A > .
    public static void printMapWithPath(int n, boolean[][] path, int[][] cameras, int[][] food, boolean useEmojis) {
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) {
                    System.out.print(getMapSymbol(4, useEmojis));
                } else if (i == n - 1 && j == n - 1) {
                    //System.out.print("F ");
                    System.out.print(getMapSymbol(5, useEmojis));
                } else if (path != null && path[i][j]) {
                    //System.out.print("* ");
                    System.out.print(getMapSymbol(0, useEmojis));
                } else if (isCamera(i, j, cameras)) {
                    //System.out.print("C ");
                    System.out.print(getMapSymbol(3, useEmojis));
                } else if (food != null && food.length > 0 && food[0][0] == i && food[0][1] == j) {
                    //System.out.print("A ");
                    System.out.print(getMapSymbol(2, useEmojis));
                } else {
                    //System.out.print(". ");
                    System.out.print(getMapSymbol(1, useEmojis));
                }
            }
            System.out.println();
        }
    }

    public static boolean isCamera(int r, int c, int[][] cameras) {
        if (cameras == null) return false;
        for (int i = 0; i < cameras.length; i++) {
            if (cameras[i][0] == r && cameras[i][1] == c) return true;
        }
        return false;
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