package repository;

import model.Customer;

/** Reads and writes data/customers.txt (id|name|phone|email). */
public class CustomerRepository extends TextRepository<Customer> {

    public CustomerRepository() {
        super("customers.txt");
    }

    @Override
    protected Customer fromLine(String line) {
        String[] f = fields(line);
        return new Customer(value(f, 0), value(f, 1), value(f, 2), value(f, 3));
    }

    @Override
    protected String toLine(Customer customer) {
        return String.join("|", customer.getId(), customer.getName(), customer.getPhone(), customer.getEmail());
    }

    @Override
    protected String getIdOf(Customer customer) {
        return customer.getId();
    }
}
