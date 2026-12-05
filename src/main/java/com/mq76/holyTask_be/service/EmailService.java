package com.mq76.holyTask_be.service;

import java.io.IOException;

public interface EmailService {
    void send(String to, String subject, String plainContent) throws IOException;
}
