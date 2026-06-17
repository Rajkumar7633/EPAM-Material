package Service;

import model.Customer;
import model.Transaction;

import java.util.Comparator;
import java.util.List;

public class FraudAnalysisService {

    public double calculateTotalAmount(List<Customer> customerList){

        return customerList.stream()

                //1) Customer  must have no failed transactions
                .filter(customer -> customer.getTransactionList().stream().noneMatch(Transaction::isFailed))

                //2) Customer must have atleast one transaction > 10000
                .filter(customer -> customer.getTransactionList().stream().anyMatch(t -> t.getAmount()>10000))

                //3 ) for each customer get  top 2 highest  transaction
                .flatMap(customer -> customer.getTransactionList().stream().sorted(Comparator.comparing(Transaction::getAmount).reversed()).limit(2)

                )
                //extract amount
                .mapToDouble(Transaction::getAmount)

                // sum everything
                .sum();
    }


}
