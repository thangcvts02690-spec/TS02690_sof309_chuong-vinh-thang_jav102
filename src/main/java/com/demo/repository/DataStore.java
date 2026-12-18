package com.demo.repository;

import com.demo.model.PetPackage;
import com.demo.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class DataStore {
    private static final String USERS_CSV = "/data/users.csv";
    private static final String PACKAGES_CSV = "/data/packages.csv";

    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<PetPackage> packages = new ArrayList<>();
    private final AtomicInteger userIdGenerator = new AtomicInteger(0);
    private final AtomicInteger packageIdGenerator = new AtomicInteger(0);

    private DataStore() {
        reset();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public synchronized void reset() {
        users.clear();
        packages.clear();
        loadUsers();
        loadPackages();
    }

    private void loadUsers() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(USERS_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + USERS_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    User user = new User(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            Boolean.parseBoolean(parts[5].trim())
                    );
                    users.add(user);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + USERS_CSV, e);
        }
        userIdGenerator.set(maxId);
    }

    private void loadPackages() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(PACKAGES_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + PACKAGES_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    PetPackage pkg = new PetPackage(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            Double.parseDouble(parts[3].trim()),
                            Integer.parseInt(parts[4].trim()),
                            parts[5].trim()
                    );
                    packages.add(pkg);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + PACKAGES_CSV, e);
        }
        packageIdGenerator.set(maxId);
    }

    public synchronized User findUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public synchronized User findUserByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }

    public synchronized User saveUser(User user) {
        if (user.getId() <= 0) {
            user.setId(userIdGenerator.incrementAndGet());
        }
        users.add(user);
        return user;
    }

    public synchronized List<PetPackage> findAllPackages() {
        return new ArrayList<>(packages);
    }

    public synchronized PetPackage findPackageById(int id) {
        for (PetPackage p : packages) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public synchronized PetPackage findPackageByCode(String code) {
        if (code == null) {
            return null;
        }
        for (PetPackage p : packages) {
            if (p.getCode().equalsIgnoreCase(code)) {
                return p;
            }
        }
        return null;
    }

    public synchronized PetPackage savePackage(PetPackage pkg) {
        if (pkg.getId() <= 0) {
            pkg.setId(packageIdGenerator.incrementAndGet());
            packages.add(pkg);
            return pkg;
        }
        for (int i = 0; i < packages.size(); i++) {
            if (packages.get(i).getId() == pkg.getId()) {
                packages.set(i, pkg);
                return pkg;
            }
        }
        packages.add(pkg);
        return pkg;
    }

    public synchronized boolean deletePackage(int id) {
        return packages.removeIf(p -> p.getId() == id);
    }
}
