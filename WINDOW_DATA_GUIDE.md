# JavaFX-Plus 窗口数据传递功能使用指南

## 概述

JavaFX-Plus 1.2.0 新增了窗口数据传递功能，解决了原框架无法在窗口跳转时传递数据的问题。

## 新增类和功能

### 1. FXWindowData
数据存储和管理类，提供静态方法来存取窗口数据。

### 2. @FXRedirect 注解增强
新增 `passData` 参数（默认 `false`），用于标记是否传递数据。

### 3. FXBaseController 增强
新增便捷方法来访问窗口数据：
- `getWindowData(String key)` - 获取单个数据
- `getAllWindowData()` - 获取所有数据
- `clearWindowData()` - 清除数据
- `hasWindowData()` - 检查是否有数据

### 4. StageManager 增强
新增 `redirectTo(Object controller, Map<String, Object> data)` 方法支持数据传递。

## 使用示例

### 发送数据

```java
@FXController(path = "redirectDemo/login.fxml")
@FXWindow(title = "登录", mainStage = true)
public class LoginController extends FXBaseController {
    
    @FXML
    private TextField usernameTF;
    
    @FXML
    private PasswordField passwordPF;
    
    @FXML
    public void loginClick() {
        // 创建数据
        Map<String, Object> data = new HashMap<>();
        data.put("username", usernameTF.getText());
        data.put("loginTime", System.currentTimeMillis());
        
        // 调用带数据的重定向方法
        redirectToSuccess(data);
    }
    
    @FXRedirect(close = true, passData = true)
    public String redirectToSuccess(Map<String, Object> data) {
        return "SuccessController";
    }
}
```

### 接收数据

```java
@FXController(path = "redirectDemo/success.fxml")
@FXWindow(title = "登录成功")
public class SuccessController extends FXBaseController {
    
    @FXML
    private Label welcomeLabel;
    
    @Override
    public void initialize() {
        // 检查是否有数据
        if (hasWindowData()) {
            // 获取单个数据
            String username = getWindowData("username");
            Long loginTime = getWindowData("loginTime");
            
            welcomeLabel.setText("欢迎, " + username + "!");
            
            // 处理完数据后，建议清除
            clearWindowData();
        }
    }
}
```

## API 详细说明

### FXWindowData

| 方法 | 说明 |
|------|------|
| `putData(String windowName, String key, Object value)` | 存储单个数据 |
| `putAllData(String windowName, Map<String, Object> data)` | 批量存储数据 |
| `<T> T getData(String windowName, String key)` | 获取单个数据（泛型） |
| `Map<String, Object> getAllData(String windowName)` | 获取所有数据 |
| `clearData(String windowName)` | 清除窗口数据 |
| `hasData(String windowName)` | 检查是否有数据 |

### FXBaseController 新增方法

| 方法 | 说明 |
|------|------|
| `<T> T getWindowData(String key)` | 获取当前窗口的单个数据 |
| `Map<String, Object> getAllWindowData()` | 获取当前窗口的所有数据 |
| `void clearWindowData()` | 清除当前窗口的数据 |
| `boolean hasWindowData()` | 检查当前窗口是否有数据 |

## 注意事项

1. 数据在窗口关闭后不会自动清除，建议使用 `clearWindowData()` 手动清理
2. 传递数据时，最后一个参数必须是 `Map<String, Object>` 类型
3. 数据使用静态 Map 存储，注意不要存入过大的对象
