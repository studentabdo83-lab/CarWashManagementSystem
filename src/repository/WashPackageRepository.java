package repository;

import model.WashPackage;

/** Reads and writes data/packages.txt (id|name|description|price|durationMinutes). */
public class WashPackageRepository extends TextRepository<WashPackage> {

    public WashPackageRepository() {
        super("packages.txt");
    }

    @Override
    protected WashPackage fromLine(String line) {
        String[] f = fields(line);
        return new WashPackage(value(f, 0), value(f, 1), value(f, 2), money(f, 3), number(f, 4));
    }

    @Override
    protected String toLine(WashPackage pkg) {
        return String.join("|", pkg.getId(), pkg.getName(), pkg.getDescription(),
                String.valueOf(pkg.getPrice()), String.valueOf(pkg.getDurationMinutes()));
    }

    @Override
    protected String getIdOf(WashPackage pkg) {
        return pkg.getId();
    }
}
