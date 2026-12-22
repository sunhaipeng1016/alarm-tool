package com.github.sunhaipeng.alarmtool.feishu.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 飞书卡片消息实体类（卡片 1.0 结构）。
 * 通过 ObjectMapper 的 SNAKE_CASE 策略序列化为飞书卡片 JSON。
 *
 * @author sunhaipeng
 */
public class CardMessage {

    private Card card = new Card();

    public Card getCard() {
        return card;
    }

    public void setCard(Card card) {
        this.card = card;
    }

    /** 卡片容器 */
    public static class Card {

        private Config config = new Config();
        private Header header;
        private List<Object> elements = new ArrayList<>();

        public Config getConfig() {
            return config;
        }

        public void setConfig(Config config) {
            this.config = config;
        }

        public Header getHeader() {
            return header;
        }

        public void setHeader(Header header) {
            this.header = header;
        }

        public List<Object> getElements() {
            return elements;
        }

        public void setElements(List<Object> elements) {
            this.elements = elements;
        }
    }

    /** 卡片配置 */
    public static class Config {

        private boolean wideScreenMode = true;

        public boolean isWideScreenMode() {
            return wideScreenMode;
        }

        public void setWideScreenMode(boolean wideScreenMode) {
            this.wideScreenMode = wideScreenMode;
        }
    }

    /** 卡片头部：标题与颜色主题 */
    public static class Header {

        private String template;
        private Title title;

        public String getTemplate() {
            return template;
        }

        public void setTemplate(String template) {
            this.template = template;
        }

        public Title getTitle() {
            return title;
        }

        public void setTitle(Title title) {
            this.title = title;
        }
    }

    /** 纯文本标题 */
    public static class Title {

        private String tag = "plain_text";
        private String content;

        public Title() {
        }

        public Title(String content) {
            this.content = content;
        }

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    /** Markdown 文本块 */
    public static class Markdown {

        private String tag = "markdown";
        private String content;

        public Markdown() {
        }

        public Markdown(String content) {
            this.content = content;
        }

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    /** 分割线 */
    public static class Hr {

        private String tag = "hr";

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }
    }

    /** 备注信息，展示在卡片底部 */
    public static class Note {

        private String tag = "note";
        private List<PlainText> elements = new ArrayList<>();

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }

        public List<PlainText> getElements() {
            return elements;
        }

        public void setElements(List<PlainText> elements) {
            this.elements = elements;
        }
    }

    /** 纯文本元素 */
    public static class PlainText {

        private String tag = "plain_text";
        private String content;

        public PlainText() {
        }

        public PlainText(String content) {
            this.content = content;
        }

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    /** 可折叠面板 */
    public static class CollapsiblePanel {

        private String tag = "collapsible_panel";
        private boolean expanded = false;
        private PanelHeader header;
        private List<Markdown> elements = new ArrayList<>();

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }

        public boolean isExpanded() {
            return expanded;
        }

        public void setExpanded(boolean expanded) {
            this.expanded = expanded;
        }

        public PanelHeader getHeader() {
            return header;
        }

        public void setHeader(PanelHeader header) {
            this.header = header;
        }

        public List<Markdown> getElements() {
            return elements;
        }

        public void setElements(List<Markdown> elements) {
            this.elements = elements;
        }
    }

    /** 可折叠面板头部 */
    public static class PanelHeader {

        private Title title;
        private PanelIcon icon;
        private String iconPosition = "right";
        private int iconExpandedAngle = -180;

        public Title getTitle() {
            return title;
        }

        public void setTitle(Title title) {
            this.title = title;
        }

        public PanelIcon getIcon() {
            return icon;
        }

        public void setIcon(PanelIcon icon) {
            this.icon = icon;
        }

        public String getIconPosition() {
            return iconPosition;
        }

        public void setIconPosition(String iconPosition) {
            this.iconPosition = iconPosition;
        }

        public int getIconExpandedAngle() {
            return iconExpandedAngle;
        }

        public void setIconExpandedAngle(int iconExpandedAngle) {
            this.iconExpandedAngle = iconExpandedAngle;
        }
    }

    /** 标准图标 */
    public static class PanelIcon {

        private String tag = "standard_icon";
        private String token;

        public PanelIcon() {
        }

        public PanelIcon(String token) {
            this.token = token;
        }

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }
    }
}
