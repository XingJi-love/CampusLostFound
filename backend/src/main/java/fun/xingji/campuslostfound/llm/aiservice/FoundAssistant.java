package fun.xingji.campuslostfound.llm.aiservice;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import fun.xingji.campuslostfound.model.FoundRegisterDto;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "qwenChatModel",
        chatMemoryProvider = "windowChatMemoryProvider")
public interface FoundAssistant {

    //招领登记
    @SystemMessage(fromResource = "/prompt/sys/FoundRegister.md")
    FoundRegisterDto foundRegister(@MemoryId String sessionId, @UserMessage String userMessage);
}
