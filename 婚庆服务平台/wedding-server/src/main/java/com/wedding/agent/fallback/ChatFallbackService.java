package com.wedding.agent.fallback;

import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 备婚问答降级服务(Agent 不可用时的智能客服式兜底)
 *
 * <p>能力:
 * <ol>
 *   <li>关键词判断问题是否属于婚庆领域</li>
 *   <li>非领域问题:从话术池随机返回拒答话术(每次回复不同)</li>
 *   <li>领域内但知识库无资料:随机返回引导话术</li>
 * </ol>
 */
@Service
public class ChatFallbackService {

    /** 婚庆领域关键词 */
    private static final List<String> WEDDING_KEYWORDS = Arrays.asList(
            // 核心词
            "婚", "结婚", "婚礼", "婚庆", "婚宴", "喜宴", "订婚", "求婚", "领证", "婚姻",
            // 人物
            "新娘", "新郎", "伴娘", "伴郎", "花童", "司仪", "主持", "媒人",
            // 服饰造型
            "婚纱", "礼服", "秀禾", "龙凤褂", "旗袍", "西装", "头纱", "捧花", "造型", "化妆", "妆造",
            // 习俗礼金
            "彩礼", "嫁妆", "聘礼", "三金", "五金", "改口", "回门", "敬茶", "过大礼",
            "喜糖", "红包", "份子钱", "礼金", "习俗", "禁忌", "吉日", "择日", "看日子",
            // 场地布置
            "场地", "酒店", "草坪", "教堂", "宴会厅", "户外", "布置", "花艺", "拱门", "背景板",
            "舞台", "灯光", "签到台", "甜品台", "蛋糕",
            // 流程仪式
            "流程", "仪式", "迎亲", "接亲", "出门", "誓词", "宣誓", "交换戒指", "敬酒", "闹婚",
            "堵门", "婚车", "婚房", "回礼", "伴手礼",
            // 摄影摄像
            "婚纱照", "摄影", "摄像", "跟拍", "写真", "相册", "快剪",
            // 戒指珠宝
            "婚戒", "戒指", "对戒", "钻戒", "钻石", "金饰",
            // 请柬邀约
            "请柬", "喜帖", "邀请函", "宾客", "客人", "桌数", "人数", "座位",
            // 蜜月
            "蜜月", "度蜜月", "婚假", "旅行", "旅游",
            // 商务
            "套餐", "预算", "价格", "多少钱", "报价", "预约", "档期", "策划", "四大金刚",
            // 菜品
            "菜单", "酒席", "菜品", "酒水", "婚宴菜",
            // 见家长 / 领证
            "见家长", "见父母", "见对象父母", "岳父岳母", "岳父母", "丈母娘", "公公婆婆",
            "家长", "亲家", "领证", "结婚登记", "民政局", "婚检",
            // 婚礼致辞/事务
            "致辞", "发言稿", "讲话", "敬酒", "请柬", "伴手礼", "回礼", "婚房",
            "婚礼歌", "婚礼游戏", "堵门", "婚庆公司", "结婚证"
    );

    /** 非领域问题:随机拒答话术池 */
    private static final List<String> REFUSAL_TEMPLATES = Arrays.asList(
            "抱歉,这个问题超出了我的专业范围呢~我是专注备婚领域的智能助手,关于婚礼筹备、婚纱选择、婚宴安排、蜜月旅行这些,我都很乐意为您解答!",
            "这个我可能帮不上您呢~不过我在婚礼策划方面还是挺在行的,比如婚礼当天流程、彩礼习俗、婚宴菜单怎么定,有需要随时问我!",
            "嗯…这个话题我不太懂哦。我的专长是备婚咨询,像场地布置、婚纱租赁、预算规划这类问题,交给我就对了!",
            "不好意思,我只研究婚礼这一块儿~您要是想了解婚礼流程怎么安排、婚纱怎么挑、蜜月去哪玩,我随时待命!",
            "这个问题我暂时回答不了呢。作为您的备婚小助手,我更擅长解答婚庆套餐、婚礼习俗、婚宴筹备相关的疑问哦!",
            "抱歉呀,这不在我的知识范围内。不过关于结婚筹备的大小事——从挑婚纱到定酒席、从选场地到排流程,我都可以陪您一起规划!",
            "这个我真的不擅长呢~我是婚庆平台的智能顾问,婚礼预算怎么分配、婚礼风格怎么选、彩礼有哪些讲究,这些才是我的主场!"
    );

    /** 领域内但知识库无资料:随机引导话术池 */
    private static final List<String> IN_DOMAIN_NO_DATA_TEMPLATES = Arrays.asList(
            "您这个问题确实是备婚会遇到的~不过我的知识库里暂时还没收录这方面的详细资料。目前我可以详细解答:婚礼当天流程安排、彩礼习俗讲究、婚纱如何挑选、婚宴菜单搭配、蜜月旅行推荐,您可以试试问这些~",
            "这是个好问题!可惜我这边暂时还没有对应的详细资料。关于婚礼流程、彩礼习俗、婚纱选择、婚宴菜单、蜜月推荐这几个话题,我能给您比较完整的建议哦~",
            "抱歉,这个细节我暂时还没学习到。建议您可以先了解这些内容:婚礼当天怎么安排、彩礼有什么讲究、婚纱怎么选、婚宴菜单怎么定、蜜月去哪好~"
    );

    /** 问候关键词 */
    private static final List<String> GREETING_KEYWORDS = Arrays.asList(
            "你好", "您好", "嗨", "哈喽", "hello", "hi", "hey",
            "在吗", "在不在", "早上好", "上午好", "中午好", "下午好", "晚上好",
            "有人在吗", "你好呀", "您好呀"
    );

    /** 问候语池(客服式开场,随机+不连续重复) */
    private static final List<String> GREETING_TEMPLATES = Arrays.asList(
            "您好呀~我是「囍·婚庆服务平台」的智能备婚助手,很高兴为您服务!我可以帮您解答婚礼流程安排、婚宴酒席、婚纱礼服、彩礼习俗、蜜月旅行等方面的问题,请问有什么可以帮您的吗?",
            "嗨~欢迎来到备婚问答!我是您的专属婚礼顾问,关于婚礼筹备的各种疑问——从挑婚纱、定酒席到排流程、选蜜月,都可以问我哦。今天想了解点什么呢?",
            "您好!我是专业的备婚小助手~婚礼策划、婚宴安排、婚纱选择、彩礼习俗、蜜月推荐这些我都很在行,您有任何备婚问题尽管问我吧!",
            "你好呀!很高兴见到您~我是您的备婚小管家,无论是婚礼预算怎么定、风格怎么选,还是当天流程怎么排,我都能给您专业的建议。有什么需要帮忙的吗?"
    );

    /** 问候语最大长度(更长的句子视为正常提问,避免误判) */
    private static final int GREETING_MAX_LEN = 15;

    /** 感谢/告别识别最长长度 */
    private static final int SHORT_TALK_MAX_LEN = 20;

    /** 感谢关键词 */
    private static final List<String> THANKS_KEYWORDS = Arrays.asList(
            "谢谢", "感谢", "多谢", "辛苦了", "thanks", "thank", "thx", "3q"
    );

    /** 告别关键词 */
    private static final List<String> GOODBYE_KEYWORDS = Arrays.asList(
            "再见", "拜拜", "拜拜了", "bye", "88", "晚安", "我先走了", "下次聊"
    );

    /** 感谢话术池 */
    private static final List<String> THANKS_TEMPLATES = Arrays.asList(
            "不客气~能帮到您我很开心!祝您婚礼筹备一切顺利,新婚快乐!有任何问题随时来找我哦~",
            "您太客气啦~能帮到您就是我最大的开心!祝您和另一半幸福美满,婚礼圆满举行!",
            "不谢不谢~祝您备婚顺利!等您的婚礼办完了,记得回来跟我分享喜讯呀~有问题随时找我!"
    );

    /** 告别话术池 */
    private static final List<String> GOODBYE_TEMPLATES = Arrays.asList(
            "再见~祝您备婚顺利,早日迎来幸福婚礼!我随时在这里等您~",
            "拜拜!有任何备婚问题欢迎随时回来找我,祝您筹备顺利、新婚甜蜜!",
            "好的,再见啦~祝您和爱人白头偕老,有需要随时来聊!"
    );

    /** 判断是否属于纯问候(客服式开场) */
    public boolean isGreeting(String question) {
        if (StrUtil.isBlank(question)) {
            return false;
        }
        String text = question.trim().toLowerCase();
        if (text.length() > GREETING_MAX_LEN) {
            return false;
        }
        return GREETING_KEYWORDS.stream().anyMatch(text::contains);
    }

    /** 判断是否感谢 */
    public boolean isThanks(String question) {
        if (StrUtil.isBlank(question)) {
            return false;
        }
        String text = question.trim().toLowerCase();
        if (text.length() > SHORT_TALK_MAX_LEN) {
            return false;
        }
        return THANKS_KEYWORDS.stream().anyMatch(text::contains);
    }

    /** 判断是否告别 */
    public boolean isGoodbye(String question) {
        if (StrUtil.isBlank(question)) {
            return false;
        }
        String text = question.trim().toLowerCase();
        if (text.length() > SHORT_TALK_MAX_LEN) {
            return false;
        }
        return GOODBYE_KEYWORDS.stream().anyMatch(text::contains);
    }

    /** 随机问候话术(不与上一次重复) */
    public String randomGreeting() {
        return pickAvoidRepeat(GREETING_TEMPLATES, lastGreetingIdx);
    }

    /** 随机感谢话术 */
    public String randomThanks() {
        return pickAvoidRepeat(THANKS_TEMPLATES, lastThanksIdx);
    }

    /** 随机告别话术 */
    public String randomGoodbye() {
        return pickAvoidRepeat(GOODBYE_TEMPLATES, lastGoodbyeIdx);
    }

    /** 判断是否属于婚庆领域 */
    public boolean isWeddingDomain(String question) {
        if (StrUtil.isBlank(question)) {
            return false;
        }
        String text = question.trim();
        return WEDDING_KEYWORDS.stream().anyMatch(text::contains);
    }

    /** 上次使用的话术下标,避免连续两次返回同一句 */
    private final AtomicInteger lastRefusalIdx = new AtomicInteger(-1);
    private final AtomicInteger lastNoDataIdx = new AtomicInteger(-1);
    private final AtomicInteger lastGreetingIdx = new AtomicInteger(-1);
    private final AtomicInteger lastThanksIdx = new AtomicInteger(-1);
    private final AtomicInteger lastGoodbyeIdx = new AtomicInteger(-1);

    /** 随机拒答话术(每次不同,且不与上一次重复) */
    public String randomRefusal() {
        return pickAvoidRepeat(REFUSAL_TEMPLATES, lastRefusalIdx);
    }

    /** 随机领域内无资料话术(不与上一次重复) */
    public String randomInDomainNoData() {
        return pickAvoidRepeat(IN_DOMAIN_NO_DATA_TEMPLATES, lastNoDataIdx);
    }

    private String pickAvoidRepeat(List<String> pool, AtomicInteger lastIdxHolder) {
        if (pool.size() <= 1) {
            return pool.get(0);
        }
        int last = lastIdxHolder.get();
        int idx = ThreadLocalRandom.current().nextInt(pool.size());
        while (idx == last) {
            idx = ThreadLocalRandom.current().nextInt(pool.size());
        }
        lastIdxHolder.set(idx);
        return pool.get(idx);
    }
}
