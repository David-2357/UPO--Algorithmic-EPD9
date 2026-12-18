package upo;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Main {
    public static final boolean DEBUG = false; // para activar comentarios en la ejecucion
    public static final int MAP_SIZE = 4; // tamaños validos: 2, 3, 4
    public static final int NUM_CAMERAS = 4; // cantidad de camaras validas: 2, 3, 4
    public static final int M = 67; // cualquier numero entero no negativo es válido aqui
    public static final int JVM_WARMUP_ITERATIONS = 3; // en principio 3 tal y como se pide, pero puedes cambiarlo a cualquier entero no negativo

    public static void main(String[] args) {
        int[][] map = readMap("datos/mapa.csv", MAP_SIZE);
        if (map == null) {
            return;
        }

        System.out.println("Cargado mapa de tamaño: " + map.length + "x" + map[0].length);

        printMatrix(map);

        System.out.println("--------");

        int[][] cameras = readCameras("datos/camaras.csv", NUM_CAMERAS, MAP_SIZE);
        if (cameras == null) {
            return;
        }
        System.out.println("Camaras cargadas: " + cameras.length);

        printCameras(cameras);

        System.out.println("-------");

        int[] food = readFood("datos/alimento.csv", MAP_SIZE);
        if (food == null) {
            return;
        }
        System.out.println("Alimento cargado correctamente");

        printFood(food);

        System.out.println("--------");

        warmup(JVM_WARMUP_ITERATIONS);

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
    public static int solveMasterRoute(int[][] map, int[][] cameras, int[] food) {
        return 0;
    }

    // endregion

    // region Problema 2: interseccion de celdas en todas las rutas simples de coste minimo
    public static int solveGuardedCorridors(int[][] map, int[][] cameras, int[] food) {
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

    public static int[][] readMap(String filePath, int size) {
        int[][] map = new int[size][size];
        int currentRow = 0;
        boolean readingTarget = false;

        Scanner scanner;
        try {
            scanner = new Scanner(new File(filePath));
        } catch (Exception e) {
            System.out.println("Error al abrir " + filePath);
            return null;
        }

        while(scanner.hasNextLine()){
            String line = scanner.nextLine().trim();

            // separador entre mapas dentro del mismo csv
            if(line.equals("---")){
                if(readingTarget){
                    break; // hemos terminado de leer el mapa que queriamos
                }

                readingTarget = false;
                currentRow = 0;
                continue;
            }

            if(line.isEmpty()){
                continue;
            }

            String[] parts = line.split(",");

            if(!readingTarget && currentRow == 0 && parts.length == size){
                readingTarget = true;
            }

            if(readingTarget){

                if(parts.length != size || currentRow >= size){
                    System.out.println("Mapa de tamaño invalido, o fila irregular en " + filePath);
                    scanner.close();
                    return null;
                }

                for(int col = 0; col < size; col++){
                    String cell = parts[col].trim();
                    if(cell.isEmpty()){
                        System.out.println("Elemento vacio en " + filePath);
                        scanner.close();
                        return null;
                    }

                    int value = Integer.parseInt(cell);
                    if(value < 0){
                        System.out.println("No se permiten valores negativos en " + filePath);
                        scanner.close();
                        return null;
                    }

                    map[currentRow][col] = value;
                }

                currentRow++;
            }
        }

        scanner.close();

        if(currentRow != size){
            System.out.println("No se pudo encontrar un mapa completo de tamaño " + size + "x" + size + " en " + filePath);
            return null;
        }

        return map;
    }

    // Lee un bloque de camaras con el numero indicado desde un CSV separado por "---"
    public static int[][] readCameras(String filePath, int numCameras, int mapSize) {

        // comprobar que el numero de camaras es valido (si hay 0 camaras no es valido, y tampoco si hay mas camaras que elementos en el mapa)
        if (numCameras <= 0 || numCameras > mapSize * mapSize) {
            System.out.println("Numero de camaras no valido para un mapa de " + mapSize + "x" + mapSize);
            return null;
        }

        String[] blockLines = new String[numCameras];
        int rowCount = 0;
        boolean badBlock = false;

        Scanner scanner;
        try {
            scanner = new Scanner(new File(filePath));
        } catch (Exception e) {
            System.out.println("Error al abrir " + filePath);
            return null;
        }

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.equals("---")) {
                if (!badBlock && rowCount == numCameras) {
                    break; // Encontramos el bloque que queriamos
                }
                rowCount = 0;
                badBlock = false;
                continue;
            }

            if (line.isEmpty() || badBlock) {
                continue;
            }

            String[] parts = line.split(",");
            if (rowCount >= numCameras || parts.length != 2) {
                badBlock = true;
                continue;
            }

            blockLines[rowCount] = line;
            rowCount++;
        }

        scanner.close();

        if (badBlock || rowCount != numCameras) {
            System.out.println("No se encontro un bloque valido de " + numCameras + " camaras en " + filePath);
            return null;
        }

        int[][] cameras = new int[numCameras][2];
        for (int i = 0; i < numCameras; i++) {
            String[] parts = blockLines[i].split(",");
            int row = Integer.parseInt(parts[0].trim());
            int col = Integer.parseInt(parts[1].trim());

            if (row < 0 || col < 0 || row >= mapSize || col >= mapSize) {
                System.out.println("Camara fuera del mapa en (" + row + "," + col + ")");
                return null;
            }

            // Comprobar si ya existe esa misma camara
            for (int j = 0; j < i; j++) {
                if (cameras[j][0] == row && cameras[j][1] == col) {
                    System.out.println("Camara duplicada en (" + row + "," + col + ")");
                    return null;
                }
            }

            cameras[i][0] = row;
            cameras[i][1] = col;
        }

        return cameras;
    }

    // Lee la coordenada [fila, columna] del alimento desde un CSV separado por "---"
    public static int[] readFood(String filePath, int mapSize) {
        String foodLine = null;
        int lineCount = 0;
        boolean badBlock = false;

        Scanner scanner;
        try {
            scanner = new Scanner(new File(filePath));
        } catch (Exception e) {
            System.out.println("Error al abrir " + filePath);
            return null;
        }

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.equals("---")) {
                if (!badBlock && lineCount == 1 && foodLine != null) {
                    break; // Encontramos una coordenada valida
                }
                foodLine = null;
                lineCount = 0;
                badBlock = false;
                continue;
            }

            if (line.isEmpty() || badBlock) {
                continue;
            }

            String[] parts = line.split(",");
            if (lineCount >= 1 || parts.length != 2) {
                badBlock = true;
                continue;
            }

            foodLine = line;
            lineCount++;
        }

        scanner.close();

        if (badBlock || lineCount != 1 || foodLine == null) {
            System.out.println("No se encontro una coordenada de alimento valida en " + filePath);
            return null;
        }

        String[] parts = foodLine.split(",");
        int row = Integer.parseInt(parts[0].trim());
        int col = Integer.parseInt(parts[1].trim());

        // Comprobar que el alimento cae dentro del mapa
        if (row < 0 || col < 0 || row >= mapSize || col >= mapSize) {
            System.out.println("Alimento fuera del mapa en (" + row + "," + col + ")");
            return null;
        }

        return new int[]{row, col};
    }

    public static void warmup(int iterations){
        if(iterations <= 0){
            return;
        }

        // variable que usaremos para hacer una operacion cualquiera en los bucles
        int suma = 0;

        for(int i = 0; i < iterations*iterations; i++){
            for(int j = 0; j < iterations*iterations; j++){
                for(int z = 0; z < iterations*iterations; z++){
                    suma++;
                }
            }
        }

        System.out.println("Cantidad de operaciones de warmup: " + suma);
    }

    // Imprime la posicion del alimento en consola
    public static void printFood(int[] food) {
        if (food == null || food.length < 2) {
            return;
        }
        System.out.println("Alimento: (" + food[0] + "," + food[1] + ")");
    }

    // Imprime las coordenadas (fila, columna) de cada camara cargada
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

    // exporta una fila de resultados (los de un problema en concreto) al CSV de comparacion
    public static void exportComparison(String filePath, int mapSize, int numCameras, int targetSum, String problemName, String strategy, double timeMs) throws IOException {
        File file = new File(filePath);
        boolean writeHeader = !file.exists() || file.length() == 0;

        // formatear el tiempo para evitar notacion cientifica (ej. 8.0E-4)
        String formattedTime = String.format(java.util.Locale.US, "%.6f", timeMs);

        // usar punto y coma (;) para que Excel en español separe bien las columnas
        try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
            if (writeHeader) {
                writer.println("tamano_mapa;num_camaras;M;problema;estrategia;tiempo_ms");
            }
            writer.println(mapSize + ";" + numCameras + ";" + targetSum + ";" + problemName + ";" + strategy + ";" + formattedTime);
        }
    }
}