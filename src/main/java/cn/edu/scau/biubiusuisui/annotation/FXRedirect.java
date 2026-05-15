package cn.edu.scau.biubiusuisui.annotation;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Inherited
public @interface FXRedirect {
    boolean close() default true;
    boolean passData() default false;
}
