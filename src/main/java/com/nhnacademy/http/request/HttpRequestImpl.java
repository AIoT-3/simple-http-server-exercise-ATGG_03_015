/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.http.request;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class HttpRequestImpl implements HttpRequest {
    /* TODO#2 HttpRequest를 구현 합니다.
    *  test/java/com/nhnacademy/http/request/HttpRequestImplTest TestCode를 실행하고 검증 합니다.
    */

    private final Socket client;
    private final Map<String, String> headerMap = new HashMap<>();
    private final Map<String, String> parameterMap = new HashMap<>();
    private final Map<String, Object> attributeMap = new HashMap<>();

    public HttpRequestImpl(Socket client) {
        if (Objects.isNull(client)){
            throw new IllegalArgumentException("client가 null입니다.");
        }
        this.client = client;
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String requestLine = reader.readLine();
            if (Objects.isNull(requestLine) || requestLine.isEmpty()) {
                throw new IllegalArgumentException("Request가 비어있습니다.");
            }

            String[] firstLineParts = requestLine.split(" ");
            headerMap.put("method", firstLineParts[0]);
            headerMap.put("protocol", firstLineParts[2]);

            String[] uriParts = firstLineParts[1].split("\\?", 2);
            headerMap.put("uri", uriParts[0]);

            if (uriParts.length > 1) {
                String[] params = uriParts[1].split("&");
                for (String param : params) {
                    String[] keyValue = param.split("=", 2);
                    if (keyValue.length == 2) {
                        parameterMap.put(keyValue[0], keyValue[1]);
                    }
                }
            }

            String line;
            while (Objects.nonNull(line = reader.readLine()) && !line.isEmpty()) {
                String[] headerParts = line.split(": ");
                if (headerParts.length == 2) {
                    headerMap.put(headerParts[0], headerParts[1]);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getMethod() {
        return headerMap.get("method");
    }

    @Override
    public String getParameter(String name) {
        return parameterMap.get(name);
    }

    @Override
    public Map<String, String> getParameterMap() {
        return parameterMap;
    }

    @Override
    public String getHeader(String name) {
        return headerMap.get(name);
    }

    @Override
    public void setAttribute(String name, Object o) {
        attributeMap.put(name, o);
    }

    @Override
    public Object getAttribute(String name) {
        return attributeMap.get(name);
    }

    @Override
    public String getRequestURI() {
        return headerMap.get("uri");
    }
}
