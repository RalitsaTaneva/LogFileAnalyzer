package reporter;

import model.EventStatistics;

public interface StatisticsReporter {
    void report(EventStatistics stats);
}
