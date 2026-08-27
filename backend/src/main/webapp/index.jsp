<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // 后端为纯 API 服务,无页面;访问根路径时跳转到前端(dev server 8080)
    response.sendRedirect("http://localhost:8080");
%>
