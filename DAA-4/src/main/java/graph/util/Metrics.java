package graph.util;

/**
 * Метрики для измерения работы алгоритмов графа:
 * - DFS посещения и ребра (для SCC)
 * - Push/Pop операции (для KahnTopoSort)
 * - Релаксации (для DAG shortest/longest path)
 * - Время выполнения (System.nanoTime)
 */
public class Metrics {
    private long startTime;
    private long elapsedTime;

    private int dfsVisits = 0;    // количество посещений вершин DFS
    private int dfsEdges = 0;     // количество просмотренных ребер DFS
    private int kahnPushes = 0;   // количество добавлений в очередь Kahn
    private int kahnPops = 0;     // количество извлечений из очереди Kahn
    private int dagRelaxations = 0; // количество релаксаций в DAG-SP

    /** Запуск таймера. */
    public void startTimer() { startTime = System.nanoTime(); }

    /** Остановка таймера и сохранение прошедшего времени. */
    public void stopTimer() { elapsedTime = System.nanoTime() - startTime; }

    /** Возвращает прошедшее время в наносекундах. */
    public long getElapsedTime() { return elapsedTime; }

    /** Увеличение счетчика DFS посещений. */
    public void incrementDFSVisit() { dfsVisits++; }

    /** Добавление количества просмотренных DFS ребер. */
    public void addDFSEdges(int count) { dfsEdges += count; }

    public int getDFSVisits() { return dfsVisits; }
    public int getDFSEdges() { return dfsEdges; }

    /** Увеличение счетчика push в KahnTopoSort. */
    public void incrementPush() { kahnPushes++; }

    /** Увеличение счетчика pop в KahnTopoSort. */
    public void incrementPop() { kahnPops++; }

    public int getKahnPushes() { return kahnPushes; }
    public int getKahnPops() { return kahnPops; }

    /** Увеличение счетчика релаксаций в DAG-SP. */
    public void incrementRelaxations() { dagRelaxations++; }

    public int getRelaxations() { return dagRelaxations; }

    /** Сброс всех счетчиков и времени. */
    public void reset() {
        dfsVisits = dfsEdges = kahnPushes = kahnPops = dagRelaxations = 0;
        elapsedTime = 0;
    }
}
