import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class JaikinCurve extends JPanel implements MouseListener, KeyListener, ActionListener {
    private final List<Point> points = new ArrayList<>();
    private List<Point> newPoints = new ArrayList<>();
    private boolean showSmoothed = false;
    private int counter = 1;
    private final Timer timer;

    public JaikinCurve() {
        setBackground(Color.BLACK);
        addMouseListener(this);
        addKeyListener(this);
        setFocusable(true);
        timer = new Timer(16, this);
        timer.start();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.WHITE);
        g.drawString("Click to add points, Delete to clear, Enter to smooth, Esc to exit", 10, 20);
        g.setColor(Color.yellow);
        g.drawString("Animation steps " + (counter / 60) + "/7", 10, 40);

        // Draw raw points
        g.setColor(Color.WHITE);
        for (Point p : points) {
            g.drawOval(p.x - 3, p.y - 3, 6, 6);
        }

        // Draw smoothed curve
        if (showSmoothed && newPoints.size() > 1) {
            if (counter == 480) {
                counter = 1;
                newPoints = new ArrayList<>(points);
            }
            if (counter % 60 == 0) {
                newPoints = Jaikin(newPoints);
            }
            counter++;

            g.setColor(Color.GREEN);
            for (int i = 0; i < newPoints.size() - 1; i++) {
                Point a = newPoints.get(i);
                Point b = newPoints.get(i + 1);
                g.drawLine(a.x, a.y, b.x, b.y);
            }
        }
    }

    private List<Point> Jaikin(List<Point> pts) {
        if (pts.size() < 2)
            return new ArrayList<>(pts);

        List<Point> result = new ArrayList<>();
        double percent = 0.25;

        // keep first point
        result.add(pts.get(0));

        for (int i = 0; i < pts.size() - 1; i++) {
            Point p0 = pts.get(i);
            Point p1 = pts.get(i + 1);

            int qx = (int) (p0.x + (p1.x - p0.x) * percent);
            int qy = (int) (p0.y + (p1.y - p0.y) * percent);

            int rx = (int) (p0.x + (p1.x - p0.x) * (1.0 - percent));
            int ry = (int) (p0.y + (p1.y - p0.y) * (1.0 - percent));

            result.add(new Point(qx, qy));
            result.add(new Point(rx, ry));
        }

        // keep last point
        result.add(pts.get(pts.size() - 1));

        return result;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        points.add(e.getPoint());
        if (showSmoothed) {
            newPoints.add(e.getPoint());
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_ESCAPE -> System.exit(0);
            case KeyEvent.VK_DELETE -> {
                points.clear();
                newPoints.clear();
                showSmoothed = false;
                counter = 1;
            }
            case KeyEvent.VK_ENTER -> {
                newPoints = new ArrayList<>(points);
                showSmoothed = true;
            }
        }
    }

    public void Clear() {
        points.clear();
        newPoints.clear();
        showSmoothed = false;
        counter = 1;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        repaint();
    }

    // Unused interface methods becouse we only need some of them
    // and we can't use abstract class because we need to extend JPanel
    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Jaikin Curve");
        JaikinCurve panel = new JaikinCurve();
        frame.add(panel);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        }
}
