package model;

import java.util.Optional;

public class LogResult {

    private final long errorCount;
    private  final Optional<String> longestErrorMessage;

    public LogResult(long errorCount, Optional<String> longestErrorMessage){
        this.errorCount = errorCount;
        this.longestErrorMessage = longestErrorMessage;
    }

    public long getErrorCount() {
        return errorCount;
    }

    public Optional<String> getLongestErrorMessage() {
        return longestErrorMessage;
    }
}
