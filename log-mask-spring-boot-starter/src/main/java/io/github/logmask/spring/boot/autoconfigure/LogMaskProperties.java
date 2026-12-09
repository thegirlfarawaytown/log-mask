package io.github.logmask.spring.boot.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 绑定 application.yml 中 {@code log-mask.*} 配置。
 */
@ConfigurationProperties(prefix = "log-mask")
public class LogMaskProperties {

    /** 总开关 */
    private boolean enabled = true;

    /** 默认脱敏算法：common / full / hash / keep-length */
    private String defaultStrategy = "common";

    /** 保留头部字符数 */
    private int keepHead = 3;

    /** 保留尾部字符数 */
    private int keepTail = 4;

    /** 规则列表 */
    private List<Rule> rules = new ArrayList<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDefaultStrategy() {
        return defaultStrategy;
    }

    public void setDefaultStrategy(String defaultStrategy) {
        this.defaultStrategy = defaultStrategy;
    }

    public int getKeepHead() {
        return keepHead;
    }

    public void setKeepHead(int keepHead) {
        this.keepHead = keepHead;
    }

    public int getKeepTail() {
        return keepTail;
    }

    public void setKeepTail(int keepTail) {
        this.keepTail = keepTail;
    }

    public List<Rule> getRules() {
        return rules;
    }

    public void setRules(List<Rule> rules) {
        this.rules = rules;
    }

    /**
     * 单条规则：keyword / regex / logger 按需二选一或组合。
     */
    public static class Rule {

        /** 字段名关键词（如 password、phone） */
        private String keyword;

        /** 正则表达式（如 手机号/身份证/银行卡） */
        private String regex;

        /** 仅对指定 logger 生效 */
        private String logger;

        /** 该规则使用的脱敏算法，为空时取 defaultStrategy */
        private String strategy;

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getRegex() {
            return regex;
        }

        public void setRegex(String regex) {
            this.regex = regex;
        }

        public String getLogger() {
            return logger;
        }

        public void setLogger(String logger) {
            this.logger = logger;
        }

        public String getStrategy() {
            return strategy;
        }

        public void setStrategy(String strategy) {
            this.strategy = strategy;
        }
    }
}