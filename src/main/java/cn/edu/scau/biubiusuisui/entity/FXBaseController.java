package cn.edu.scau.biubiusuisui.entity;

import cn.edu.scau.biubiusuisui.annotation.FXController;
import cn.edu.scau.biubiusuisui.annotation.FXWindow;
import cn.edu.scau.biubiusuisui.config.FXMLLoaderPlus;
import cn.edu.scau.biubiusuisui.config.FXPlusApplication;
import cn.edu.scau.biubiusuisui.utils.StringUtils;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.util.Map;

public class FXBaseController extends Pane {
    protected String name = "";
    private Stage stage;
    private boolean isController = false;
    private boolean isWindow = false;

    public FXBaseController(String name) {
        this.name = name;
    }

    public FXBaseController() {
        FXController fxController = null;
        Annotation[] annotations = getClass().getAnnotations();
        for (Annotation annotation : annotations) {
            if (annotation.annotationType().equals(FXController.class)) {
                fxController = (FXController) annotation;
                isController = true;
            }
            if (annotation.annotationType().equals(FXWindow.class)) {
                isWindow = true;
            }
        }
        if (isController && FXPlusApplication.IS_SCENE_BUILDER) {
            FXMLLoaderPlus fxmlLoader = new FXMLLoaderPlus(getClass().getClassLoader().getResource(fxController.path()));
            fxmlLoader.setRoot(this);
            fxmlLoader.setController(this);
            fxmlLoader.setShow(true);
            try {
                fxmlLoader.load();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void initialize() {
    }

    public void showStage() {
        if (isWindow) {
            this.stage.show();
        }
    }

    public void closeStage() {
        if (isWindow) {
            this.stage.close();
        }
    }

    public String getName() {
        if ("".equals(name) || name == null) {
            return StringUtils.getBaseClassName(getClass().getSimpleName());
        } else {
            return StringUtils.getBaseClassName(getClass().getSimpleName()) + "#" + name;
        }
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isController() {
        return isController;
    }

    public void setController(boolean controller) {
        isController = controller;
    }

    public boolean isWindow() {
        return isWindow;
    }

    public void setWindow(boolean window) {
        isWindow = window;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public <T> T getWindowData(String key) {
        return FXWindowData.getData(getName(), key);
    }

    public Map<String, Object> getAllWindowData() {
        return FXWindowData.getAllData(getName());
    }

    public void clearWindowData() {
        FXWindowData.clearData(getName());
    }

    public boolean hasWindowData() {
        return FXWindowData.hasData(getName());
    }
}
