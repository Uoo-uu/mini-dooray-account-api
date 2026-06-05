package com.nhnacademy.accountapi.filter;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

class RequestLoggingFilterTest {

    LoggingFilter filter = new LoggingFilter();

    @Test
    void doFilter_success() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/users");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);
    }

    @Test
    void doFilter_withQueryString() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/users");
        request.setQueryString("loginId=user");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);
    }
}
