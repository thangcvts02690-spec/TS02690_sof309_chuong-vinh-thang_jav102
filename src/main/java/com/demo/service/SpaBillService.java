package com.demo.service;

import com.demo.repository.DataStore;

public class SpaBillService {
    public static final int MAX_PETS = 20;
    public static final double MIN_AFTER_GROUP_FOR_PAW15 = 600_000;
    public static final double MAX_PAW15_DISCOUNT = 300_000;
    public static final double MAX_VIPPET25_DISCOUNT = 600_000;

    @SuppressWarnings("unused")
    private final DataStore dataStore;

    public SpaBillService() {
        this(DataStore.getInstance());
    }

    public SpaBillService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public double calculateBill(double basePrice, int petsCount, String memberCode) {
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Giá gói cơ bản phải lớn hơn 0");
        }
        if (petsCount <= 0 || petsCount > MAX_PETS) {
            throw new IllegalArgumentException("Số lượng thú cưng phải từ 1 đến 20");
        }

        double subtotal = basePrice * petsCount;
        double groupDiscountRate;
        if (petsCount >= 5) {
            groupDiscountRate = 0.15;
        } else if (petsCount >= 2) {
            groupDiscountRate = 0.10;
        } else {
            groupDiscountRate = 0.0;
        }

        double afterGroup = subtotal * (1.0 - groupDiscountRate);
        double memberDiscount = 0.0;

        if (memberCode != null && !memberCode.trim().isEmpty()) {
            String code = memberCode.trim().toUpperCase();
            switch (code) {
                case "PAW15":
                    // Seeded Bug #1: Kiểm tra ngưỡng trên subtotal thay vì afterGroup
                    if (subtotal >= MIN_AFTER_GROUP_FOR_PAW15) {
                        memberDiscount = Math.min(afterGroup * 0.15, MAX_PAW15_DISCOUNT);
                    }
                    break;
                case "VIPPET25":
                    memberDiscount = Math.min(afterGroup * 0.25, MAX_VIPPET25_DISCOUNT);
                    break;
                default:
                    throw new IllegalArgumentException("Mã thành viên không hợp lệ: " + memberCode);
            }
        }

        return Math.round(Math.max(0.0, afterGroup - memberDiscount));
    }
}
