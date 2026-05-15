package cn.edu.scau.biubiusuisui.proxy;

import cn.edu.scau.biubiusuisui.annotation.FXRedirect;
import cn.edu.scau.biubiusuisui.annotation.FXSender;
import cn.edu.scau.biubiusuisui.entity.FXBaseController;
import cn.edu.scau.biubiusuisui.messageQueue.MessageQueue;
import cn.edu.scau.biubiusuisui.stage.StageManager;
import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

public class FXControllerProxy implements MethodInterceptor {
    FXBaseController target;

    public Object getInstance(FXBaseController target) {
        this.target = target;
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(this.target.getClass());
        enhancer.setCallback(this);
        Object proxy = enhancer.create();
        inject(target, proxy);
        return proxy;
    }

    @Override
    public Object intercept(Object o, Method method, Object[] objects, MethodProxy methodProxy) throws Throwable {
        Object o1 = methodProxy.invokeSuper(o, objects);
        Annotation[] annotations = method.getDeclaredAnnotations();

        for (Annotation annotation : annotations) {
            if (FXSender.class.equals(annotation.annotationType())) {
                FXSender fxSender = (FXSender) annotation;
                String name = target.getName() + ":";
                if ("".equals(fxSender.name())) {
                    name += method.getName();
                } else {
                    name += fxSender.name();
                }
                MessageQueue.getInstance().sendMsg(name, o1);
            }
            if (FXRedirect.class.equals((annotation.annotationType()))) {
                FXRedirect fxRedirect = (FXRedirect) annotation;
                if (fxRedirect.close()) {
                    StageManager.getInstance().closeStage(target.getName());
                }
                
                Map<String, Object> data = null;
                if (fxRedirect.passData() && objects != null && objects.length > 0) {
                    Object lastParam = objects[objects.length - 1];
                    if (lastParam instanceof Map) {
                        data = (Map<String, Object>) lastParam;
                    }
                }
                StageManager.getInstance().redirectTo(o1, data);
            }
        }
        return o1;
    }

    private void inject(Object target, Object proxy) {
        Class clazz = target.getClass();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(target);
                field.set(proxy, value);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
    }
}
