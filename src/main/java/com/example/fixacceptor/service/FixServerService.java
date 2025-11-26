package com.example.fixacceptor.service;

import com.example.fixacceptor.config.FixServerConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import quickfix.*;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

@Service
@Slf4j
public class FixServerService {

    @Autowired
    private FixServerConfig config;

    @Autowired
    private TradeCaptureReportApplication application;

    private SocketAcceptor acceptor;

    @PostConstruct
    public void start() {
        try {
            String configPath = config.getConfigFile();
            if (!configPath.startsWith("/") && !configPath.contains(":")) {
                // Relative path, try classpath first
                java.io.InputStream configStream = getClass().getClassLoader().getResourceAsStream(configPath);
                if (configStream == null) {
                    configStream = new FileInputStream(configPath);
                }
                SessionSettings settings = new SessionSettings(configStream);
                configStream.close();
                startAcceptor(settings);
            } else {
                SessionSettings settings = new SessionSettings(new FileInputStream(configPath));
                startAcceptor(settings);
            }
        } catch (FileNotFoundException e) {
            log.error("FIX configuration file not found: {}", config.getConfigFile(), e);
            throw new RuntimeException("Failed to start FIX server", e);
        } catch (ConfigError e) {
            log.error("FIX configuration error", e);
            throw new RuntimeException("Failed to start FIX server", e);
        } catch (RuntimeError e) {
            log.error("FIX runtime error", e);
            throw new RuntimeException("Failed to start FIX server", e);
        } catch (Exception e) {
            log.error("Failed to start FIX server", e);
            throw new RuntimeException("Failed to start FIX server", e);
        }
    }

    private void startAcceptor(SessionSettings settings) throws ConfigError, RuntimeError {
        FileStoreFactory fileStoreFactory = new FileStoreFactory(settings);
        FileLogFactory fileLogFactory = new FileLogFactory(settings);
        MessageFactory messageFactory = new DefaultMessageFactory();

        acceptor = new SocketAcceptor(application, fileStoreFactory, settings, fileLogFactory, messageFactory);
        acceptor.start();
        log.info("FIX Acceptor Server started successfully on port {}", getPort(settings));
    }

    @PreDestroy
    public void stop() {
        if (acceptor != null) {
            log.info("Stopping FIX Acceptor Server...");
            acceptor.stop();
            log.info("FIX Acceptor Server stopped");
        }
    }

    private int getPort(SessionSettings settings) {
        try {
            // Try to get port from session settings
            java.util.Iterator<SessionID> sessions = settings.sectionIterator();
            if (sessions.hasNext()) {
                SessionID sessionId = sessions.next();
                return settings.getInt(sessionId, "SocketAcceptPort");
            }
            // Fallback: try default section
            return settings.getInt("SocketAcceptPort");
        } catch (ConfigError | FieldConvertError e) {
            return 9876; // default port
        }
    }
}

