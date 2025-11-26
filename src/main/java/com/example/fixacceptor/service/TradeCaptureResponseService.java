package com.example.fixacceptor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.fixacceptor.config.FixServerConfig;
import quickfix.Message;
import quickfix.field.*;
import quickfix.fix50sp2.TradeCaptureReport;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class TradeCaptureResponseService {

    @Autowired
    private FixServerConfig config;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public TradeCaptureReport generateResponse(Message request) throws Exception {
        // Read response data from file
        JsonNode responseData = readResponseData();
        
        // Create Trade Capture Report message
        TradeCaptureReport report = new TradeCaptureReport();
        
        // Set header fields
        report.getHeader().setString(MsgType.FIELD, MsgType.TRADE_CAPTURE_REPORT);
        
        // Set body fields from JSON data
        if (responseData.has("TradeReportID")) {
            report.setString(TradeReportID.FIELD, responseData.get("TradeReportID").asText());
        } else {
            report.setString(TradeReportID.FIELD, "TR" + System.currentTimeMillis());
        }
        
        if (responseData.has("TradeReportTransType")) {
            report.setString(TradeReportTransType.FIELD, responseData.get("TradeReportTransType").asText());
        } else {
            report.setString(TradeReportTransType.FIELD, "0"); // New
        }
        
        if (responseData.has("TradeReportType")) {
            report.setString(TradeReportType.FIELD, responseData.get("TradeReportType").asText());
        } else {
            report.setString(TradeReportType.FIELD, "0"); // Submit
        }
        
        if (responseData.has("TradeRequestID")) {
            report.setString(TradeRequestID.FIELD, responseData.get("TradeRequestID").asText());
        } else if (request.isSetField(TradeRequestID.FIELD)) {
            report.setString(TradeRequestID.FIELD, request.getString(TradeRequestID.FIELD));
        }
        
        // Instrument fields
        if (responseData.has("Symbol")) {
            report.setString(Symbol.FIELD, responseData.get("Symbol").asText());
        }
        
        if (responseData.has("SecurityID")) {
            report.setString(SecurityID.FIELD, responseData.get("SecurityID").asText());
        }
        
        if (responseData.has("SecurityIDSource")) {
            report.setString(SecurityIDSource.FIELD, responseData.get("SecurityIDSource").asText());
        }
        
        // Trade fields
        if (responseData.has("LastQty")) {
            report.setDouble(LastQty.FIELD, responseData.get("LastQty").asDouble());
        }
        
        if (responseData.has("LastPx")) {
            report.setDouble(LastPx.FIELD, responseData.get("LastPx").asDouble());
        }
        
        if (responseData.has("TransactTime")) {
            report.setString(TransactTime.FIELD, responseData.get("TransactTime").asText());
        } else {
            // Use current time if not specified
            String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm:ss.SSS"));
            report.setString(TransactTime.FIELD, currentTime);
        }
        
        if (responseData.has("Side")) {
            report.setString(Side.FIELD, responseData.get("Side").asText());
        }
        
        if (responseData.has("OrderQty")) {
            report.setDouble(OrderQty.FIELD, responseData.get("OrderQty").asDouble());
        }
        
        if (responseData.has("Currency")) {
            report.setString(Currency.FIELD, responseData.get("Currency").asText());
        }
        
        // Party fields - simplified implementation
        // Note: PartyID repeating group can be added if needed for specific test scenarios
        // For testing purposes, we'll set NoPartyIDs and basic party info
        // Full repeating group support can be added if needed for specific test scenarios
        if (responseData.has("NoPartyIDs")) {
            int noPartyIDs = responseData.get("NoPartyIDs").asInt();
            report.setInt(NoPartyIDs.FIELD, noPartyIDs);
            
            // Note: Full PartyID repeating group implementation would require
            // more complex QuickFIX/J API usage. For testing, basic fields are sufficient.
            // If full party group support is needed, it can be added later.
            JsonNode partyIDs = responseData.get("PartyIDs");
            if (partyIDs != null && partyIDs.isArray() && partyIDs.size() > 0) {
                // Set first party info as example (simplified for testing)
                JsonNode firstParty = partyIDs.get(0);
                if (firstParty.has("PartyID")) {
                    // For full implementation, use Parties component with repeating groups
                    // This is a simplified version for testing
                    log.debug("PartyID data available but using simplified implementation for testing");
                }
            }
        }
        
        log.info("Generated Trade Capture Report: {}", report);
        return report;
    }

    private JsonNode readResponseData() throws IOException {
        String dataFilePath = config.getDataFile();
        
        // Try classpath first
        java.io.InputStream inputStream = getClass().getClassLoader().getResourceAsStream(dataFilePath);
        if (inputStream != null) {
            try {
                return objectMapper.readTree(inputStream);
            } finally {
                inputStream.close();
            }
        }
        
        // Try as file path
        File dataFile = new File(dataFilePath);
        if (dataFile.exists()) {
            return objectMapper.readTree(dataFile);
        }
        
        log.warn("Response data file not found: {}, using default values", dataFilePath);
        return objectMapper.readTree("{}");
    }
}

