package com.nhnacademy.http.service;

import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.response.HttpResponse;
import com.nhnacademy.http.util.ResponseUtils;

import java.io.PrintWriter;

public class RegisterHttpService implements HttpService {

    @Override
    public void doGet(HttpRequest httpRequest, HttpResponse httpResponse) {

        String responseBody;

        try {
            responseBody = ResponseUtils.tryGetBodyFromFile(httpRequest.getRequestURI());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        String responseHeader = ResponseUtils.createResponseHeader(200, "UTF-8", responseBody.getBytes().length);

        try (PrintWriter writer = httpResponse.getWriter()) {
            writer.write(responseHeader);
            writer.write(responseBody);
            writer.flush();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void doPost(HttpRequest httpRequest, HttpResponse httpResponse) {

        String userId = httpRequest.getParameter("userId");
        String responseHeader = ResponseUtils.createRedirectResponseHeader("/index.html?userId=" + userId);

        try (PrintWriter writer = httpResponse.getWriter()) {
            writer.write(responseHeader);
            writer.flush();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
