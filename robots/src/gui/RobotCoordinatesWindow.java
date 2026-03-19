package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class RobotCoordinatesWindow extends JInternalFrame implements Observer
{
    private final JLabel xLabel = new JLabel();
    private final JLabel yLabel = new JLabel();
    private final JLabel directionLabel = new JLabel();
    private final RobotModel model;

    public RobotCoordinatesWindow(RobotModel model) {
        super("Координаты робота", true, true, true, true);
        this.model = model;
        this.model.addObserver(this);

        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.add(xLabel);
        panel.add(yLabel);
        panel.add(directionLabel);

        getContentPane().add(panel, BorderLayout.CENTER);
        setSize(250, 120);

        updateLabels();
    }

    private void updateLabels() {
        xLabel.setText(String.format("X: %.2f", model.getRobotPositionX()));
        yLabel.setText(String.format("Y: %.2f", model.getRobotPositionY()));
        directionLabel.setText(String.format("Direction: %.4f rad", model.getRobotDirection()));
    }

    @Override
    public void update(Observable o, Object arg) {
        updateLabels();
    }
}