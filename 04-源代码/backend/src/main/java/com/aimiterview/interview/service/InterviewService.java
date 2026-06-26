package com.aimiterview.interview.service;

import com.aimiterview.evaluate.entity.Report;
import com.aimiterview.evaluate.service.ReportService;
import com.aimiterview.interview.dto.AnswerDTO;
import com.aimiterview.interview.dto.CreateInterviewDTO;
import com.aimiterview.interview.entity.Interview;
import com.aimiterview.interview.entity.InterviewMessage;
import com.aimiterview.interview.mapper.InterviewMapper;
import com.aimiterview.interview.mapper.InterviewMessageMapper;
import com.aimiterview.position.entity.Position;
import com.aimiterview.position.mapper.PositionMapper;
import com.aimiterview.questionbank.entity.QuestionBankItem;
import com.aimiterview.questionbank.service.QuestionBankService;
import com.aimiterview.service.AiService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class InterviewService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InterviewService.class);

    private final InterviewMapper interviewMapper;
    private final InterviewMessageMapper messageMapper;
    private final PositionMapper positionMapper;
    private final AiService aiService;
    private final ReportService reportService;
    private final QuestionBankService questionBankService;

    public InterviewService(InterviewMapper interviewMapper, InterviewMessageMapper messageMapper,
                           PositionMapper positionMapper, AiService aiService,
                           ReportService reportService, QuestionBankService questionBankService) {
        this.interviewMapper = interviewMapper;
        this.messageMapper = messageMapper;
        this.positionMapper = positionMapper;
        this.aiService = aiService;
        this.reportService = reportService;
        this.questionBankService = questionBankService;
    }

    private static final String[][] JAVA_EASY = {
            {"什么是Java中的封装？请举例说明。", "1"},
            {"Java中String和StringBuilder有什么区别？", "1"},
            {"什么是接口？接口和抽象类有什么区别？", "1"},
            {"Java中的异常处理机制是什么？", "1"},
            {"什么是泛型？泛型有什么作用？", "1"},
            {"请解释一下Java中的继承和多态。", "1"},
            {"== 和 equals() 有什么区别？", "1"},
            {"什么是final关键字？可以用于哪些地方？", "1"}
    };

    private static final String[][] JAVA_MEDIUM = {
            {"请介绍一下Java中的HashMap原理？", "2"},
            {"什么是线程安全？如何保证线程安全？", "2"},
            {"Spring Boot的自动配置原理是什么？", "2"},
            {"MySQL索引的原理是什么？", "2"},
            {"Redis有哪些数据类型？分别适用什么场景？", "2"},
            {"请介绍一下Spring中IOC和AOP的理解？", "2"},
            {"什么是微服务架构？它有哪些优缺点？", "2"},
            {"请解释一下TCP三次握手的过程？", "2"}
    };

    private static final String[][] JAVA_HARD = {
            {"请详细讲解JVM内存模型，包括各区域的作用和垃圾回收机制。", "3"},
            {"如何设计一个高并发、高可用的分布式系统？", "3"},
            {"请深入分析Java并发包中的AQS框架原理。", "3"},
            {"MySQL的InnoDB存储引擎的事务隔离级别是如何实现的？", "3"},
            {"Redis集群模式下数据一致性如何保证？", "3"},
            {"Spring Cloud Gateway的限流和熔断是如何实现的？", "3"},
            {"Netty的线程模型和内存池机制是怎样的？", "3"},
            {"如何排查和解决Java应用的内存泄漏问题？", "3"}
    };

    private static final String[][] WEB_EASY = {
            {"HTML5有哪些新特性？", "1"},
            {"CSS中display:none和visibility:hidden有什么区别？", "1"},
            {"什么是盒模型？标准盒模型和怪异盒模型有什么区别？", "1"},
            {"JavaScript中let、const和var有什么区别？", "1"},
            {"什么是DOM？如何操作DOM元素？", "1"},
            {"请解释一下CSS的浮动和清除浮动。", "1"},
            {"什么是响应式布局？如何实现？", "1"},
            {"JavaScript中的事件冒泡和事件捕获是什么？", "1"}
    };

    private static final String[][] WEB_MEDIUM = {
            {"请详细讲解Vue的响应式原理？", "2"},
            {"什么是跨域？如何解决跨域问题？", "2"},
            {"Webpack的loader和plugin有什么区别？", "2"},
            {"请解释一下浏览器渲染页面的过程？", "2"},
            {"什么是Promise？async/await的原理是什么？", "2"},
            {"CSS中的BFC是什么？如何触发BFC？", "2"},
            {"前端性能优化有哪些常用手段？", "2"},
            {"请介绍一下TypeScript的类型系统？", "2"}
    };

    private static final String[][] WEB_HARD = {
            {"请深入分析Vue3的Composition API和响应式系统源码。", "3"},
            {"如何设计一个前端微前端架构？", "3"},
            {"请讲解Vite的预构建（pre-bundle）机制和热更新原理。", "3"},
            {"浏览器的事件循环（Event Loop）机制是怎样的？", "3"},
            {"前端安全方面，XSS和CSRF攻击的原理及防御措施？", "3"},
            {"如何实现一个虚拟DOM和Diff算法？", "3"},
            {"Service Worker和PWA的工作原理是什么？", "3"},
            {"前端代码分割（Code Splitting）和懒加载的实现原理？", "3"}
    };

    private static final String[][] JAVA_EASY_FOLLOW = {
            {"你能再说说封装的好处有哪些吗？", "private关键字的作用是什么？"},
            {"StringBuilder为什么比String快？", "StringBuffer和StringBuilder有什么区别？"},
            {"接口可以包含实现吗？", "什么时候用接口，什么时候用抽象类？"},
            {"try-catch-finally的执行顺序是什么？", "RuntimeException和Checked Exception有什么区别？"},
            {"泛型擦除是什么？", "泛型通配符 ? extends 和 ? super 有什么区别？"},
            {"多态有哪些表现形式？", "方法重载和方法重写有什么区别？"},
            {"hashCode()方法的作用是什么？", "为什么重写equals()必须重写hashCode()？"},
            {"final变量可以被修改吗？", "final类可以被继承吗？"}
    };

    private static final String[][] JAVA_MEDIUM_FOLLOW = {
            {"你提到了数组加链表，能具体说明一下JDK 1.8之后链表转红黑树的触发条件吗？", "HashMap的扩容机制是怎样的？扩容因子为什么是0.75？"},
            {"除了synchronized，还有哪些方式可以保证线程安全？", "volatile关键字能保证线程安全吗？它和synchronized有什么区别？"},
            {"Spring Boot的starter依赖是如何被加载的？", "你能说说spring.factories文件的作用吗？"},
            {"B+树索引和Hash索引有什么区别？", "什么情况下应该避免使用索引？"},
            {"Redis的持久化机制有哪些？RDB和AOF有什么区别？", "Redis集群模式有哪些方案？"},
            {"你能举例说明AOP在实际项目中的应用场景吗？", "Spring AOP和AspectJ AOP有什么区别？"},
            {"微服务之间如何进行通信？", "服务注册与发现是怎么实现的？"},
            {"为什么需要三次握手而不是两次？", "TIME_WAIT状态是什么？为什么需要这个状态？"}
    };

    private static final String[][] JAVA_HARD_FOLLOW = {
            {"G1垃圾收集器的工作流程是什么？", "CMS和G1收集器有什么区别？"},
            {"分布式事务有哪些解决方案？", "CAP理论和BASE理论分别是什么？"},
            {"ReentrantLock和synchronized有什么区别？", "什么是公平锁和非公平锁？"},
            {"MVCC机制是如何实现的？", "幻读和不可重复读有什么区别？"},
            {"Redis的哨兵模式和集群模式有什么区别？", "Redis主从复制的过程是怎样的？"},
            {"熔断器的工作原理是什么？", "Hystrix和Sentinel有什么区别？"},
            {"Netty的零拷贝技术是如何实现的？", "Netty的ChannelPipeline设计有什么优势？"},
            {"如何使用MAT工具分析内存泄漏？", "弱引用和软引用在内存泄漏排查中有什么作用？"}
    };

    private static final String[][] WEB_EASY_FOLLOW = {
            {"canvas和svg有什么区别？", "HTML5的本地存储有哪些方式？"},
            {"display:none会影响页面布局吗？", "opacity:0和visibility:hidden有什么区别？"},
            {"padding和margin有什么区别？", "border-box和content-box有什么区别？"},
            {"let有变量提升吗？", "const声明的对象可以修改属性吗？"},
            {"getElementById和querySelector有什么区别？", "如何高效地批量创建DOM元素？"},
            {"clearfix的原理是什么？", "浮动元素会脱离文档流吗？"},
            {"媒体查询的语法是什么？", "rem和em有什么区别？"},
            {"addEventListener的第三个参数是什么？", "事件委托的原理是什么？"}
    };

    private static final String[][] WEB_MEDIUM_FOLLOW = {
            {"Vue的虚拟DOM和React的虚拟DOM有什么区别？", "Vue3的Proxy和Vue2的Object.defineProperty有什么区别？"},
            {"JSONP的原理是什么？有什么局限性？", "CORS的预检请求（Preflight）是什么情况下会发送？"},
            {"Webpack的tree shaking是什么原理？", "Loader的执行顺序是怎样的？"},
            {"重排（Reflow）和重绘（Repaint）有什么区别？", "如何减少浏览器的重排？"},
            {"Promise.all和Promise.race有什么区别？", "async函数返回的是什么？"},
            {"BFC可以解决哪些问题？", "clearfix和overflow:hidden有什么区别？"},
            {"图片懒加载的实现原理是什么？", "CDN加速的原理是什么？"},
            {"TypeScript中的接口和类型别名有什么区别？", "泛型约束（Generic Constraints）是什么？"}
    };

    private static final String[][] WEB_HARD_FOLLOW = {
            {"Vue3的Teleport组件是什么原理？", "Vue3的Suspense组件有什么作用？"},
            {"qiankun的JS沙箱是如何实现的？", "微前端中的样式隔离方案有哪些？"},
            {"ES Module和CommonJS的区别是什么？", "Vite为什么开发环境比Webpack快？"},
            {"宏任务和微任务的区别是什么？", "requestAnimationFrame和setTimeout有什么区别？"},
            {"Content Security Policy（CSP）是什么？", "同源策略（Same-Origin Policy）的具体规则是什么？"},
            {"key在虚拟DOM Diff中的作用是什么？", "如何优化长列表的渲染性能？"},
            {"Cache Storage和LocalStorage有什么区别？", "PWA的离线缓存策略有哪些？"},
            {"动态import()的返回值是什么？", "Webpack的模块联邦（Module Federation）是什么？"}
    };

    private String[][] getQuestionPool(Long positionId, int difficulty) {
        boolean isJava = positionId == null || positionId == 1;
        return switch (difficulty) {
            case 1 -> isJava ? JAVA_EASY : WEB_EASY;
            case 3 -> isJava ? JAVA_HARD : WEB_HARD;
            default -> isJava ? JAVA_MEDIUM : WEB_MEDIUM;
        };
    }

    private String[][] getFollowUpPool(Long positionId, int difficulty) {
        boolean isJava = positionId == null || positionId == 1;
        return switch (difficulty) {
            case 1 -> isJava ? JAVA_EASY_FOLLOW : WEB_EASY_FOLLOW;
            case 3 -> isJava ? JAVA_HARD_FOLLOW : WEB_HARD_FOLLOW;
            default -> isJava ? JAVA_MEDIUM_FOLLOW : WEB_MEDIUM_FOLLOW;
        };
    }

    private List<Integer> randomQuestionIndices(int totalQuestions, int count) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < totalQuestions; i++) {
            indices.add(i);
        }
        Collections.shuffle(indices);
        return indices.subList(0, Math.min(count, indices.size()));
    }

    @Transactional
    public Map<String, Object> createInterview(Long userId, CreateInterviewDTO dto) {
        List<String> questions = new ArrayList<>();
        boolean useCustomBank = dto.getBankId() != null && dto.getBankId() > 0;

        if (useCustomBank) {
            List<QuestionBankItem> items = questionBankService.getBankItems(dto.getBankId());
            for (QuestionBankItem item : items) {
                questions.add(item.getContent());
            }
        }

        String[][] questionPool;
        if (!questions.isEmpty()) {
            questionPool = new String[questions.size()][1];
            for (int i = 0; i < questions.size(); i++) {
                questionPool[i][0] = questions.get(i);
            }
        } else {
            questionPool = getQuestionPool(dto.getPositionId(), dto.getDifficulty());
        }

        int questionCount = Math.min(dto.getQuestionCount(), questionPool.length);
        List<Integer> selectedIndices = randomQuestionIndices(questionPool.length, questionCount);

        Interview interview = new Interview();
        interview.setUserId(userId);
        interview.setPositionId(dto.getPositionId());
        interview.setDifficulty(dto.getDifficulty());
        interview.setMode(dto.getMode());
        interview.setStatus(1);
        interview.setQuestionCount(questionCount);
        interview.setCurrentQuestionIdx(0);
        interview.setStartedAt(LocalDateTime.now());
        interview.setExtra(String.join(",", selectedIndices.stream().map(String::valueOf).toList()));
        interviewMapper.insert(interview);

        Position position = positionMapper.selectById(dto.getPositionId());

        int firstIdx = selectedIndices.get(0);
        String firstQuestion = questionPool[firstIdx][0];
        InterviewMessage message = new InterviewMessage();
        message.setInterviewId(interview.getId());
        message.setRole(2);
        message.setContent(firstQuestion);
        message.setMessageType(1);
        message.setQuestionId(1L);
        message.setRoundNum(1);
        messageMapper.insert(message);

        Map<String, Object> result = new HashMap<>();
        result.put("interviewId", interview.getId());
        result.put("positionName", position != null ? position.getName() : "未知岗位");
        result.put("difficulty", dto.getDifficulty());
        result.put("mode", dto.getMode());
        result.put("status", 1);
        result.put("questionCount", interview.getQuestionCount());
        result.put("startedAt", interview.getStartedAt());
        result.put("useCustomBank", useCustomBank);
        return result;
    }

    private List<Integer> getInterviewQuestionIndices(Interview interview) {
        String[][] questionPool = getQuestionPool(interview.getPositionId(), interview.getDifficulty());
        int maxIndex = questionPool.length - 1;
        
        String extra = interview.getExtra();
        if (extra != null && !extra.isEmpty()) {
            try {
                List<Integer> indices = Arrays.stream(extra.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Integer::parseInt)
                        .filter(idx -> idx >= 0 && idx <= maxIndex)
                        .toList();
                if (!indices.isEmpty()) {
                    return indices;
                }
            } catch (Exception e) {
                log.error("Failed to parse question indices", e);
            }
        }
        List<Integer> defaultIndices = new ArrayList<>();
        int count = Math.min(interview.getQuestionCount(), questionPool.length);
        for (int i = 0; i < count; i++) {
            defaultIndices.add(i);
        }
        return defaultIndices;
    }

    @Transactional
    public Map<String, Object> submitAnswer(Long interviewId, AnswerDTO dto) {
        Interview interview = interviewMapper.selectById(interviewId);
        if (interview == null) {
            throw new RuntimeException("面试不存在");
        }
        
        String[][] questionPool = getQuestionPool(interview.getPositionId(), interview.getDifficulty());
        List<Integer> questionIndices = getInterviewQuestionIndices(interview);

        InterviewMessage userMsg = new InterviewMessage();
        userMsg.setInterviewId(interviewId);
        userMsg.setRole(1);
        userMsg.setContent(dto.getContent());
        userMsg.setMessageType(2);
        userMsg.setQuestionId(dto.getQuestionId());
        userMsg.setRoundNum(dto.getRoundNum());
        messageMapper.insert(userMsg);

        Map<String, Object> result = new HashMap<>();

        if (dto.getRoundNum() <= 2) {
            int currentIdx = Math.max(0, Math.min(interview.getCurrentQuestionIdx(), questionIndices.size() - 1));
            int qIndex = questionIndices.get(currentIdx);
            qIndex = Math.max(0, Math.min(qIndex, questionPool.length - 1));
            String question = questionPool[qIndex][0];

            String aiContent = null;
            try {
                aiContent = aiService.generateFollowUp(question, dto.getContent(), dto.getRoundNum());
            } catch (Exception e) {
                log.error("AI generateFollowUp error", e);
            }

            if (aiContent == null || aiContent.isEmpty()) {
                aiContent = getFallbackFollowUp(interview.getPositionId(), interview.getDifficulty(), qIndex, dto.getRoundNum());
            }

            InterviewMessage aiMsg = new InterviewMessage();
            aiMsg.setInterviewId(interviewId);
            aiMsg.setRole(2);
            aiMsg.setContent(aiContent);
            aiMsg.setMessageType(3);
            aiMsg.setQuestionId(dto.getQuestionId());
            aiMsg.setRoundNum(dto.getRoundNum() + 1);
            messageMapper.insert(aiMsg);

            result.put("messageId", aiMsg.getId());
            result.put("role", 2);
            result.put("content", aiContent);
            result.put("messageType", 3);
            result.put("questionId", dto.getQuestionId());
            result.put("roundNum", dto.getRoundNum() + 1);
            result.put("isFollowUp", true);
            result.put("createdAt", aiMsg.getCreatedAt());
            result.put("finished", false);
        } else {
            int nextQuestionIdx = interview.getCurrentQuestionIdx() + 1;
            int totalQuestions = interview.getQuestionCount();

            if (nextQuestionIdx < totalQuestions && nextQuestionIdx < questionIndices.size()) {
                interview.setCurrentQuestionIdx(nextQuestionIdx);
                interviewMapper.updateById(interview);

                long nextQuestionId = nextQuestionIdx + 1;
                int poolIdx = questionIndices.get(nextQuestionIdx);
                poolIdx = Math.max(0, Math.min(poolIdx, questionPool.length - 1));
                String nextQuestion = questionPool[poolIdx][0];

                InterviewMessage aiMsg = new InterviewMessage();
                aiMsg.setInterviewId(interviewId);
                aiMsg.setRole(2);
                aiMsg.setContent(nextQuestion);
                aiMsg.setMessageType(1);
                aiMsg.setQuestionId(nextQuestionId);
                aiMsg.setRoundNum(1);
                messageMapper.insert(aiMsg);

                result.put("messageId", aiMsg.getId());
                result.put("role", 2);
                result.put("content", nextQuestion);
                result.put("messageType", 1);
                result.put("questionId", nextQuestionId);
                result.put("roundNum", 1);
                result.put("isFollowUp", false);
                result.put("createdAt", aiMsg.getCreatedAt());
                result.put("finished", false);
                result.put("currentQuestion", nextQuestionIdx + 1);
            } else {
                interview.setCurrentQuestionIdx(totalQuestions);
                interview.setStatus(2);
                interview.setEndedAt(LocalDateTime.now());
                interviewMapper.updateById(interview);

                List<InterviewMessage> allMessages = getMessages(interviewId);
                var report = reportService.generateReport(interviewId, allMessages);

                result.put("messageId", 0);
                result.put("role", 2);
                result.put("content", "所有题目已完成，感谢你的回答！面试报告已生成，总得分：" + report.getTotalScore() + "分");
                result.put("messageType", 4);
                result.put("questionId", dto.getQuestionId());
                result.put("roundNum", dto.getRoundNum() + 1);
                result.put("isFollowUp", false);
                result.put("createdAt", LocalDateTime.now());
                result.put("finished", true);
                result.put("reportId", report.getId());
                result.put("totalScore", report.getTotalScore());
            }
        }

        return result;
    }

    private String getFallbackFollowUp(Long positionId, int difficulty, int qIndex, int roundNum) {
        try {
            String[][] followUpPool = getFollowUpPool(positionId, difficulty);
            if (followUpPool == null || followUpPool.length == 0) {
                return "能再详细说说吗？";
            }
            int qIdx = Math.max(0, Math.min(qIndex, followUpPool.length - 1));
            if (followUpPool[qIdx] == null || followUpPool[qIdx].length == 0) {
                qIdx = 0;
            }
            int followUpIndex = Math.max(0, Math.min(roundNum - 1, followUpPool[qIdx].length - 1));
            return followUpPool[qIdx][followUpIndex];
        } catch (Exception e) {
            log.error("getFallbackFollowUp error", e);
            return "能再详细说说吗？";
        }
    }

    public List<InterviewMessage> getMessages(Long interviewId) {
        LambdaQueryWrapper<InterviewMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InterviewMessage::getInterviewId, interviewId);
        wrapper.orderByAsc(InterviewMessage::getCreatedAt);
        return messageMapper.selectList(wrapper);
    }

    public Map<String, Object> getInterviewStatus(Long interviewId) {
        Interview interview = interviewMapper.selectById(interviewId);
        if (interview == null) {
            return null;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("interviewId", interview.getId());
        result.put("status", interview.getStatus());
        result.put("mode", interview.getMode());
        result.put("difficulty", interview.getDifficulty());
        result.put("currentQuestionIdx", interview.getCurrentQuestionIdx());
        result.put("questionCount", interview.getQuestionCount());
        return result;
    }

    @Transactional
    public void finishInterview(Long interviewId) {
        Interview interview = interviewMapper.selectById(interviewId);
        if (interview != null) {
            interview.setStatus(5);
            interview.setEndedAt(LocalDateTime.now());
            interviewMapper.updateById(interview);

            List<InterviewMessage> messages = getMessages(interviewId);
            if (!messages.isEmpty()) {
                try {
                    reportService.generateReport(interviewId, messages);
                } catch (Exception e) {
                    log.error("Failed to generate report", e);
                }
            }
        }
    }
}
