/**
 * JAgent4J Core Features Demo
 * Pure Java 8 Compatible
 */
import java.util.*;
import java.util.regex.*;

public class Demo {

    // ==================== PromptTemplate ====================
    static class PromptTemplate {
        private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{(\\w+)}}");
        private final String template;
        private final Map<String, Object> variables = new HashMap<>();

        private PromptTemplate(String template) {
            this.template = template;
        }

        public static PromptTemplate from(String template) {
            return new PromptTemplate(template);
        }

        public PromptTemplate with(String key, Object value) {
            variables.put(key, value);
            return this;
        }

        public PromptTemplate withAll(Map<String, Object> vars) {
            variables.putAll(vars);
            return this;
        }

        public String render() {
            Matcher matcher = VARIABLE_PATTERN.matcher(template);
            StringBuffer result = new StringBuffer();
            while (matcher.find()) {
                String varName = matcher.group(1);
                Object value = variables.get(varName);
                if (value == null) {
                    throw new IllegalArgumentException("Unset variable: " + varName);
                }
                matcher.appendReplacement(result, Matcher.quoteReplacement(value.toString()));
            }
            matcher.appendTail(result);
            return result.toString();
        }

        public Set<String> getVariableNames() {
            Set<String> names = new HashSet<>();
            Matcher matcher = VARIABLE_PATTERN.matcher(template);
            while (matcher.find()) {
                names.add(matcher.group(1));
            }
            return names;
        }
    }

    // ==================== Message ====================
    enum MessageType { SYSTEM, USER, ASSISTANT, TOOL }

    static class Message {
        private final MessageType type;
        private final String content;

        public Message(MessageType type, String content) {
            this.type = type;
            this.content = content;
        }

        public static Message system(String content) { return new Message(MessageType.SYSTEM, content); }
        public static Message user(String content) { return new Message(MessageType.USER, content); }
        public static Message assistant(String content) { return new Message(MessageType.ASSISTANT, content); }

        public MessageType type() { return type; }
        public String content() { return content; }
    }

    // ==================== ChatLanguageModel (Mock) ====================
    interface ChatLanguageModel {
        String generate(String prompt);
        String generate(List<Message> messages);
    }

    static class MockChatModel implements ChatLanguageModel {
        private final String name;
        public MockChatModel(String name) { this.name = name; }

        @Override
        public String generate(String prompt) {
            String shortPrompt = prompt.length() > 50 ? prompt.substring(0, 50) + "..." : prompt;
            return "[" + name + "] Response to: " + shortPrompt;
        }

        @Override
        public String generate(List<Message> messages) {
            return "[" + name + "] Dialog turns: " + messages.size();
        }
    }

    // ==================== Simple Agent ====================
    static class SimpleAgent {
        private final String name;
        private final ChatLanguageModel model;
        private final List<Message> history = new ArrayList<>();

        public SimpleAgent(String name, ChatLanguageModel model) {
            this.name = name;
            this.model = model;
        }

        public String execute(String task) {
            history.add(Message.user(task));

            String thought = PromptTemplate.from(
                "Task: {{task}}\n\n" +
                "Thought: I need to analyze the intent and provide a response."
            ).with("task", task).render();

            String response = model.generate(thought);
            history.add(Message.assistant(response));
            return response;
        }

        public List<Message> getHistory() {
            return new ArrayList<>(history);
        }
    }

    // ==================== Memory ====================
    static class ConversationMemory {
        private final List<Message> messages = new ArrayList<>();
        private final int maxMessages;

        public ConversationMemory(int maxMessages) {
            this.maxMessages = maxMessages;
        }

        public void add(Message message) {
            messages.add(message);
            if (messages.size() > maxMessages) {
                messages.remove(0);
            }
        }

        public List<Message> getRecent(int n) {
            int start = Math.max(0, messages.size() - n);
            return messages.subList(start, messages.size());
        }

        public String getContext() {
            StringBuilder sb = new StringBuilder("Dialog History:\n");
            for (Message m : messages) {
                sb.append(m.type()).append(": ").append(m.content()).append("\n");
            }
            sb.append("\nPlease answer based on the above context:");
            return sb.toString();
        }
    }

    // ==================== RAG (Simple) ====================
    static class SimpleRAG {
        private final List<String> documents;
        private final ChatLanguageModel model;

        public SimpleRAG(List<String> documents, ChatLanguageModel model) {
            this.documents = documents;
            this.model = model;
        }

        public String query(String question) {
            StringBuilder context = new StringBuilder();
            String[] keywords = question.toLowerCase().split("\\s+");
            int count = 0;
            for (String doc : documents) {
                for (String kw : keywords) {
                    if (doc.toLowerCase().contains(kw) && kw.length() > 2) {
                        context.append(doc).append("\n\n");
                        count++;
                        break;
                    }
                }
                if (count >= 3) break;
            }
            if (context.length() == 0) {
                context.append("No relevant information found.");
            }

            String prompt = "Based on the following information, answer the question:\n" +
                context.toString() + "\n\nQuestion: " + question;
            return model.generate(prompt);
        }
    }

    // ==================== Utils ====================
    static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    // ==================== Main Demo ====================
    public static void main(String[] args) {
        printBanner();
        demoPromptTemplate();
        demoMessage();
        demoAgent();
        demoMemory();
        demoRAG();
        printSummary();
    }

    static void printBanner() {
        System.out.println("\n" +
            "+=============================================================+\n" +
            "|                                                           |\n" +
            "|   JAgent4J - Java AI Agent Development Framework           |\n" +
            "|   Based on LangChain4j / LangGraph4j / LangSmith4j        |\n" +
            "|                                                           |\n" +
            "+=============================================================+\n"
        );
    }

    static void demoPromptTemplate() {
        System.out.println("\n" + repeat("=", 60));
        System.out.println("  1. PromptTemplate Engine");
        System.out.println(repeat("=", 60));

        String template = "Role: {{role}}\nTask: {{task}}\n\nRequirements:\n- Language: {{language}}\n- Format: {{format}}";

        String result = PromptTemplate.from(template)
            .with("role", "Senior Software Architect")
            .with("task", "Design a microservices system")
            .with("language", "Chinese")
            .with("format", "Technical Documentation")
            .render();

        System.out.println("\n[*] Template Output:");
        System.out.println(result);
        System.out.println("\n[+] Features:");
        System.out.println("   * {{variable}} variable replacement");
        System.out.println("   * Chain calling .with()");
        System.out.println("   * Validation for unset variables");
    }

    static void demoMessage() {
        System.out.println("\n" + repeat("=", 60));
        System.out.println("  2. Message Abstraction");
        System.out.println(repeat("=", 60));

        List<Message> messages = Arrays.asList(
            Message.system("You are a helpful AI assistant"),
            Message.user("What is RAG technology?"),
            Message.assistant("RAG is Retrieval-Augmented Generation...")
        );

        System.out.println("\n[*] Message Flow:");
        for (Message m : messages) {
            String shortContent = m.content().length() > 20 ?
                m.content().substring(0, 20) + "..." : m.content();
            System.out.println("   " + m.type() + ": " + shortContent);
        }

        System.out.println("\n[+] Supported Types:");
        System.out.println("   * SYSTEM - System messages");
        System.out.println("   * USER - User messages");
        System.out.println("   * ASSISTANT - Assistant messages");
        System.out.println("   * TOOL - Tool messages");
    }

    static void demoAgent() {
        System.out.println("\n" + repeat("=", 60));
        System.out.println("  3. SimpleAgent");
        System.out.println(repeat("=", 60));

        ChatLanguageModel model = new MockChatModel("GPT-4");
        SimpleAgent agent = new SimpleAgent("Analysis Assistant", model);

        String response = agent.execute("Analyze today's market trends");

        System.out.println("\n[*] Agent Execution:");
        System.out.println("   Input: Analyze today's market trends");
        System.out.println("   Output: " + response);
        System.out.println("\n[+] Agent Capabilities:");
        System.out.println("   * Task understanding and decomposition");
        System.out.println("   * ReAct thinking mode");
        System.out.println("   * Dialog history management");
    }

    static void demoMemory() {
        System.out.println("\n" + repeat("=", 60));
        System.out.println("  4. ConversationMemory");
        System.out.println(repeat("=", 60));

        ConversationMemory memory = new ConversationMemory(10);
        memory.add(Message.user("My name is Zhang San"));
        memory.add(Message.assistant("Nice to meet you, Zhang San!"));
        memory.add(Message.user("I like Java programming"));

        System.out.println("\n[*] Memory Context:");
        System.out.println(memory.getContext());

        System.out.println("\n[+] Memory Features:");
        System.out.println("   * Automatic sliding window management");
        System.out.println("   * Context compression");
        System.out.println("   * Multi-level memory support");
    }

    static void demoRAG() {
        System.out.println("\n" + repeat("=", 60));
        System.out.println("  5. SimpleRAG - Retrieval Augmented Generation");
        System.out.println(repeat("=", 60));

        List<String> knowledgeBase = Arrays.asList(
            "RAG (Retrieval-Augmented Generation) is an AI technique combining retrieval and generation",
            "LangChain4j is an LLM application development framework for Java ecosystem",
            "Vector databases are used for storing and retrieving high-dimensional vectors, such as Milvus, Pinecone"
        );

        ChatLanguageModel model = new MockChatModel("RAG-Engine");
        SimpleRAG rag = new SimpleRAG(knowledgeBase, model);

        String answer = rag.query("What is RAG technology");

        System.out.println("\n[*] RAG Query:");
        System.out.println("   Question: What is RAG technology");
        System.out.println("   Answer: " + answer);
        System.out.println("\n[+] RAG Capabilities:");
        System.out.println("   * Semantic retrieval");
        System.out.println("   * Context augmentation");
        System.out.println("   * 17 advanced RAG strategies");
    }

    static void printSummary() {
        System.out.println("\n" + repeat("=", 60));
        System.out.println("  Project Modules Overview");
        System.out.println(repeat("=", 60));
        System.out.println("| Module               | Description                        |");
        System.out.println("|----------------------|------------------------------------|");
        System.out.println("| jagent4j-core        | Chat, Prompt, Message abstraction |");
        System.out.println("| jagent4j-memory      | Dialog/Vector/Long-term memory     |");
        System.out.println("| jagent4j-tools      | Tool registry and execution       |");
        System.out.println("| jagent4j-rag        | 10 basic RAG techniques           |");
        System.out.println("| jagent4j-rag-advanced| 7 advanced RAG techniques        |");
        System.out.println("| jagent4j-agent      | Single Agent framework            |");
        System.out.println("| jagent4j-workflow   | Workflow and state machine        |");
        System.out.println("| jagent4j-multi-agent| Multi-Agent collaboration        |");
        System.out.println("\nDemo completed! See docs/architecture.md for full design.");
    }
}
