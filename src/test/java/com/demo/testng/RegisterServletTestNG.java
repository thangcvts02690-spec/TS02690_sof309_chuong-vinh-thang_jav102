package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@Listeners(TestNGExtentListener.class)
public class RegisterServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest req;
    @Mock
    private HttpServletResponse resp;
    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private RegisterServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        System.setProperty("net.bytebuddy.experimental", "true");
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new RegisterServlet(authService);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(groups = {"regression"}, description = "TC_NG_05: RegisterServlet.doGet và doPost hợp lệ chuyển hướng /login?registered=true")
    public void testDoGetAndDoPostRegisterSuccess() throws Exception {
        servlet.doGet(req, resp);
        verify(req).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(req, resp);

        when(req.getParameter("username")).thenReturn("user01");
        when(req.getParameter("email")).thenReturn("user01@petspa.vn");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("user01", "user01@petspa.vn", "Pass123", "Pass123"))
                .thenReturn(new User(4, "user01", "user01@petspa.vn", "Pass123", "USER", true));

        servlet.doPost(req, resp);

        verify(authService).register("user01", "user01@petspa.vn", "Pass123", "Pass123");
        verify(resp).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: RegisterServlet.doPost khi dữ liệu không hợp lệ forward lại register.jsp kèm error")
    public void testDoPostRegisterValidationFailure() throws Exception {
        when(req.getParameter("username")).thenReturn("ab");
        when(req.getParameter("email")).thenReturn("bad-email");
        when(req.getParameter("password")).thenReturn("123");
        when(req.getParameter("confirmPassword")).thenReturn("456");
        when(authService.register("ab", "bad-email", "123", "456"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập không hợp lệ"));

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tên đăng nhập không hợp lệ");
        verify(req).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }
}
