package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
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

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Listeners(TestNGExtentListener.class)
public class LoginServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest req;
    @Mock
    private HttpServletResponse resp;
    @Mock
    private HttpSession session;
    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private LoginServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        System.setProperty("net.bytebuddy.experimental", "true");
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new LoginServlet(authService);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(groups = {"smoke"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward tới login.jsp")
    public void testDoGetUnauthenticatedForwardsToLoginJsp() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("registered")).thenReturn("true");

        servlet.doGet(req, resp);

        verify(req).setAttribute(eq("success"), anyString());
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: LoginServlet.doGet khi đã đăng nhập redirect tới /packages")
    public void testDoGetAuthenticatedRedirectsToPackages() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true));

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/packages");
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_03: LoginServlet.doPost đăng nhập thành công lưu session và redirect /packages")
    public void testDoPostLoginSuccess() throws Exception {
        User admin = new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true);
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        verify(session).setAttribute("currentUser", admin);
        verify(resp).sendRedirect("/packages");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: LoginServlet.doPost sai thông tin hoặc tài khoản bị khóa forward về login.jsp kèm error")
    public void testDoPostInvalidCredentialsAndLockedAccount() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("wrong");
        when(authService.login("admin", "wrong")).thenReturn(null);

        servlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(req, resp);

        reset(req, resp, dispatcher);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123")).thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(req, resp);
    }
}
