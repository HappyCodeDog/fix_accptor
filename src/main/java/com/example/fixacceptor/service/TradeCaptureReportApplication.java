package com.example.fixacceptor.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import quickfix.*;
import quickfix.field.*;
import quickfix.fix50sp2.TradeCaptureReport;

@Component
@Slf4j
public class TradeCaptureReportApplication implements Application {

    @Autowired
    private TradeCaptureResponseService responseService;

    @Override
    public void onCreate(SessionID sessionId) {
        log.info("Session created: {}", sessionId);
    }

    @Override
    public void onLogon(SessionID sessionId) {
        log.info("Session logged on: {}", sessionId);
    }

    @Override
    public void onLogout(SessionID sessionId) {
        log.info("Session logged out: {}", sessionId);
    }

    @Override
    public void toAdmin(Message message, SessionID sessionId) {
        log.debug("ToAdmin: {}", message);
    }

    @Override
    public void fromAdmin(Message message, SessionID sessionId) throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, RejectLogon {
        log.debug("FromAdmin: {}", message);
    }

    @Override
    public void toApp(Message message, SessionID sessionId) throws DoNotSend {
        log.debug("ToApp: {}", message);
    }

    @Override
    public void fromApp(Message message, SessionID sessionId) throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, UnsupportedMessageType {
        log.info("Received message: {}", message);
        
        String msgType = message.getHeader().getString(MsgType.FIELD);
        
        if (MsgType.TRADE_CAPTURE_REPORT_REQUEST.equals(msgType)) {
            handleTradeCaptureReportRequest(message, sessionId);
        } else if (MsgType.TRADE_CAPTURE_REPORT.equals(msgType)) {
            handleTradeCaptureReport(message, sessionId);
        } else {
            log.warn("Unsupported message type: {}", msgType);
        }
    }

    private void handleTradeCaptureReportRequest(Message request, SessionID sessionId) {
        try {
            log.info("Processing Trade Capture Report Request from session: {}", sessionId);
            
            // Get request details
            String requestId = request.getString(TradeRequestID.FIELD);
            log.info("Trade Request ID: {}", requestId);
            
            // Generate response from file
            TradeCaptureReport response = responseService.generateResponse(request);
            
            // Send response
            Session.sendToTarget(response, sessionId);
            log.info("Sent Trade Capture Report response for request ID: {}", requestId);
            
        } catch (Exception e) {
            log.error("Error processing Trade Capture Report Request", e);
        }
    }

    private void handleTradeCaptureReport(Message report, SessionID sessionId) {
        try {
            log.info("Received Trade Capture Report from session: {}", sessionId);
            
            // Extract report details for logging
            if (report.isSetField(TradeReportID.FIELD)) {
                String tradeReportId = report.getString(TradeReportID.FIELD);
                log.info("Trade Report ID: {}", tradeReportId);
            }
            
            // For testing purposes, we can optionally send an acknowledgment
            // In a real scenario, you might want to send a TradeCaptureReportAck
            log.info("Trade Capture Report received and processed successfully");
            
        } catch (Exception e) {
            log.error("Error processing Trade Capture Report", e);
        }
    }
}

