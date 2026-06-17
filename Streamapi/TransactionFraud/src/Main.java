import Service.FraudAnalysisService;
import model.Customer;
import model.Transaction;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        Customer c1 = new Customer("Raj", List.of(new Transaction(5000, false),
                new Transaction(15000, false),
                new Transaction(20000, false)
        )
        );
        Customer c2 = new Customer("Krishna", List.of(new Transaction(12000,false),
                new Transaction(8000, true)) // failed
        );
        Customer c3 = new Customer("Kartikey", List.of(new Transaction(30000, false),
                new Transaction(25000,false))
        );
        List<Customer> customers = List.of(c1,c2,c3);
        FraudAnalysisService service = new FraudAnalysisService();
        double totalAmount = service.calculateTotalAmount(customers);
        System.out.println("Total amount= " + totalAmount);
    }
}