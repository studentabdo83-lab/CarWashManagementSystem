package repository;

import model.Role;
import model.User;

/** Reads and writes data/users.txt (id|name|username|password|role). */
public class UserRepository extends TextRepository<User> {

    public UserRepository() {
        super("users.txt");
    }

    @Override
    protected User fromLine(String line) {
        String[] f = fields(line);
        User user = new User();
        user.setId(value(f, 0));
        user.setName(value(f, 1));
        user.setUsername(value(f, 2));
        user.setPassword(value(f, 3));
        user.setRole(Role.valueOf(value(f, 4).trim()));
        return user;
    }

    @Override
    protected String toLine(User user) {
        return String.join("|", user.getId(), user.getName(), user.getUsername(),
                user.getPassword(), user.getRole().name());
    }

    @Override
    protected String getIdOf(User user) {
        return user.getId();
    }

    public User findByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (User user : loadAll()) {
            if (user.getUsername().equalsIgnoreCase(username.trim())) {
                return user;
            }
        }
        return null;
    }
}
