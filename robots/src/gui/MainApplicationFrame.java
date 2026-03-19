package gui;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyVetoException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import javax.swing.JDesktopPane;
import javax.swing.JInternalFrame;
import javax.swing.JFrame;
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
    private static final String CONFIG_FILE_NAME =
            System.getProperty("user.home") + "/.robots_program.properties";

    private final JDesktopPane desktopPane = new JDesktopPane();

    private final RobotModel robotModel;
    private final LogWindow logWindow;
    private final GameWindow gameWindow;
    private final RobotCoordinatesWindow coordinatesWindow;

    public MainApplicationFrame()
    {
        robotModel = new RobotModel();

        int inset = 50;
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setBounds(inset, inset,
                screenSize.width - inset * 2,
                screenSize.height - inset * 2);

        setContentPane(desktopPane);

        logWindow = createLogWindow();
        addWindow(logWindow);

        gameWindow = new GameWindow(robotModel);
        gameWindow.setSize(400, 400);
        gameWindow.setLocation(10, 10);
        addWindow(gameWindow);

        coordinatesWindow = new RobotCoordinatesWindow(robotModel);
        coordinatesWindow.setSize(250, 120);
        coordinatesWindow.setLocation(420, 10);
        addWindow(coordinatesWindow);

        restoreWindowState();

        setJMenuBar(generateMenuBar());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent e)
            {
                exitApplication();
            }
        });
    }

    protected LogWindow createLogWindow()
    {
        LogWindow logWindow = new LogWindow(Logger.getDefaultLogSource());
        logWindow.setLocation(10, 420);
        logWindow.setSize(300, 200);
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
        fileMenu.getAccessibleContext().setAccessibleDescription("Команды работы с приложением");

        JMenuItem exitItem = new JMenuItem("Выход", KeyEvent.VK_X);
        exitItem.addActionListener((event) -> exitApplication());
        fileMenu.add(exitItem);

        JMenu lookAndFeelMenu = new JMenu("Режим отображения");
        lookAndFeelMenu.setMnemonic(KeyEvent.VK_V);
        lookAndFeelMenu.getAccessibleContext().setAccessibleDescription(
                "Управление режимом отображения приложения");

        JMenuItem systemLookAndFeel = new JMenuItem("Системная схема", KeyEvent.VK_S);
        systemLookAndFeel.addActionListener((event) -> {
            setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            invalidate();
        });
        lookAndFeelMenu.add(systemLookAndFeel);

        JMenuItem crossPlatformLookAndFeel = new JMenuItem("Универсальная схема", KeyEvent.VK_U);
        crossPlatformLookAndFeel.addActionListener((event) -> {
            setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            invalidate();
        });
        lookAndFeelMenu.add(crossPlatformLookAndFeel);

        JMenu testMenu = new JMenu("Тесты");
        testMenu.setMnemonic(KeyEvent.VK_T);
        testMenu.getAccessibleContext().setAccessibleDescription("Тестовые команды");

        JMenuItem addLogMessageItem = new JMenuItem("Сообщение в лог", KeyEvent.VK_S);
        addLogMessageItem.addActionListener((event) -> Logger.debug("Новая строка"));
        testMenu.add(addLogMessageItem);

        menuBar.add(fileMenu);
        menuBar.add(lookAndFeelMenu);
        menuBar.add(testMenu);

        return menuBar;
    }

    private void exitApplication()
    {
        int result = JOptionPane.showConfirmDialog(
                this,
                "Вы действительно хотите выйти из приложения?",
                "Подтверждение выхода",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION)
        {
            saveWindowState();
            System.exit(0);
        }
    }

    private void saveWindowState()
    {
        Properties properties = new Properties();

        properties.setProperty("main.x", Integer.toString(getX()));
        properties.setProperty("main.y", Integer.toString(getY()));
        properties.setProperty("main.width", Integer.toString(getWidth()));
        properties.setProperty("main.height", Integer.toString(getHeight()));
        properties.setProperty("main.state", Integer.toString(getExtendedState()));

        saveInternalFrameState(properties, "log", logWindow);
        saveInternalFrameState(properties, "game", gameWindow);
        saveInternalFrameState(properties, "coords", coordinatesWindow);

        try (FileOutputStream outputStream = new FileOutputStream(CONFIG_FILE_NAME))
        {
            properties.store(outputStream, "Robot application window settings");
        }
        catch (IOException e)
        {
            Logger.error("Не удалось сохранить состояние окон: " + e.getMessage());
        }
    }

    private void saveInternalFrameState(Properties properties, String prefix, JInternalFrame frame)
    {
        properties.setProperty(prefix + ".x", Integer.toString(frame.getX()));
        properties.setProperty(prefix + ".y", Integer.toString(frame.getY()));
        properties.setProperty(prefix + ".width", Integer.toString(frame.getWidth()));
        properties.setProperty(prefix + ".height", Integer.toString(frame.getHeight()));
        properties.setProperty(prefix + ".icon", Boolean.toString(frame.isIcon()));
        properties.setProperty(prefix + ".maximum", Boolean.toString(frame.isMaximum()));
    }

    private void restoreWindowState()
    {
        Properties properties = new Properties();

        try (FileInputStream inputStream = new FileInputStream(CONFIG_FILE_NAME))
        {
            properties.load(inputStream);

            setBounds(
                    Integer.parseInt(properties.getProperty("main.x", Integer.toString(getX()))),
                    Integer.parseInt(properties.getProperty("main.y", Integer.toString(getY()))),
                    Integer.parseInt(properties.getProperty("main.width", Integer.toString(getWidth()))),
                    Integer.parseInt(properties.getProperty("main.height", Integer.toString(getHeight())))
            );
            setExtendedState(Integer.parseInt(
                    properties.getProperty("main.state", Integer.toString(JFrame.NORMAL))));

            restoreInternalFrameState(properties, "log", logWindow);
            restoreInternalFrameState(properties, "game", gameWindow);
            restoreInternalFrameState(properties, "coords", coordinatesWindow);
        }
        catch (IOException | NumberFormatException e)
        {
            Logger.debug("Файл конфигурации не найден или поврежден, используются настройки по умолчанию");
        }
    }

    private void restoreInternalFrameState(Properties properties, String prefix, JInternalFrame frame)
    {
        frame.setBounds(
                Integer.parseInt(properties.getProperty(prefix + ".x", Integer.toString(frame.getX()))),
                Integer.parseInt(properties.getProperty(prefix + ".y", Integer.toString(frame.getY()))),
                Integer.parseInt(properties.getProperty(prefix + ".width", Integer.toString(frame.getWidth()))),
                Integer.parseInt(properties.getProperty(prefix + ".height", Integer.toString(frame.getHeight())))
        );

        try
        {
            frame.setIcon(Boolean.parseBoolean(properties.getProperty(prefix + ".icon", "false")));
            frame.setMaximum(Boolean.parseBoolean(properties.getProperty(prefix + ".maximum", "false")));
        }
        catch (PropertyVetoException e)
        {
            Logger.error("Не удалось восстановить состояние окна " + frame.getTitle());
        }
    }

    private void setLookAndFeel(String className)
    {
        try
        {
            UIManager.setLookAndFeel(className);
            SwingUtilities.updateComponentTreeUI(this);
        }
        catch (ClassNotFoundException |
               InstantiationException |
               IllegalAccessException |
               UnsupportedLookAndFeelException e)
        {
            Logger.error("Не удалось изменить стиль приложения: " + e.getMessage());
        }
    }
}