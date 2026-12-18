package com.demo.testng;

import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Listeners(TestNGExtentListener.class)
public class LogoutServletTestNG {

    @Mock
    private HttpServletRequest req;
    @Mock
    private HttpServletResponse resp;
    @Mock
    private HttpSession session;

    private AutoCloseable mocks;
    private LogoutServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        System.setProperty("net.bytebuddy.experimental", "true");
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new LogoutServlet();
        when(req.getContextPath()).thenReturn("");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(groups = {"smoke"}, description = "TC_NG_07: LogoutServlet.doGet hủy session và chuyển hướng /login")
    public void testDoGetInvalidatesSessionAndRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(session);

        servlet.doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/login");
    }
}
