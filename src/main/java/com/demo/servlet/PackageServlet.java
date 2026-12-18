package com.demo.servlet;

import com.demo.model.PetPackage;
import com.demo.service.PackageService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class PackageServlet extends HttpServlet {
    private final PackageService packageService;

    public PackageServlet() {
        this(new PackageService());
    }

    public PackageServlet(PackageService packageService) {
        this.packageService = packageService;
    }

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String keyword = req.getParameter("keyword");
        List<PetPackage> packages = (keyword == null || keyword.trim().isEmpty())
                ? packageService.findAll()
                : packageService.search(keyword);
        req.setAttribute("packages", packages);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/packages.jsp").forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Seeded Bug #2: Thiếu kiểm tra isAuthenticated(req) trong doPost()
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        try {
            if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                packageService.delete(id);
                req.setAttribute("success", "Đã xóa gói chăm sóc thành công");
            } else {
                String idParam = req.getParameter("id");
                String code = req.getParameter("code");
                String name = req.getParameter("name");
                String petType = req.getParameter("petType");

                double basePrice;
                int dailySlots;
                try {
                    basePrice = Double.parseDouble(req.getParameter("basePrice"));
                    dailySlots = Integer.parseInt(req.getParameter("dailySlots"));
                } catch (NumberFormatException | NullPointerException e) {
                    throw new IllegalArgumentException("Giá gói và số suất mỗi ngày phải là số hợp lệ");
                }

                if (idParam == null || idParam.trim().isEmpty()) {
                    packageService.create(code, name, basePrice, dailySlots, petType);
                    req.setAttribute("success", "Thêm gói chăm sóc mới thành công");
                } else {
                    int id = Integer.parseInt(idParam.trim());
                    packageService.update(id, code, name, basePrice, dailySlots, petType);
                    req.setAttribute("success", "Cập nhật gói chăm sóc thành công");
                }
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("packages", packageService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/packages.jsp").forward(req, resp);
    }
}
