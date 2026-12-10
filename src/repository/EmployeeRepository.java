package repository;

import model.Employee;

/** Reads and writes data/employees.txt (id|name|phone|position|userId). */
public class EmployeeRepository extends TextRepository<Employee> {

    public EmployeeRepository() {
        super("employees.txt");
    }

    @Override
    protected Employee fromLine(String line) {
        String[] f = fields(line);
        return new Employee(value(f, 0), value(f, 1), value(f, 2), value(f, 3), value(f, 4));
    }

    @Override
    protected String toLine(Employee employee) {
        return String.join("|", employee.getId(), employee.getName(), employee.getPhone(),
                employee.getPosition(), employee.getUserId());
    }

    @Override
    protected String getIdOf(Employee employee) {
        return employee.getId();
    }

    public Employee findByUserId(String userId) {
        for (Employee employee : loadAll()) {
            if (employee.getUserId().equalsIgnoreCase(userId)) {
                return employee;
            }
        }
        return null;
    }
}
