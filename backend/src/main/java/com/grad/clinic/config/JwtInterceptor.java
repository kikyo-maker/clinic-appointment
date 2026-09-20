package com.grad.clinic.config;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grad.clinic.common.JwtUtil;
import com.grad.clinic.common.Result;
import com.grad.clinic.common.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            writeUnauthorized(response, "未登录");
            return false;
        }
        try {
            DecodedJWT jwt = jwtUtil.verify(auth.substring(7));
            UserContext.CurrentUser user = new UserContext.CurrentUser();
            user.setUserId(jwt.getClaim("userId").asLong());
            user.setUsername(jwt.getClaim("username").asString());
            user.setRole(jwt.getClaim("role").asString());
            user.setRealName(jwt.getClaim("realName").asString());
            UserContext.set(user);
            return true;
        } catch (Exception e) {
            writeUnauthorized(response, "token无效或已过期");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeUnauthorized(HttpServletResponse response, String msg) throws Exception {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new ObjectMapper().writeValueAsString(Result.error(401, msg)));
    }
}
