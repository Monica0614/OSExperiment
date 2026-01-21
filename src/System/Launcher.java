package System;

// 导入 Swing 库中的类，支持图形用户界面开发
import javax.swing.*;

public class Launcher {
    // 主方法，程序入口
    public static void main(String[] args) {
        // 使用 Swing 的线程安全机制，在事件分发线程（EDT）中执行 GUI 创建操作
        SwingUtilities.invokeLater(() -> {
            // 创建并显示主界面窗口，MainFrame 应该是继承自 JFrame 的自定义类
            new MainFrame();
        });
    }
}
