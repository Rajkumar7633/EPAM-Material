package org.example.AbstractFactory.DatabaseFamily;


// Product Interface
public interface DBConnection {
    void connect();
}

interface QueryExecutor{
    void execute();
}

// MYSQL Products
class MySQLConnection implements  DBConnection{

    @Override
    public void connect(){
        System.out.println("Connected to MySQL");
    }
}


class MySQLQueryExecutor implements QueryExecutor{

    @Override
    public void execute(){
        System.out.println("Executing MYSQL query");
    }
}

// PostgreSQL Products

class PostgreSQLConnection implements DBConnection{

    @Override
    public void connect() {
        System.out.println("Connected to PostgreSQL");
    }
}
class PostgreSQLQueryExecutor implements  QueryExecutor{

    @Override
    public void execute() {
        System.out.println("Executing PostgreSQL query");
    }
}

// Abstract Factory

interface DatabaseFactory{
    DBConnection createConnection();
    QueryExecutor createExecutor();

}
// Concrete Factories

class MySQLFactory implements DatabaseFactory{
    public DBConnection createConnection(){
        return new MySQLConnection();
    }

    @Override
    public QueryExecutor createExecutor() {
        return new MySQLQueryExecutor();
    }
}

class PostgreSQLFactory implements DatabaseFactory{
    @Override
    public DBConnection createConnection() {
        return new PostgreSQLConnection();
    }

    @Override
    public QueryExecutor createExecutor() {
        return  new PostgreSQLQueryExecutor();
    }
}
// Main
class Main{
    static void main(String[]args) {
        DatabaseFactory factory = new MySQLFactory();

        DBConnection connection = factory.createConnection();
        QueryExecutor executor = factory.createExecutor();

        connection.connect();
        executor.execute();

    }
}