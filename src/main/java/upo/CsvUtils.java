package upo;

import java.io.*;

public class CsvUtils {
    public static int[][] readCSV(String file) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;
        int rows = 0;
        int cols = 0;
        // Primera lectura: contar filas y columnas
        while ((line = br.readLine()) != null) {

            if (rows == 0) {
                cols = line.split(",", -1).length;
            }
            rows++;
        }
        br.close();
        // Crear matriz con las dimensiones obtenidas
        int[][] matriz = new int[rows][cols];

        // Segunda lectura: cargar los valores
        br = new BufferedReader(new FileReader(file));
        int i = 0;
        while ((line = br.readLine()) != null) {
            String[] valores = line.split(",", -1);
            if (valores.length != cols) {
                br.close();
                throw new IOException("Número de columnas incorrecto");
            }

            for (int j = 0; j < cols; j++) {
                matriz[i][j] = Integer.parseInt(valores[j].trim());
                if (matriz[i][j] < 0) {
                    br.close();
                    throw new IOException("No se permiten valores negativos");
                }
            }
            i++;
        }

        br.close();
        return matriz;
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
