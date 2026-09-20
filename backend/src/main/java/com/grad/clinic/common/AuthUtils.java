package com.grad.clinic.common;

public class AuthUtils {

    public static void requireRole(String... roles) {
        String role = UserContext.role();
        if (role == null) {
            throw new BusinessException(401, "未登录");
        }
        for (String r : roles) {
            if (r.equals(role)) {
                return;
            }
        }
        throw new BusinessException(403, "无权限访问");
    }

    public static String role() {
        return UserContext.role();
    }

    public static Long userId() {
        return UserContext.userId();
    }
}
