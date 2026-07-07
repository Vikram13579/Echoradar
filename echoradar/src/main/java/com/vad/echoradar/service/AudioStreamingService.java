package com.vad.echoradar.service;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;
import org.springframework.web.socket.client.WebSocketClient;

import javax.sound.sampled.*;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.net.URI;
import java.nio.ByteBuffer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AudioStreamingService {

    private TargetDataLine microphone;
    private WebSocketSession pythonDockerSession;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean isRecording = false;

    @PostConstruct
    public void initMicrophoneAndStream() {
        connectToDockerEngine();
        startMicrophoneCapture();
    }

    private void connectToDockerEngine() {
        try {
            WebSocketClient client = new StandardWebSocketClient();

            WebSocketHandler handler = new AbstractWebSocketHandler() {
                @Override
                protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                    System.out.println("VAD Status: " + message.getPayload());
                }
            };

            WebSocketHttpHeaders headers = new WebSocketHttpHeaders();
            URI uri = URI.create("ws://localhost:8000/ws/vad");

            // Use execute() instead of doHandshake() for Spring Boot 3!
            pythonDockerSession = client.execute(handler, headers, uri).get();
            
            System.out.println("Connected to Docker VAD Engine.");
        } catch (Exception e) {
            System.err.println("Failed to connect to Docker pipeline: " + e.getMessage());
        }
    }

    private void startMicrophoneCapture() {
        // Strict WebRTC Format: 16kHz, 16-bit, Mono, Signed, Little-Endian
        AudioFormat format = new AudioFormat(16000.0f, 16, 1, true, false);

        try {
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
            microphone = (TargetDataLine) AudioSystem.getLine(info);
            microphone.open(format);
            microphone.start();
            isRecording = true;

            System.out.println("Spring Boot listening to local hardware microphone...");

            // Run the capture loop in a background thread so it doesn't block the Spring Boot startup
            executor.submit(() -> {
                int frameSize = 960; // 30ms of audio at 16kHz
                byte[] buffer = new byte[frameSize];

                while (isRecording) {
                    int bytesRead = microphone.read(buffer, 0, buffer.length);
                    if (bytesRead > 0 && pythonDockerSession != null && pythonDockerSession.isOpen()) {
                        try {
                            // Stream the raw byte chunk to the Python WebSocket
                            pythonDockerSession.sendMessage(new BinaryMessage(ByteBuffer.wrap(buffer)));
                        } catch (Exception e) {
                            System.err.println("Error sending audio frame: " + e.getMessage());
                        }
                    }
                }
            });

        } catch (LineUnavailableException e) {
            System.err.println("No physical audio device found on this machine.");
        }
    }

    @PreDestroy
    public void cleanup() {
        isRecording = false;
        if (microphone != null) {
            microphone.stop();
            microphone.close();
        }
        executor.shutdown();
    }
}