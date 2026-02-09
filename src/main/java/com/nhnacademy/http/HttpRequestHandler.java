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

package com.nhnacademy.http;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.util.Objects;

@Slf4j
/* TODO#6 Java에서 Thread는 implements Runnable or extends Thread를 이용해서 Thread를 만들 수 있습니다.
*  implements Runnable을 사용하여 구현 합니다.
*/
public class HttpRequestHandler implements Runnable {
    private final Socket client;

    private final static String CRLF="\r\n";

    public HttpRequestHandler(Socket client) {
        //TODO#7 생성자를 초기화 합니다., cleint null or socket close 되었다면 적절히 Exception을 발생시킵니다.
        if (Objects.isNull(client) || client.isClosed()) {
            throw new IllegalArgumentException("유효하지 않은 소켓입니다.");
        }
        this.client = client;
    }


    public void run() {
        //TODO#8 exercise-simple-http-server-step1을 참고 하여 구현 합니다.
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()))
        ) {
            StringBuilder requestBuilder = new StringBuilder();

            while (true) {
                String line = reader.readLine();
                if (Objects.isNull(line) || line.isEmpty()) {
                    break;
                }
                requestBuilder.append(line).append(CRLF);
            }

            String responseBody = "<html><body><h1>hello java</h1></body></html>";

            StringBuilder responseHeader = new StringBuilder();
            responseHeader
                    .append("HTTP/1.0 200 OK").append(CRLF)
                    .append(String.format("Server: HTTP server/0.1%s", CRLF))
                    .append("Content-type: text/html; charset=UTF-8").append(CRLF)
                    .append("Connection: close").append(CRLF)
                    .append("Content-Length: ").append(responseBody.getBytes().length).append(CRLF)
                    .append(CRLF);

            writer.write(responseHeader.toString());
            writer.write(responseBody);
            writer.flush();

        } catch (IOException e) {
            log.error("Error handling client request: {}", e.getMessage());
        } finally {
            try {
                client.close();
            } catch (IOException e) {
                log.error("Error closing client socket: {}", e.getMessage());
            }
        }
    }
}