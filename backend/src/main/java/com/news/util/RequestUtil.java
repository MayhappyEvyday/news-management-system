package com.news.util;

import javax.servlet.http.HttpServletRequest;

public class RequestUtil {
    
    /**
     * 从Request中获取userId，支持多种类型转换
     */
    public static Long getUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj == null) {
            return null;
        }
        if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        } else if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof Number) {
            return ((Number) userIdObj).longValue();
        } else {
            try {
                return Long.parseLong(userIdObj.toString());
            } catch (Exception e) {
                return null;
            }
        }
    }
    
    /**
     * 从Request中获取role
     */
    public static String getRole(HttpServletRequest request) {
        Object roleObj = request.getAttribute("role");
        return roleObj != null ? roleObj.toString() : null;
    }
}

