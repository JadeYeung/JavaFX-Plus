package cn.edu.scau.biubiusuisui.stage;

import cn.edu.scau.biubiusuisui.entity.FXBaseController;
import cn.edu.scau.biubiusuisui.entity.FXWindowData;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StageManager {
    private static final Map<String, FXBaseController> windows = new ConcurrentHashMap<>();
    private static final ArrayDeque<FXBaseController> windowsStack = new ArrayDeque<>();

    private static class Holder {
        private static final StageManager INSTANCE = new StageManager();
    }

    private StageManager() {
    }

    public static StageManager getInstance() {
        return Holder.INSTANCE;
    }

    public void registerWindow(FXBaseController fxBaseControllerProxy) {
        if (fxBaseControllerProxy.isWindow()) {
            windows.put(fxBaseControllerProxy.getName(), fxBaseControllerProxy);
        }
    }

    public void closeStage(String controllerName) {
        FXBaseController controller = windows.get(controllerName);
        if (controller != null) {
            controller.closeStage();
        }
    }

    public void redirectTo(Object controller) {
        redirectTo(controller, null);
    }

    public void redirectTo(Object controller, Map<String, Object> data) {
        FXBaseController targetController = null;
        if (controller instanceof String) {
            targetController = windows.get(controller);
        } else if (controller instanceof FXBaseController) {
            targetController = (FXBaseController) controller;
        }

        if (targetController != null) {
            if (data != null && !data.isEmpty()) {
                FXWindowData.putAllData(targetController.getName(), data);
            }
            targetController.showStage();
        }
    }

    public FXBaseController getController(String name) {
        return windows.get(name);
    }
}
