package com.xsy.websocket.chat;


import com.alibaba.fastjson.JSON;
import com.xsy.config.GetHttpSessionConfig;
import com.xsy.utils.MessageUtils;
import com.xsy.websocket.pojo.Message;
import com.xsy.websocket.pojo.ResultMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpSession;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// chat 类似与post请求路径，用于建立socket连接
@ServerEndpoint(value = "/chat",configurator = GetHttpSessionConfig.class)
@Component
@Slf4j
public class ChatService {

    private static final Map<String , Session> sessionMap = new ConcurrentHashMap<>();


    /*
        存放session
     */
    private HttpSession session;

    /*
       用于连接建立时执行的逻辑
     */
    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {

        /*
              存储用户信息
         */
        this.session = (HttpSession) config.getUserProperties().get(HttpSession.class.getName());
        String user = (String) this.session.getAttribute("user");
        log.info("<UNK>" + user);
        sessionMap.put(user, session);

        /*
            封装消息，发送消息
         */
        String message = MessageUtils.getMessage(true, null, getFriends());
        broadcastAllUsers(message);


    }

    public Set getFriends() {
        //  获取所有的key
        Set<String> set = sessionMap.keySet();
        return set;
    }
    private void broadcastAllUsers(String message) {
        try {
            //遍历map集合
            Set<Map.Entry<String, Session>> entries = sessionMap.entrySet();
            for (Map.Entry<String, Session> entry : entries) {
                //获取到所有用户对应的session对象
                Session session = entry.getValue();
                log.info("广播" );
                //发送消息
                session.getBasicRemote().sendText(message);
            }
        } catch (Exception e) {
            //记录日志
        }
    }

    /*
        收发消息的逻辑
     */

    @OnMessage
    public void onMessage(String message) {
        try {
            Message mes = JSON.parseObject(message, Message.class);

            // 获取接收方的用户名
            String toName = mes.getToName();
            String msg = mes.getMessage();
            // 获取接收方的session
            Session session = sessionMap.get(toName);
            String user = (String) this.session.getAttribute("user");
            String message1 = MessageUtils.getMessage(false, user, msg);
            session.getBasicRemote().sendText(message1);
        } catch (Exception e) {
            e.printStackTrace();
        }



    }

    /*
        连接关闭的逻辑
     */

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        // 移除用户
        String user = (String) this.session.getAttribute("user");
        sessionMap.remove(user);

        // 广播通知
        String message = MessageUtils.getMessage(true, null, getFriends());
        broadcastAllUsers(message);


    }

}
