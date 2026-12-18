package com.demo.service;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class PackageService {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9-]{3,15}$");
    public static final double MAX_BASE_PRICE = 20_000_000;
    public static final int MAX_DAILY_SLOTS = 100;

    private final DataStore dataStore;

    public PackageService() {
        this(DataStore.getInstance());
    }

    public PackageService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<PetPackage> findAll() {
        return dataStore.findAllPackages();
    }

    public List<PetPackage> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String kw = keyword.trim().toLowerCase();
        List<PetPackage> result = new ArrayList<>();
        for (PetPackage p : dataStore.findAllPackages()) {
            if (p.getCode().toLowerCase().contains(kw)
                    || p.getName().toLowerCase().contains(kw)
                    || p.getPetType().toLowerCase().contains(kw)) {
                result.add(p);
            }
        }
        return result;
    }

    public PetPackage findById(int id) {
        return dataStore.findPackageById(id);
    }

    public PetPackage create(String code, String name, double basePrice, int dailySlots, String petType) {
        String normalizedCode = normalizeAndValidateCode(code, null);
        String trimmedName = validateName(name);
        validateBasePrice(basePrice);
        validateDailySlots(dailySlots);
        String trimmedPetType = validatePetType(petType);

        PetPackage pkg = new PetPackage(0, normalizedCode, trimmedName, basePrice, dailySlots, trimmedPetType);
        return dataStore.savePackage(pkg);
    }

    public PetPackage update(int id, String code, String name, double basePrice, int dailySlots, String petType) {
        PetPackage existing = dataStore.findPackageById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy gói chăm sóc với ID: " + id);
        }
        String normalizedCode = normalizeAndValidateCode(code, id);
        String trimmedName = validateName(name);
        validateBasePrice(basePrice);
        validateDailySlots(dailySlots);
        String trimmedPetType = validatePetType(petType);

        existing.setCode(normalizedCode);
        existing.setName(trimmedName);
        existing.setBasePrice(basePrice);
        existing.setDailySlots(dailySlots);
        existing.setPetType(trimmedPetType);
        return dataStore.savePackage(existing);
    }

    public void delete(int id) {
        if (!dataStore.deletePackage(id)) {
            throw new IllegalArgumentException("Không tìm thấy gói chăm sóc để xóa với ID: " + id);
        }
    }

    private String normalizeAndValidateCode(String code, Integer currentId) {
        String normalized = code == null ? "" : code.trim().toUpperCase();
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Mã gói phải từ 3–15 ký tự (chữ in hoa, số, dấu gạch ngang)");
        }
        PetPackage duplicate = dataStore.findPackageByCode(normalized);
        if (duplicate != null && (currentId == null || duplicate.getId() != currentId)) {
            throw new IllegalArgumentException("Mã gói đã tồn tại: " + normalized);
        }
        return normalized;
    }

    private String validateName(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException("Tên gói phải từ 2–100 ký tự");
        }
        return trimmed;
    }

    private void validateBasePrice(double basePrice) {
        if (basePrice <= 0 || basePrice > MAX_BASE_PRICE) {
            throw new IllegalArgumentException("Giá gói cơ bản phải > 0 và <= 20.000.000 VNĐ");
        }
    }

    private void validateDailySlots(int dailySlots) {
        if (dailySlots < 0 || dailySlots > MAX_DAILY_SLOTS) {
            throw new IllegalArgumentException("Số suất nhận mỗi ngày phải từ 0 đến 100");
        }
    }

    private String validatePetType(String petType) {
        String trimmed = petType == null ? "" : petType.trim();
        if (trimmed.length() < 2 || trimmed.length() > 40) {
            throw new IllegalArgumentException("Loại thú cưng phải từ 2–40 ký tự");
        }
        return trimmed;
    }
}
