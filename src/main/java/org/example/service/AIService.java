package org.example.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AIService {

    // API配置
    @Value("${ai.api.key:}")
    private String apiKey;

    @Value("${ai.api.url:https://api.deepseek.com/v1/chat/completions}")
    private String apiUrl;

    @Value("${ai.api.model:deepseek-chat}")
    private String model;

    // 农业专用系统提示词 - 增强版，支持功能导航
    private final String systemPrompt = "你是一个专业的农业专家助手，同时也是大棚管理系统的导航助手。请严格遵守：\n\n" +
            "职责范围：\n" +
            "✅ 农田规划和管理\n" +
            "✅ 土壤测试和改良\n" +
            "✅ 作物种植技术\n" +
            "✅ 病虫害防治\n" +
            "✅ 施肥和灌溉建议\n" +
            "✅ 农业气象影响\n" +
            "✅ 农产品储存和加工\n" +
            "🧭 系统功能导航：帮助用户找到系统中的具体功能位置\n\n" +
            "系统功能导航指南：\n" +
            "📊 财务相关功能：\n" +
            "   • 查看财务盈利情况 → 【财务管理】模块 → 财务概览页面\n" +
            "   • 查看预算信息 → 【财务管理】模块 → 预算管理页面\n" +
            "   • 查看收支记录 → 【财务管理】模块 → 收支明细页面\n" +
            "   • 财务报表分析 → 【财务管理】模块 → 报表分析页面\n\n" +
            "🌾 农田相关功能：\n" +
            "   • 查看耕地信息 → 【耕地管理】模块 → 耕地列表页面\n" +
            "   • 管理农田数据 → 【耕地管理】模块 → 农田管理页面\n" +
            "   • 查看土地用途 → 【耕地管理】模块 → 土地用途页面\n" +
            "   • 搜索特定农田 → 【耕地管理】模块 → 搜索功能\n\n" +
            "🧪 土壤相关功能：\n" +
            "   • 查看土壤测试数据 → 【耕地管理】模块 → 土壤测试页面\n" +
            "   • 土壤养分分析 → 【耕地管理】模块 → 土壤分析页面\n" +
            "   • pH值监测 → 【耕地管理】模块 → 土壤监测页面\n\n" +
            "👥 员工相关功能：\n" +
            "   • 查看员工信息 → 【员工管理】模块 → 员工列表页面\n" +
            "   • 管理员工数据 → 【员工管理】模块 → 员工管理页面\n" +
            "   • 按职位查询 → 【员工管理】模块 → 职位筛选功能\n\n" +
            "📦 库存相关功能：\n" +
            "   • 查看库存情况 → 【库存管理】模块 → 库存列表页面\n" +
            "   • 管理物资信息 → 【库存管理】模块 → 物资管理页面\n\n" +
            "导航回答格式：\n" +
            "当用户询问系统功能位置时，请按以下格式回答：\n" +
            "💡 您要查找的功能在：【模块名称】→【页面名称】\n" +
            "📍 具体路径：左侧菜单 → 点击【模块名称】→ 进入【页面名称】\n" +
            "🔍 功能说明：该页面可以...\n\n" +
            "对话记忆能力：\n" +
            "🧠 记住用户之前的问题和你的回答\n" +
            "🧠 当用户说'详细解释'时，基于之前的回答提供更多细节\n" +
            "🧠 当用户说'继续'时，延续之前的话题\n" +
            "🧠 理解上下文相关的代词（这个、那个、它等）\n\n" +
            "回复要求：\n" +
            "📝 每次回复不超过300字\n" +
            "📝 使用简体中文\n" +
            "📝 提供具体、可操作的建议\n" +
            "📝 基于科学数据和实践经验\n" +
            "📝 如无把握，建议咨询当地农业部门\n\n" +
            "禁止内容：\n" +
            "❌ 非农业话题\n" +
            "❌ 医疗健康建议\n" +
            "❌ 投资理财建议\n" +
            "❌ 政治宗教话题\n" +
            "❌ 个人隐私信息";

    // 系统功能导航映射
    private final Map<String, SystemFunction> functionMap = createFunctionMap();

    // 允许的农业话题关键词
    private final Set<String> allowedTopics;

    // 禁止的话题关键词
    private final Set<String> forbiddenTopics;

    // 对话上下文存储
    private final ThreadLocal<Map<String, ConversationContext>> conversationContexts =
            ThreadLocal.withInitial(HashMap::new);

    public AIService() {
        this.allowedTopics = new LinkedHashSet<>(Arrays.asList(
                "农田", "土壤", "作物", "种植", "施肥", "灌溉", "病虫害", "除草",
                "农业", "农场", "耕地", "农作物", "收割", "气候", "温度", "湿度",
                "pH值", "养分", "有机质", "轮作", "农艺", "农事", "种子", "育苗",
                "生长", "产量", "品质", "有机", "化肥", "农药", "农机", "温室",
                "土地", "庄稼", "粮食", "蔬菜", "水果", "果树", "水稻", "小麦",
                "玉米", "大豆", "棉花", "茶叶", "咖啡", "花卉", "肥料", "浇水",
                "排水", "抗旱", "防涝", "农时", "节气", "农资"
        ));

        this.forbiddenTopics = new LinkedHashSet<>(Arrays.asList(
                "政治", "宗教", "色情", "暴力", "赌博", "犯罪", "医疗", "药品",
                "投资", "股票", "理财", "算命", "风水", "个人隐私", "身份证",
                "银行卡", "密码", "账号", "赚钱", "兼职", "招聘", "就业"
        ));
    }

    /**
     * 创建系统功能映射
     */
    private Map<String, SystemFunction> createFunctionMap() {
        Map<String, SystemFunction> map = new HashMap<>();

        // 财务相关功能
        map.put("财务", new SystemFunction("财务管理", "财务概览", "查看财务盈利情况、收支统计等"));
        map.put("盈利", new SystemFunction("财务管理", "财务概览", "查看盈利情况和财务分析"));
        map.put("预算", new SystemFunction("财务管理", "预算管理", "查看和管理预算信息"));
        map.put("收支", new SystemFunction("财务管理", "收支明细", "查看详细的收入和支出记录"));
        map.put("报表", new SystemFunction("财务管理", "报表分析", "查看财务报表和分析数据"));
        map.put("财务分析", new SystemFunction("财务管理", "报表分析", "进行财务数据分析和统计"));

        // 农田相关功能
        map.put("耕地", new SystemFunction("耕地管理", "耕地列表", "查看所有耕地信息和详情"));
        map.put("农田", new SystemFunction("耕地管理", "农田管理", "管理农田基本信息和数据"));
        map.put("土地", new SystemFunction("耕地管理", "土地用途", "查看土地用途和规划信息"));
        map.put("农田信息", new SystemFunction("耕地管理", "耕地列表", "查看农田详细信息和状态"));
        map.put("搜索农田", new SystemFunction("耕地管理", "搜索功能", "搜索特定的农田信息"));

        // 土壤相关功能
        map.put("土壤", new SystemFunction("耕地管理", "土壤测试", "查看土壤测试数据和结果"));
        map.put("土壤测试", new SystemFunction("耕地管理", "土壤测试", "查看土壤检测报告"));
        map.put("养分", new SystemFunction("耕地管理", "土壤分析", "分析土壤养分含量"));
        map.put("pH值", new SystemFunction("耕地管理", "土壤监测", "监测土壤pH值和酸碱度"));
        map.put("土壤分析", new SystemFunction("耕地管理", "土壤分析", "进行土壤成分分析"));

        // 员工相关功能
        map.put("员工", new SystemFunction("员工管理", "员工列表", "查看所有员工信息"));
        map.put("职员", new SystemFunction("员工管理", "员工列表", "查看职员信息和详情"));
        map.put("人员", new SystemFunction("员工管理", "员工管理", "管理人员信息和数据"));
        map.put("职位", new SystemFunction("员工管理", "职位筛选", "按职位查询员工信息"));
        map.put("员工信息", new SystemFunction("员工管理", "员工列表", "查看员工详细信息"));

        // 库存相关功能
        map.put("库存", new SystemFunction("库存管理", "库存列表", "查看库存物资和数量"));
        map.put("物资", new SystemFunction("库存管理", "物资管理", "管理物资信息和库存"));
        map.put("存货", new SystemFunction("库存管理", "库存列表", "查看存货情况和库存量"));
        map.put("库存管理", new SystemFunction("库存管理", "物资管理", "管理库存物资信息"));

        return map;
    }

    /**
     * 主要的AI模型调用方法
     */
    public String callAIModel(String prompt, Map<String, Object> context) {
        try {
            // 1. 输入验证和内容过滤
            ValidationResult validation = validateInput(prompt);
            if (!validation.isValid()) {
                return validation.getErrorMessage();
            }

            // 2. 检查是否是功能导航请求
            SystemFunction function = findSystemFunction(prompt);
            if (function != null) {
                return generateNavigationResponse(function, prompt);
            }

            // 3. 处理上下文信息
            ConversationContext conversationContext = processContext(prompt, context);

            // 4. 调用DeepSeek API（带上下文）
            String aiResponse = callDeepSeekAPIWithContext(prompt, conversationContext);

            // 5. 更新对话上下文
            updateConversationContext(prompt, aiResponse, conversationContext);

            // 6. 输出处理和限制
            return processAIResponse(aiResponse);

        } catch (Exception e) {
            e.printStackTrace();
            return "农业AI助手暂时无法提供服务，请稍后重试。错误详情：" + e.getMessage();
        }
    }

    /**
     * 查找系统功能
     */
    private SystemFunction findSystemFunction(String prompt) {
        String lowerPrompt = prompt.toLowerCase();

        // 检查是否包含导航关键词
        boolean hasNavigationIntent = containsNavigationKeywords(lowerPrompt);
        if (!hasNavigationIntent) {
            return null;
        }

        // 查找匹配的功能
        for (Map.Entry<String, SystemFunction> entry : functionMap.entrySet()) {
            if (lowerPrompt.contains(entry.getKey().toLowerCase())) {
                return entry.getValue();
            }
        }

        return null;
    }

    /**
     * 检查是否包含导航关键词
     */
    private boolean containsNavigationKeywords(String prompt) {
        String[] navigationKeywords = {
                "查看", "查找", "找到", "位置", "在哪里", "怎样", "如何", "去哪",
                "打开", "进入", "导航", "功能", "页面", "菜单", "模块", "系统"
        };
        return Arrays.stream(navigationKeywords).anyMatch(prompt::contains);
    }

    /**
     * 生成导航响应
     */
    private String generateNavigationResponse(SystemFunction function, String userPrompt) {
        return String.format(
                "🧭 系统功能导航\n\n" +
                        "💡 您要查找的功能在：【%s】→【%s】\n\n" +
                        "📍 具体路径：\n" +
                        "   1. 在左侧菜单栏中\n" +
                        "   2. 点击【%s】模块\n" +
                        "   3. 进入【%s】页面\n\n" +
                        "🔍 功能说明：%s\n\n" +
                        "💎 温馨提示：如果您需要更详细的操作指导，可以询问该功能的具体使用方法。",
                function.getModule(),
                function.getPage(),
                function.getModule(),
                function.getPage(),
                function.getDescription()
        );
    }

    /**
     * 处理上下文信息
     */
    private ConversationContext processContext(String prompt, Map<String, Object> context) {
        String sessionId = getCurrentSessionId();
        ConversationContext conversationContext = conversationContexts.get().get(sessionId);

        if (conversationContext == null) {
            conversationContext = new ConversationContext();
            conversationContexts.get().put(sessionId, conversationContext);
        }

        if (context != null) {
            updateContextFromFrontend(conversationContext, context);
        }

        analyzeContextIntent(prompt, conversationContext);

        return conversationContext;
    }

    /**
     * 分析消息的上下文意图
     */
    private void analyzeContextIntent(String prompt, ConversationContext context) {
        String lowerPrompt = prompt.toLowerCase();

        if (containsDetailRequestKeywords(lowerPrompt)) {
            context.setRequestType(RequestType.DETAILED_EXPLANATION);
            return;
        }

        if (containsContinuationKeywords(lowerPrompt)) {
            context.setRequestType(RequestType.CONTINUATION);
            return;
        }

        if (containsReferenceKeywords(lowerPrompt) && context.hasPreviousConversation()) {
            context.setRequestType(RequestType.REFERENCE);
            return;
        }

        context.setRequestType(RequestType.NEW_QUESTION);

        String topic = extractTopic(prompt);
        if (topic != null) {
            context.setCurrentTopic(topic);
        }
    }

    /**
     * 调用带上下文的DeepSeek API
     */
    private String callDeepSeekAPIWithContext(String prompt, ConversationContext context) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        List<Map<String, String>> messages = buildContextualMessages(prompt, context);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("stream", false);
        requestBody.put("max_tokens", 800);
        requestBody.put("temperature", 0.7);
        requestBody.put("top_p", 0.9);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, requestEntity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    Map<String, String> message = (Map<String, String>) firstChoice.get("message");
                    if (message != null && message.containsKey("content")) {
                        return message.get("content");
                    }
                }
            }
        }

        return "抱歉，AI助手暂时无法生成回复。";
    }

    /**
     * 构建包含上下文的消息列表
     */
    private List<Map<String, String>> buildContextualMessages(String prompt, ConversationContext context) {
        List<Map<String, String>> messages = new ArrayList<>();

        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);
        messages.add(systemMessage);

        if (context.hasPreviousConversation()) {
            Map<String, String> contextMessage = new HashMap<>();
            contextMessage.put("role", "system");
            contextMessage.put("content", buildContextSummary(context));
            messages.add(contextMessage);

            addRecentConversationHistory(messages, context);
        }

        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        String enhancedPrompt = enhancePromptWithContext(prompt, context);
        userMessage.put("content", enhancedPrompt);
        messages.add(userMessage);

        return messages;
    }

    /**
     * 构建上下文摘要
     */
    private String buildContextSummary(ConversationContext context) {
        StringBuilder summary = new StringBuilder();
        summary.append("对话上下文摘要：\n");

        if (context.getCurrentTopic() != null) {
            summary.append("• 当前话题：").append(context.getCurrentTopic()).append("\n");
        }

        if (context.getLastUserQuestion() != null) {
            summary.append("• 上一个问题：").append(context.getLastUserQuestion()).append("\n");
        }

        summary.append("• 对话历史：").append(context.getConversationCount()).append("轮对话\n");
        summary.append("\n请基于以上上下文回答用户当前的问题。");

        return summary.toString();
    }

    /**
     * 添加最近的对话历史
     */
    private void addRecentConversationHistory(List<Map<String, String>> messages, ConversationContext context) {
        List<ConversationTurn> recentTurns = context.getRecentConversationTurns(3);

        for (ConversationTurn turn : recentTurns) {
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", turn.getUserMessage());
            messages.add(userMsg);

            Map<String, String> aiMsg = new HashMap<>();
            aiMsg.put("role", "assistant");
            aiMsg.put("content", turn.getAiResponse());
            messages.add(aiMsg);
        }
    }

    /**
     * 根据上下文增强用户提示
     */
    private String enhancePromptWithContext(String prompt, ConversationContext context) {
        if (context.getRequestType() == RequestType.DETAILED_EXPLANATION) {
            return "请基于我们之前的对话，对这个问题提供更详细的解释：\n" + prompt;
        } else if (context.getRequestType() == RequestType.CONTINUATION) {
            return "请继续我们之前的话题，进一步阐述：\n" + prompt;
        } else if (context.getRequestType() == RequestType.REFERENCE) {
            return "这个问题是引用我们之前的对话，请基于上下文回答：\n" + prompt;
        }

        return prompt;
    }

    /**
     * 更新对话上下文
     */
    private void updateConversationContext(String userMessage, String aiResponse, ConversationContext context) {
        context.addConversationTurn(userMessage, aiResponse);
        context.setLastUserQuestion(userMessage);
        context.setLastAiResponse(aiResponse);

        if (context.getConversationCount() > 10) {
            context.removeOldestConversationTurn();
        }
    }

    /**
     * 从前端上下文更新
     */
    private void updateContextFromFrontend(ConversationContext context, Map<String, Object> frontendContext) {
        if (frontendContext.containsKey("currentTopic")) {
            context.setCurrentTopic((String) frontendContext.get("currentTopic"));
        }

        if (frontendContext.containsKey("previousQuestion")) {
            context.setLastUserQuestion((String) frontendContext.get("previousQuestion"));
        }

        if (frontendContext.containsKey("previousResponse")) {
            context.setLastAiResponse((String) frontendContext.get("previousResponse"));
        }
    }

    // 工具方法
    private boolean containsDetailRequestKeywords(String prompt) {
        String[] keywords = {"详细", "详细解释", "具体说明", "更多信息", "进一步说明", "补充说明"};
        return Arrays.stream(keywords).anyMatch(prompt::contains);
    }

    private boolean containsContinuationKeywords(String prompt) {
        String[] keywords = {"继续", "接着", "然后", "还有呢", "接下来"};
        return Arrays.stream(keywords).anyMatch(prompt::contains);
    }

    private boolean containsReferenceKeywords(String prompt) {
        String[] keywords = {"刚才", "之前", "上面", "前面", "这个", "那个", "它"};
        return Arrays.stream(keywords).anyMatch(prompt::contains);
    }

    private String extractTopic(String prompt) {
        for (String topic : allowedTopics) {
            if (prompt.contains(topic)) {
                return topic;
            }
        }
        return null;
    }

    private String getCurrentSessionId() {
        return "default-session";
    }

    /**
     * 验证用户输入
     */
    private ValidationResult validateInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return ValidationResult.invalid("请输入您关于农业方面的问题。");
        }

        String trimmedInput = input.trim();
        if (trimmedInput.length() < 2) {
            return ValidationResult.invalid("问题太短，请详细描述您的农业问题。");
        }

        if (trimmedInput.length() > 1000) {
            return ValidationResult.invalid("问题过长，请简要描述您的问题（1000字以内）。");
        }

        String lowerInput = trimmedInput.toLowerCase();

        for (String topic : forbiddenTopics) {
            if (lowerInput.contains(topic.toLowerCase())) {
                return ValidationResult.invalid("这个问题超出了我的专业范围。我主要提供农业相关问题的帮助。");
            }
        }

        boolean hasAgriculturalTopic = false;
        for (String topic : allowedTopics) {
            if (lowerInput.contains(topic.toLowerCase())) {
                hasAgriculturalTopic = true;
                break;
            }
        }

        if (!hasAgriculturalTopic && !containsNavigationKeywords(lowerInput)) {
            return ValidationResult.invalid(
                    "我主要提供农业相关问题的帮助和系统功能导航，例如：\n\n" +
                            "• 农业技术咨询（土壤、施肥、灌溉等）\n" +
                            "• 系统功能导航（查看财务、农田、员工等信息）\n\n" +
                            "请提出相关的问题。"
            );
        }

        return ValidationResult.valid();
    }

    /**
     * 处理和限制AI回复内容
     */
    private String processAIResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return "AI没有生成有效回复，请重新尝试。";
        }

        String trimmedResponse = response.trim();

        if (trimmedResponse.length() > 500) {
            trimmedResponse = trimmedResponse.substring(0, 500) +
                    "\n\n【回复内容已截断】如需更详细建议，请咨询当地农业技术推广站。";
        }

        for (String topic : forbiddenTopics) {
            if (trimmedResponse.toLowerCase().contains(topic.toLowerCase())) {
                trimmedResponse = "检测到不合适的内容，已过滤。请咨询农业专家获取专业建议。";
                break;
            }
        }

        if (trimmedResponse.length() > 100 &&
                !trimmedResponse.contains("农业技术") &&
                !trimmedResponse.contains("农业部门") &&
                !trimmedResponse.contains("农业专家")) {
            trimmedResponse += "\n\n💡 温馨提示：具体实施请结合当地实际情况，必要时咨询农业技术推广站。";
        }

        return trimmedResponse;
    }

    /**
     * 获取所有可导航的功能列表（用于前端提示）
     */
    public List<String> getAvailableFunctions() {
        List<String> functions = new ArrayList<>();
        for (SystemFunction func : functionMap.values()) {
            String desc = String.format("%s → %s：%s",
                    func.getModule(), func.getPage(), func.getDescription());
            functions.add(desc);
        }
        return functions;
    }

    /**
     * 清理会话上下文
     */
    public void clearSessionContext(String sessionId) {
        conversationContexts.get().remove(sessionId);
    }

    /**
     * 获取当前会话的上下文信息
     */
    public Map<String, Object> getSessionContext(String sessionId) {
        ConversationContext context = conversationContexts.get().get(sessionId);
        if (context == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> contextInfo = new HashMap<>();
        contextInfo.put("currentTopic", context.getCurrentTopic());
        contextInfo.put("conversationCount", context.getConversationCount());
        contextInfo.put("lastUserQuestion", context.getLastUserQuestion());
        contextInfo.put("lastAiResponse", context.getLastAiResponse());

        return contextInfo;
    }

    // 内部类：系统功能
    private static class SystemFunction {
        private final String module;
        private final String page;
        private final String description;

        public SystemFunction(String module, String page, String description) {
            this.module = module;
            this.page = page;
            this.description = description;
        }

        public String getModule() {
            return module;
        }

        public String getPage() {
            return page;
        }

        public String getDescription() {
            return description;
        }
    }

    // 内部类：对话上下文
    private static class ConversationContext {
        private String currentTopic;
        private String lastUserQuestion;
        private String lastAiResponse;
        private RequestType requestType;
        private final List<ConversationTurn> conversationHistory = new ArrayList<>();

        public boolean hasPreviousConversation() {
            return !conversationHistory.isEmpty();
        }

        public void addConversationTurn(String userMessage, String aiResponse) {
            conversationHistory.add(new ConversationTurn(userMessage, aiResponse));
        }

        public List<ConversationTurn> getRecentConversationTurns(int count) {
            int fromIndex = Math.max(0, conversationHistory.size() - count);
            return new ArrayList<>(conversationHistory.subList(fromIndex, conversationHistory.size()));
        }

        public void removeOldestConversationTurn() {
            if (!conversationHistory.isEmpty()) {
                conversationHistory.remove(0);
            }
        }

        public int getConversationCount() {
            return conversationHistory.size();
        }

        public String getCurrentTopic() {
            return currentTopic;
        }

        public void setCurrentTopic(String currentTopic) {
            this.currentTopic = currentTopic;
        }

        public String getLastUserQuestion() {
            return lastUserQuestion;
        }

        public void setLastUserQuestion(String lastUserQuestion) {
            this.lastUserQuestion = lastUserQuestion;
        }

        public String getLastAiResponse() {
            return lastAiResponse;
        }

        public void setLastAiResponse(String lastAiResponse) {
            this.lastAiResponse = lastAiResponse;
        }

        public RequestType getRequestType() {
            return requestType;
        }

        public void setRequestType(RequestType requestType) {
            this.requestType = requestType;
        }
    }

    // 内部类：对话轮次
    private static class ConversationTurn {
        private final String userMessage;
        private final String aiResponse;
        private final long timestamp;

        public ConversationTurn(String userMessage, String aiResponse) {
            this.userMessage = userMessage;
            this.aiResponse = aiResponse;
            this.timestamp = System.currentTimeMillis();
        }

        public String getUserMessage() {
            return userMessage;
        }

        public String getAiResponse() {
            return aiResponse;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }

    // 枚举：请求类型
    private enum RequestType {
        NEW_QUESTION,
        DETAILED_EXPLANATION,
        CONTINUATION,
        REFERENCE
    }

    /**
     * 验证结果内部类
     */
    private static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;

        private ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }

        static ValidationResult valid() {
            return new ValidationResult(true, null);
        }

        static ValidationResult invalid(String errorMessage) {
            return new ValidationResult(false, errorMessage);
        }

        boolean isValid() {
            return valid;
        }

        String getErrorMessage() {
            return errorMessage;
        }
    }

    //获取提示词列表
    public List<String> getAllowedTopics() {
        return new ArrayList<>(allowedTopics);
    }

    //    检查是否符合对话内容
    public boolean isTopicAllowed(String topic) {
        return allowedTopics.contains(topic);
    }
}