package service;

import model.LogResult;

import javax.swing.text.html.Option;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class LogAnalyzerService {

    public LogResult analyzeLog(List<String>logs){

        //task-1 ignore the first 3 logs
        // Slice stream: skip first 3, take next 10
        List<String> slicedLog = logs.stream().skip(3).limit(10).toList();

        // count error logs
        long errorCount = slicedLog.stream().filter(log -> log.startsWith("ERROR")).count();
        // find longest error message
        Optional<String> longestErrorMessage = slicedLog.stream().filter(log -> log.startsWith("ERROR")).map(log -> log.split(":",2)[1])
                .max(Comparator.comparing(String::length));

        return new LogResult(errorCount, longestErrorMessage);
    }
}
