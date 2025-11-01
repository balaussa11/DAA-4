package graph.util;

import com.google.gson.*;
import java.io.FileReader;

/**
 * Утилиты для загрузки графов из JSON-файлов.
 */
public class IOUtils {

    /**
     * Загружает граф из JSON-файла.
     * Формат файла:
     * {
     *   "directed": true,
     *   "n": число_вершин,
     *   "source": исходная_вершина,
     *   "edges": [ {"u": from, "v": to, "w": weight}, ... ]
     * }
     *
     * @param filename путь к JSON-файлу
     * @return объект Graph
     * @throws Exception при ошибке чтения или парсинга
     */
    public static Graph loadGraphFromJson(String filename) throws Exception {
        JsonObject json = JsonParser.parseReader(new FileReader(filename)).getAsJsonObject();
        int n = json.get("n").getAsInt();
        boolean directed = json.get("directed").getAsBoolean();
        Graph g = new Graph(n, directed);

        // source
        int source = json.get("source").getAsInt();
        g.setSource(source);

        // edges
        JsonArray edges = json.getAsJsonArray("edges");
        for (JsonElement e : edges) {
            JsonObject edge = e.getAsJsonObject();
            int u = edge.get("u").getAsInt();
            int v = edge.get("v").getAsInt();
            int w = edge.get("w").getAsInt();
            g.addEdge(u, v, w);
        }
        return g;
    }
}
