package com.jyu.hsqaiagent.controller;

import com.jyu.hsqaiagent.agent.MediaManus;
import com.jyu.hsqaiagent.app.CreationApp;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private CreationApp creationApp;

    @Resource
    private ToolCallback[] allTools;

    @Resource
    private ChatModel dashscopeChatModel;


    /**
     * 同步调用 AI 自媒体内容创作应用
     *
     * @param message
     * @param chatId
     * @return
     */
    @GetMapping("/mediaCreation_app/chat/sync")
    public String doChatWithLoveAppSync(String message, String chatId) {
        return creationApp.doChat(message, chatId);
    }

    /**
     * SSE 流式调用 AI 自媒体内容创作应用
     *
     * @param message
     * @param chatId
     * @return
     */
    @GetMapping(value = "/mediaCreation_app/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatWithLoveAppSSE(String message, String chatId) {
        return creationApp.doChatByStream(message, chatId);
    }

    /**
     * SSE 流式调用 AI 自媒体内容创作应用
     *
     * @param message
     * @param chatId
     * @return
     */
    @GetMapping(value = "/mediaCreation_app/chat/server_sent_event")
    public Flux<ServerSentEvent<String>> doChatWithLoveAppServerSentEvent(String message, String chatId) {
        return creationApp.doChatByStream(message, chatId)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

    /**
     * SSE 流式调用 AI 自媒体内容创作应用
     *
     * @param message
     * @param chatId
     * @return
     */
    @GetMapping(value = "/mediaCreation_app/chat/sse_emitter")
    public SseEmitter doChatWithLoveAppServerSseEmitter(String message, String chatId) {
        // 创建一个超时时间较长的 SseEmitter
        SseEmitter sseEmitter = new SseEmitter(180000L); // 3 分钟超时
        // 获取 Flux 响应式数据流并且直接通过订阅推送给 SseEmitter
        creationApp.doChatByStream(message, chatId)
                .subscribe(chunk -> {
                    try {
                        sseEmitter.send(chunk);
                    } catch (IOException e) {
                        sseEmitter.completeWithError(e);
                    }
                }, sseEmitter::completeWithError, sseEmitter::complete);
        // 返回
        return sseEmitter;
    }

    /**
     * AI 基础对话（支持多轮对话记忆，SSE 流式传输）
     *
     * @param message
     * @param chatId
     * @return
     */
    @GetMapping(value = "/mediaCreation_app/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatWithMediaCreationAppSSE(String message, String chatId) {
        return creationApp.doChatByStream(message, chatId);
    }



    /**
     * 流式调用 Manus 超级智能体
     *
     * @param message
     * @return
     */
    @GetMapping("/manus/chat")
    public SseEmitter doChatWithManus(String message) {
        MediaManus mediaManus = new MediaManus(allTools, dashscopeChatModel);
        return mediaManus.runStream(message);
    }
}
