package com.demo.testng;

import com.demo.model.PetPackage;
import com.demo.model.User;
import com.demo.service.PackageService;
import com.demo.servlet.PackageServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Listeners(TestNGExtentListener.class)
public class PackageServletTestNG {

    @Mock
    private PackageService packageService;
    @Mock
    private HttpServletRequest req;
    @Mock
    private HttpServletResponse resp;
    @Mock
    private HttpSession session;
    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private PackageServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        System.setProperty("net.bytebuddy.experimental", "true");
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new PackageServlet(packageService);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    private void mockAuthenticatedSession() {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser"))
                .thenReturn(new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true));
    }

    @Test(groups = {"smoke"}, description = "TC_NG_08: PackageServlet.doGet khi đã đăng nhập hiển thị danh sách/tìm kiếm gói")
    public void testDoGetAuthenticatedLoadsPackages() throws Exception {
        mockAuthenticatedSession();
        List<PetPackage> sample = List.of(new PetPackage(1, "PK-001", "Tắm Sấy", 250_000, 10, "Chó"));
        when(req.getParameter("keyword")).thenReturn("PK-001");
        when(packageService.search("PK-001")).thenReturn(sample);

        servlet.doGet(req, resp);

        verify(packageService).search("PK-001");
        verify(req).setAttribute("packages", sample);
        verify(req).setAttribute("keyword", "PK-001");
        verify(req).getRequestDispatcher("/WEB-INF/views/packages.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_09: PackageServlet.doGet khi chưa đăng nhập chuyển hướng /login")
    public void testDoGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verifyNoInteractions(packageService);
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_10 [Bug #2]: PackageServlet.doPost khi chưa đăng nhập phải chặn và chuyển hướng /login")
    public void testDoPostUnauthenticatedMustRedirectToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");

        servlet.doPost(req, resp);

        verify(resp).sendRedirect("/login");
        verifyNoInteractions(packageService);
    }

    @Test(groups = {"regression"}, description = "TC_NG_11: PackageServlet.doPost khi đã đăng nhập thực hiện tạo, xóa và bắt lỗi nhập liệu")
    public void testDoPostAuthenticatedCreateDeleteAndInvalidNumber() throws Exception {
        mockAuthenticatedSession();

        // 1. Tạo mới hợp lệ
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("PK-009");
        when(req.getParameter("name")).thenReturn("Tắm Bùn");
        when(req.getParameter("basePrice")).thenReturn("350000");
        when(req.getParameter("dailySlots")).thenReturn("12");
        when(req.getParameter("petType")).thenReturn("Chó");

        servlet.doPost(req, resp);

        verify(packageService).create("PK-009", "Tắm Bùn", 350_000, 12, "Chó");
        verify(req).setAttribute(eq("success"), anyString());
        verify(dispatcher).forward(req, resp);

        // 2. Xóa hợp lệ
        reset(req, resp, dispatcher, packageService);
        mockAuthenticatedSession();
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("2");

        servlet.doPost(req, resp);

        verify(packageService).delete(2);
        verify(req).setAttribute(eq("success"), anyString());

        // 3. Giá không phải số
        reset(req, resp, dispatcher, packageService);
        mockAuthenticatedSession();
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("basePrice")).thenReturn("abc");
        when(req.getParameter("dailySlots")).thenReturn("5");

        servlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(packageService, never()).create(anyString(), anyString(), anyDouble(), anyInt(), anyString());
    }
}
