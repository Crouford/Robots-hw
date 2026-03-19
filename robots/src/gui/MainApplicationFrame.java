package gui;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.beans.PropertyVetoException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import log.Logger;

public class MainApplicationFrame extends JFrame
{
    private static final String CONFIG_FILE_NAME = ".robots_program.properties";

    private final JDesktopPane desktopPane = new JDesktopPane();
    private final Path configPath = Paths.get(System.getProperty("user.home"), CONFIG_FILE_NAME);

    private LogWindow logWindow;
    private GameWindow gameWindow;

    static {
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
    }

    public MainApplicationFrame() {
        int inset = 50;
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setBounds(inset, inset,
                screenSize.width  - inset * 2,
                screenSize.height - inset * 2);

        setContentPane(desktopPane);

        logWindow = createLogWindow();
        addWindow(logWindow);

        gameWindow = new GameWindow();
        gameWindow.setSize(400, 400);
        addWindow(gameWindow);

        restoreWindowsGeometry();

        setJMenuBar(generateMenuBar());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                exitApplication();
            }
        });
    }

    protected LogWindow createLogWindow()
    {
        LogWindow logWindow = new LogWindow(Logger.getDefaultLogSource());
        logWindow.setLocation(10, 10);
        logWindow.setSize(300, 800);
        setMinimumSize(logWindow.getSize());
        logWindow.pack();
        Logger.debug("Протокол работает");
        return logWindow;
    }

    protected void addWindow(JInternalFrame frame)
    {
        desktopPane.add(frame);
        frame.setVisible(true);
    }

    private JMenuBar generateMenuBar()
    {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        JMenuItem exitMenuItem = new JMenuItem("Выход", KeyEvent.VK_X);
        exitMenuItem.addActionListener((event) -> {
            exitApplication();
        });
        fileMenu.add(exitMenuItem);

        JMenu lookAndFeelMenu = new JMenu("Режим отображения");
        lookAndFeelMenu.setMnemonic(KeyEvent.VK_V);
        lookAndFeelMenu.getAccessibleContext().setAccessibleDescription(
                "Управление режимом отображения приложения");

        {
            JMenuItem systemLookAndFeel = new JMenuItem("Системная схема", KeyEvent.VK_S);
            systemLookAndFeel.addActionListener((event) -> {
                setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                this.invalidate();
            });
            lookAndFeelMenu.add(systemLookAndFeel);
        }

        {
            JMenuItem crossplatformLookAndFeel = new JMenuItem("Универсальная схема", KeyEvent.VK_S);
            crossplatformLookAndFeel.addActionListener((event) -> {
                setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                this.invalidate();
            });
            lookAndFeelMenu.add(crossplatformLookAndFeel);
        }

        JMenu testMenu = new JMenu("Тесты");
        testMenu.setMnemonic(KeyEvent.VK_T);
        testMenu.getAccessibleContext().setAccessibleDescription(
                "Тестовые команды");

        {
            JMenuItem addLogMessageItem = new JMenuItem("Сообщение в лог", KeyEvent.VK_S);
            addLogMessageItem.addActionListener((event) -> {
                Logger.debug("Новая строка");
            });
            testMenu.add(addLogMessageItem);
        }

        menuBar.add(fileMenu);
        menuBar.add(lookAndFeelMenu);
        menuBar.add(testMenu);

        return menuBar;
    }

    private void exitApplication() {
        int result = JOptionPane.showConfirmDialog(
                this,
                "Вы действительно хотите выйти из приложения?",
                "Подтверждение выхода",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            saveWindowsGeometry();
            System.exit(0);
        }
    }

    private void saveWindowsGeometry() {
        Properties properties = new Properties();

        saveFrameState(properties, "main", this);
        saveInternalFrameState(properties, "log", logWindow);
        saveInternalFrameState(properties, "game", gameWindow);

        try (OutputStream outputStream = Files.newOutputStream(configPath)) {
            properties.store(outputStream, "Robots program window state");
        } catch (IOException e) {
            Logger.error("Не удалось сохранить состояние окон: " + e.getMessage());
        }
    }

    private void restoreWindowsGeometry() {
        if (!Files.exists(configPath)) {
            return;
        }

        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(configPath)) {
            properties.load(inputStream);

            restoreFrameState(properties, "main", this);
            restoreInternalFrameState(properties, "log", logWindow);
            restoreInternalFrameState(properties, "game", gameWindow);
        } catch (IOException e) {
            Logger.error("Не удалось восстановить состояние окон: " + e.getMessage());
        }
    }

    private void saveFrameState(Properties properties, String prefix, JFrame frame) {
        Rectangle bounds = frame.getBounds();
        properties.setProperty(prefix + ".x", Integer.toString(bounds.x));
        properties.setProperty(prefix + ".y", Integer.toString(bounds.y));
        properties.setProperty(prefix + ".width", Integer.toString(bounds.width));
        properties.setProperty(prefix + ".height", Integer.toString(bounds.height));
        properties.setProperty(prefix + ".extendedState", Integer.toString(frame.getExtendedState()));
    }

    private void restoreFrameState(Properties properties, String prefix, JFrame frame) {
        Rectangle bounds = readBounds(properties, prefix);
        if (bounds != null) {
            frame.setBounds(bounds);
        }
        frame.setExtendedState(readInt(properties, prefix + ".extendedState", Frame.NORMAL));
    }

    private void saveInternalFrameState(Properties properties, String prefix, JInternalFrame frame) {
        Rectangle bounds = frame.getBounds();
        properties.setProperty(prefix + ".x", Integer.toString(bounds.x));
        properties.setProperty(prefix + ".y", Integer.toString(bounds.y));
        properties.setProperty(prefix + ".width", Integer.toString(bounds.width));
        properties.setProperty(prefix + ".height", Integer.toString(bounds.height));
        properties.setProperty(prefix + ".icon", Boolean.toString(frame.isIcon()));
        properties.setProperty(prefix + ".maximum", Boolean.toString(frame.isMaximum()));
    }

    private void restoreInternalFrameState(Properties properties, String prefix, JInternalFrame frame) {
        Rectangle bounds = readBounds(properties, prefix);
        if (bounds != null) {
            frame.setBounds(bounds);
        }

        try {
            frame.setMaximum(Boolean.parseBoolean(properties.getProperty(prefix + ".maximum", "false")));
            frame.setIcon(Boolean.parseBoolean(properties.getProperty(prefix + ".icon", "false")));
        } catch (PropertyVetoException e) {
            Logger.error("Не удалось восстановить состояние окна '" + frame.getTitle() + "': " + e.getMessage());
        }
    }

    private Rectangle readBounds(Properties properties, String prefix) {
        try {
            String x = properties.getProperty(prefix + ".x");
            String y = properties.getProperty(prefix + ".y");
            String width = properties.getProperty(prefix + ".width");
            String height = properties.getProperty(prefix + ".height");

            if (x == null || y == null || width == null || height == null) {
                return null;
            }

            return new Rectangle(
                    Integer.parseInt(x),
                    Integer.parseInt(y),
                    Integer.parseInt(width),
                    Integer.parseInt(height)
            );
        } catch (NumberFormatException e) {
            Logger.error("Некорректные координаты окна в конфигурации: " + prefix);
            return null;
        }
    }

    private int readInt(Properties properties, String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private void setLookAndFeel(String className)
    {
        try
        {
            UIManager.setLookAndFeel(className);
            SwingUtilities.updateComponentTreeUI(this);
        }
        catch (ClassNotFoundException | InstantiationException
               | IllegalAccessException | UnsupportedLookAndFeelException e)
        {
            // just ignore
        }
    }
}