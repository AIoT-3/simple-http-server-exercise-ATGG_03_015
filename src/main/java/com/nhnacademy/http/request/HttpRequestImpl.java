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
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class HttpRequestImpl implements HttpRequest {

    private final Socket client;

    private final Map<String,Object> headerMap = new HashMap<>();
    private final Map<String,Object> attributeMap = new HashMap<>();
    private static final String KEY_HTTP_METHOD = "HTTP-METHOD";
    private static final String KEY_QUERY_PARAM_MAP = "HTTP-QUERY-PARAM-MAP";
    private static final String KEY_REQUEST_PATH="HTTP-REQUEST-PATH";
    private static final String HEADER_DELIMER=":";

    public HttpRequestImpl(Socket socket) {
        this.client = socket;
        initialize();
    }

    private void initialize() {

        try{
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(client.getInputStream()));

            while (true) {
                String line = bufferedReader.readLine();
                log.debug("line:{}", line);

                if (isFirstLine(line)) {
                    parseHttpRequestInfo(line);
                } else if (isEndLine(line)) {
                    break;
                }else{
                    parseHeader(line);
                }
            }

            if (getMethod().equalsIgnoreCase("POST")) {
                String contentLengthHeader = getHeader("Content-Length");
                if (Objects.nonNull(contentLengthHeader) && !contentLengthHeader.equals("null")) {
                    int contentLength = Integer.parseInt(contentLengthHeader);
                    char[] buffer = new char[contentLength];
                    int readCount = bufferedReader.read(buffer, 0, contentLength);
                    if (readCount > 0) {
                        parseBody(new String(buffer, 0, readCount));
                    }
                }
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

    }
    @Override
    public String getMethod() {
        return String.valueOf(headerMap.get(KEY_HTTP_METHOD));
    }
    @Override
    public String getParameter(String name) {
        return String.valueOf(getParameterMap().get(name));
    }

    @Override
    public Map<String, String> getParameterMap() {
        return (Map<String, String>) headerMap.get(KEY_QUERY_PARAM_MAP);
    }

    @Override
    public String getHeader(String name) {
        return String.valueOf(headerMap.get(name));
    }
    @Override
    public void setAttribute(String name, Object o) {
        attributeMap.put(name,o);
    }
    @Override
    public Object getAttribute(String name) {
        return attributeMap.get(name);
    }
    @Override
    public String getRequestURI() {
        return String.valueOf(headerMap.get(KEY_REQUEST_PATH));
    }

    private boolean isFirstLine(String line){
        if(Objects.isNull(line)){
            return false;
        }
        return line.toUpperCase().contains("GET") || line.toUpperCase().contains("POST");
    }

    private boolean isEndLine(String s) {
        return Objects.isNull(s) || s.isEmpty();
    }

    private void parseHeader(String s){
        String[] hStr = s.split(HEADER_DELIMER);
        String key = hStr[0].trim();
        String value = hStr[1].trim();

        if (value.contains(";")) {
            String[] values = value.split(";");
            value = values[0].trim();
            String[] parts = values[1].split("=");
            if (parts.length == 2) {
                String charsetKey = parts[0].trim();
                String charsetValue = parts[1].trim();
                headerMap.put(charsetKey, charsetValue);
            }
        }

        if(!key.isEmpty()) {
            headerMap.put(key, value);
        }
    }

    private void parseBody(String s) {
        Map<String, String> parameterMap = getParameterMap();
        String[] attr = s.split("&");
        parseParameter(attr, "=", parameterMap);
    }

    private void parseHttpRequestInfo(String s) {
        String arr[] = s.split(" ");
        //http method parse
        if (arr.length > 0) {
            headerMap.put(KEY_HTTP_METHOD, s.split(" ")[0]);
        }
        //query parameter parse
        if (arr.length > 2) {
            Map<String, String> queryMap = new HashMap<>();
            int questionIndex = arr[1].indexOf("?");
            String httpRequestPath;

            if(questionIndex>0){
                httpRequestPath = arr[1].substring(0, questionIndex);
            }else{
                httpRequestPath = arr[1];
            }

            String queryString = arr[1].substring(questionIndex + 1, arr[1].length());

            if (!httpRequestPath.equals(queryString)) {
                String[] qarr = queryString.split("&");
                parseParameter(qarr, "=", queryMap);
            }

            //path 설정
            headerMap.put(KEY_REQUEST_PATH, httpRequestPath);

            //queryMap 설정
            headerMap.put(KEY_QUERY_PARAM_MAP, queryMap);
        }
    }

    private void parseParameter(String[] parts, String delimiter, Map<String, String> map) {
        for (String part : parts) {
            String[] keyValue = part.split(delimiter);
            if (keyValue.length == 2) {
                String key = URLDecoder.decode(keyValue[0].trim(), StandardCharsets.UTF_8);
                String value = URLDecoder.decode(keyValue[1].trim(), StandardCharsets.UTF_8);
                map.put(key, value);
            }
        }
    }
}
