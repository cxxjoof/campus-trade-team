package com.example.campustrade.config;

import com.example.campustrade.common.Result;
import com.example.campustrade.common.ResultCode;
import com.example.campustrade.common.TokenUtil;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.entity.User;
import com.example.campustrade.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserMapper userMapper;

    public LoginInterceptor(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        if (isPublicPath(path)) {
            return true;
        }

        String token = TokenUtil.resolveToken(request);
        if (isOptionalAuthPath(path)) {
            UserContext.LoginUser loginUser = resolveActiveUser(token);
            if (loginUser != null) {
                UserContext.set(loginUser);
            }
            return true;
        }

        UserContext.LoginUser loginUser = resolveActiveUser(token);
        if (loginUser == null) {
            writeError(response, ResultCode.UNAUTHORIZED);
            return false;
        }
        UserContext.set(loginUser);

        if (path.startsWith("/api/admin") && !UserContext.isAdmin()) {
            writeError(response, ResultCode.FORBIDDEN);
            return false;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean isPublicPath(String path) {
        return "/api/health".equals(path)
                || "/api/users/register".equals(path)
                || "/api/users/login".equals(path);
    }

    private boolean isOptionalAuthPath(String path) {
        if ("/api/categories".equals(path) || path.matches("/api/categories/\\d+")) {
            return true;
        }
        if ("/api/products".equals(path) || "/api/products/search".equals(path)) {
            return true;
        }
        if (path.matches("/api/products/\\d+") || path.matches("/api/products/\\d+/favorite-count")) {
            return true;
        }
        return path.matches("/api/reviews/product/\\d+") || path.matches("/api/reviews/seller/\\d+");
    }

    private UserContext.LoginUser resolveActiveUser(String token) {
        UserContext.LoginUser cached = TokenUtil.getLoginUser(token);
        if (cached == null) {
            return null;
        }
        User user = userMapper.selectById(cached.getUserId());
        if (user == null || !"normal".equals(user.getStatus())) {
            TokenUtil.removeToken(token);
            return null;
        }
        return new UserContext.LoginUser(user.getId(), user.getRole());
    }

    private void writeError(HttpServletResponse response, ResultCode code) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(code)));
    }
}
