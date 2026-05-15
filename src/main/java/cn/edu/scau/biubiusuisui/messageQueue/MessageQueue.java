package cn.edu.scau.biubiusuisui.messageQueue;

import cn.edu.scau.biubiusuisui.annotation.FXReceiver;
import cn.edu.scau.biubiusuisui.entity.FXBaseController;
import cn.edu.scau.biubiusuisui.entity.FXMethodEntity;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MessageQueue {
    private static final Map<String, List<FXMethodEntity>> receivers = new ConcurrentHashMap<>();

    private static class Holder {
        private static final MessageQueue INSTANCE = new MessageQueue();
    }

    private MessageQueue() {
    }

    public static MessageQueue getInstance() {
        return Holder.INSTANCE;
    }

    public void registerConsumer(FXBaseController fxBaseController, FXBaseController fxBaseControllerProxy) {
        Class<?> clazz = fxBaseController.getClass();
        Method[] methods = clazz.getDeclaredMethods();
        for (Method method : methods) {
            Annotation[] annotations = method.getDeclaredAnnotations();
            for (Annotation annotation : annotations) {
                if (FXReceiver.class.equals(annotation.annotationType())) {
                    FXReceiver fxReceiver = (FXReceiver) annotation;
                    FXMethodEntity fxMethodEntity = new FXMethodEntity(fxBaseControllerProxy, method);
                    receivers.computeIfAbsent(fxReceiver.name(), k -> new ArrayList<>()).add(fxMethodEntity);
                }
            }
        }
    }

    public void sendMsg(String id, Object msg) {
        List<FXMethodEntity> lists = receivers.get(id);
        if (lists != null) {
            for (FXMethodEntity fxMethodEntity : lists) {
                Method method = fxMethodEntity.getMethod();
                method.setAccessible(true);
                FXBaseController fxBaseController = fxMethodEntity.getFxBaseController();
                try {
                    if (method.getParameterCount() == 0) {
                        method.invoke(fxBaseController);
                    } else {
                        method.invoke(fxBaseController, msg);
                    }
                } catch (IllegalAccessException | InvocationTargetException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
