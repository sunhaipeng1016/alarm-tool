package com.github.sunhaipeng.alarmtool.feishu;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.github.sunhaipeng.alarmtool.config.AlarmConfig;
import com.github.sunhaipeng.alarmtool.core.AlarmSender;
import com.github.sunhaipeng.alarmtool.feishu.model.CardMessage;
import com.lark.oapi.Client;
import com.lark.oapi.service.im.v1.model.CreateMessageReq;
import com.lark.oapi.service.im.v1.model.CreateMessageReqBody;
import com.lark.oapi.service.im.v1.model.CreateMessageResp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * 飞书卡片消息发送器，基于 Lark SDK 发送交互式卡片消息（卡片 1.0 结构）。
 * 卡片布局：carmine 标题 + Markdown 分块 + Note 时间/主机 + 可折叠堆栈面板。
 *
 * @author sunhaipeng
 */
public class FeishuCardSender implements AlarmSender {

    private static final Logger logger = LoggerFactory.getLogger(FeishuCardSender.class);

    private static final String CARD_TITLE = "系统异常报警通知";

    private final ObjectMapper objectMapper = new ObjectMapper()
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .setSerializationInclusion(JsonInclude.Include.NON_NULL);
    private final Client client;
    private final String receiveIdType;
    private final String msgType;
    private final String receiveId;

    public FeishuCardSender(AlarmConfig config) {
        this.client = Client.newBuilder(config.getFeishuAppId(), config.getFeishuAppSecret()).build();
        this.receiveIdType = config.getFeishuReceiveIdType();
        this.msgType = config.getFeishuMsgType();
        this.receiveId = config.getFeishuReceiveId();
    }

    @Override
    public void send(Map<String, String> values) throws Exception {
        CardMessage cardMessage = buildCard(values);
        String content = objectMapper.writeValueAsString(cardMessage.getCard());

        CreateMessageReq req = CreateMessageReq.newBuilder()
                .receiveIdType(receiveIdType)
                .createMessageReqBody(CreateMessageReqBody.newBuilder()
                        .receiveId(receiveId)
                        .msgType(msgType)
                        .content(content)
                        .build())
                .build();

        CreateMessageResp resp = client.im().v1().message().create(req);

        if (!resp.success()) {
            logger.error("Feishu card message send failed. code:{}, msg:{}, reqId:{}",
                    resp.getCode(), resp.getMsg(), resp.getRequestId());
            throw new RuntimeException("Feishu API error: code=" + resp.getCode() + ", msg=" + resp.getMsg());
        }

        logger.info("Feishu card message sent successfully. reqId:{}", resp.getRequestId());
    }

    @Override
    public CardMessage getCardMessageTemplate() {
        CardMessage cardMessage = new CardMessage();

        CardMessage.Header header = new CardMessage.Header();
        header.setTemplate("carmine");
        header.setTitle(new CardMessage.Title(CARD_TITLE));

        cardMessage.getCard().setHeader(header);
        return cardMessage;
    }

    private CardMessage buildCard(Map<String, String> values) {
        CardMessage cardMessage = getCardMessageTemplate();
        cardMessage.getCard().getHeader().setTemplate(resolveHeaderTemplate(values));
        List<Object> elements = cardMessage.getCard().getElements();

        String message = values.get("message");
        if (isNotBlank(message)) {
            elements.add(new CardMessage.Markdown(message.trim()));
            elements.add(new CardMessage.Hr());
        }

        String exceptionType = values.get("exception_type");
        String alarmLevel = values.get("alarm_level");
        String errorInfo = values.get("error_info");
        StringBuilder sb = new StringBuilder();
        appendField(sb, "异常类型", exceptionType);
        appendField(sb, "报警级别", alarmLevel);
        appendField(sb, "错误信息", errorInfo);
        if (sb.length() > 0) {
            elements.add(new CardMessage.Markdown(sb.toString()));
            elements.add(new CardMessage.Hr());
        }

        CardMessage.Note note = new CardMessage.Note();
        String occurrenceTime = values.get("occurrence_time");
        String hostName = values.get("host_name");
        String zipkinUrl = values.get("zipkin_url");
        if (isNotBlank(occurrenceTime)) {
            note.getElements().add(new CardMessage.PlainText("发生时间  " + occurrenceTime));
        }
        if (isNotBlank(hostName)) {
            note.getElements().add(new CardMessage.PlainText("主机名  " + hostName));
        }
        if (isNotBlank(zipkinUrl)) {
            note.getElements().add(new CardMessage.PlainText("链路地址  " + zipkinUrl));
        }
        if (!note.getElements().isEmpty()) {
            elements.add(note);
        }

        String stackInfo = values.get("stack_info");
        if (isNotBlank(stackInfo)) {
            elements.add(new CardMessage.Hr());
            elements.add(buildStackPanel(stackInfo));
        }

        return cardMessage;
    }

    private String resolveHeaderTemplate(Map<String, String> values) {
        String code = values.get("alarm_level_code");
        if (code != null) {
            switch (code) {
                case "1":
                    return "blue";
                case "2":
                    return "yellow";
                case "3":
                    return "orange";
                case "4":
                    return "red";
                default:
                    break;
            }
        }
        String level = values.get("alarm_level");
        if ("低".equals(level)) {
            return "blue";
        }
        if ("中".equals(level)) {
            return "yellow";
        }
        if ("高".equals(level)) {
            return "orange";
        }
        if ("严重".equals(level)) {
            return "red";
        }
        return "carmine";
    }

    private void appendField(StringBuilder sb, String label, String value) {
        if (!isNotBlank(value)) {
            return;
        }
        if (sb.length() > 0) {
            sb.append("\n\n");
        }
        sb.append("**").append(label).append("**\n").append(value);
    }

    private CardMessage.CollapsiblePanel buildStackPanel(String stackInfo) {
        CardMessage.CollapsiblePanel panel = new CardMessage.CollapsiblePanel();

        CardMessage.PanelHeader header = new CardMessage.PanelHeader();
        header.setTitle(new CardMessage.Title("堆栈信息"));
        header.setIcon(new CardMessage.PanelIcon("down-small-ccm_outlined"));
        panel.setHeader(header);

        panel.getElements().add(new CardMessage.Markdown("```\n" + stackInfo + "\n```"));

        return panel;
    }

    private boolean isNotBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
