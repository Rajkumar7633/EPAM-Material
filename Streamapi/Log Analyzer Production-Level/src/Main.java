import model.LogResult;
import service.LogAnalyzerService;

import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        List<String> logs = List.of(
                "INFO:BOOT",
                "INFO:CONFIG",
                "WARN:MEMORY",
                "ERROR:DB_FAILED",
                "INFO:STARTED",
                "ERROR:AUTH_FAILED",
                "ERROR:TIMEOUT_WHILE_CALLING_SERVICE",
                "WARN:CPU",
                "INFO:RUNNING",
                "ERROR:DISK_FULL",
                "INFO:STOPPING",
                "ERROR:UNKNOWN"
        );

        LogAnalyzerService service = new LogAnalyzerService();
        LogResult result = service.analyzeLog(logs);

        System.out.println("Error Count = " + result.getErrorCount());
        System.out.println("Longest ERROR Message = " +
                result.getLongestErrorMessage().orElse("None"));
    }
}