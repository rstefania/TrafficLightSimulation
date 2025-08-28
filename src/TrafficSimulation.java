import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

//light colors
enum LightColor {
    RED,
    YELLOW,
    GREEN
}

//observer
interface LightObserver {
    void update(LightColor c);
}

//traffic light (subject)
class TrafficLight {
    private final List<LightObserver> observers = new ArrayList<>();
    private LightColor color = LightColor.RED;

    public void add(LightObserver o) {
        observers.add(o);
    }

    public LightColor color() {
        return color;
    }

    public void set(LightColor c) {
        color = c;
        for (LightObserver o : observers) {
            o.update(c);
        }
    }
}

//car (observer)
class Car implements LightObserver {
    enum Dir { RIGHT_TO_LEFT, DOWN_TO_UP }
    enum Phase { APPROACH, COMMITTED, EXIT, DONE }

    static final int LEN = 40;
    static final int WID = 20;

    double x;
    double y;
    double stop;
    double clear;
    double speed;
    Dir dir;
    boolean green = false;
    Phase phase = Phase.APPROACH;

    public Car(Dir dir, TrafficLight light, double startX, double startY, double stopPos, double clearPos, double speed) {

        this.dir = dir;
        this.x = startX;
        this.y = startY;
        this.stop = stopPos;
        this.clear = clearPos;
        this.speed = speed;

        light.add(this);
    }

    @Override
    public void update(LightColor c) {
        if (c == LightColor.GREEN) {
            green = true;
        } else {
            green = false;
        }
    }

    public boolean finished() {
        return phase == Phase.DONE;
    }

    public void tick() {
        if (phase == Phase.DONE) return;

        if (dir == Dir.RIGHT_TO_LEFT) {
            double front = x;
            double nextFront = front - speed;

            switch (phase) {
                case APPROACH: {
                    if (!green) {
                        if (front > stop && nextFront <= stop) {
                            x = stop;
                            return;
                        }
                        if (front <= stop) {
                            x = stop;
                            return;
                        }
                    }
                    x -= speed;
                    if (x <= stop) {
                        phase = Phase.COMMITTED;
                    }
                    break;
                }
                case COMMITTED: {
                    x -= speed;
                    double rear = x + LEN;
                    if (rear <= clear) {
                        phase = Phase.EXIT;
                    }
                    break;
                }
                case EXIT: {
                    x -= speed;
                    if (x + LEN < 0) {
                        phase = Phase.DONE;
                    }
                    break;
                }
                case DONE: {
                    break;
                }
            }
        } else { // DOWN_TO_UP
            double front = y;
            double nextFront = front - speed;

            switch (phase) {
                case APPROACH: {
                    if (!green) {
                        if (front > stop && nextFront <= stop) {
                            y = stop;
                            return;
                        }
                        if (front <= stop) {
                            y = stop;
                            return;
                        }
                    }
                    y -= speed;
                    if (y <= stop) {
                        phase = Phase.COMMITTED;
                    }
                    break;
                }
                case COMMITTED: {
                    y -= speed;
                    double rear = y + LEN;
                    if (rear <= clear) {
                        phase = Phase.EXIT;
                    }
                    break;
                }
                case EXIT: {
                    y -= speed;
                    if (y + LEN < 0) {
                        phase = Phase.DONE;
                    }
                    break;
                }
                case DONE: {
                    break;
                }
            }
        }
    }

    public void draw(Graphics2D g) {
        if (finished()) return;

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if (dir == Dir.DOWN_TO_UP) {
            drawWheels(g,
                    new Rectangle((int) x - 6, (int) y - 6, 10, 12),
                    new Rectangle((int) (x + WID - 4), (int) y - 6, 10, 12),
                    new Rectangle((int) x - 6, (int) (y + LEN - 6), 10, 12),
                    new Rectangle((int) (x + WID - 4), (int) (y + LEN - 6), 10, 12)
            );

            g.setColor(new Color(25, 115, 255));
            g.fillRoundRect((int) x, (int) y, WID, LEN, 10, 10);

            g.setColor(new Color(180, 220, 255));
            g.fillRoundRect((int) x + 3, (int) y + 8, WID - 6, LEN - 20, 8, 8);
        } else { // RIGHT_TO_LEFT
            drawWheels(g,
                    new Rectangle((int) x - 6, (int) y - 6, 10, 12),
                    new Rectangle((int) x - 6, (int) (y + WID - 6), 10, 12),
                    new Rectangle((int) (x + LEN - 6), (int) y - 6, 10, 12),
                    new Rectangle((int) (x + LEN - 6), (int) (y + WID - 6), 10, 12)
            );

            g.setColor(new Color(25, 115, 255));
            g.fillRoundRect((int) x, (int) y, LEN, WID, 10, 10);

            g.setColor(new Color(180, 220, 255));
            g.fillRoundRect((int) x + 8, (int) y + 3, LEN - 20, WID - 6, 8, 8);
        }
    }

    private void drawWheels(Graphics2D g, Rectangle... r) {
        g.setColor(new Color(30, 30, 30));
        for (Rectangle rr : r) {
            g.fillRoundRect(rr.x, rr.y, rr.width, rr.height, 6, 6);
        }
    }
}

//intersection drawing
class IntersectionPanel extends JPanel {
    static final int ROAD_W = 120;
    static final int DASH = 18;
    static final int GAP = 14;

    static final int BOX_W = 48;
    static final int BOX_H = 74;
    static final int BULB = 14;
    static final int POLE_H = 34;

    final TrafficLight lightRight;
    final TrafficLight lightDown;
    final Car carRight;
    final Car carBottom;

    public IntersectionPanel(TrafficLight rightLight,
                             TrafficLight downLight,
                             Car right,
                             Car bottom) {

        this.lightRight = rightLight;
        this.lightDown = downLight;
        this.carRight = right;
        this.carBottom = bottom;

        setBackground(new Color(235, 235, 235));
        setDoubleBuffered(true);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int W = getWidth();
        int H = getHeight();
        int cx = W / 2;
        int cy = H / 2;
        int half = ROAD_W / 2;

        // roads
        g.setColor(new Color(110, 110, 110));
        g.fillRect(0, cy - half, W, ROAD_W);
        g.fillRect(cx - half, 0, ROAD_W, H);

        // dashed center lines
        g.setColor(new Color(220, 220, 220));
        for (int x = 0; x < W; x += DASH + GAP) {
            g.fillRect(x, cy - 2, DASH, 4);
        }
        for (int y = 0; y < H; y += DASH + GAP) {
            g.fillRect(cx - 2, y, 4, DASH);
        }

        // stop lines
        g.setColor(Color.WHITE);
        g.fillRect(cx + half - 6, cy - half, 4, ROAD_W);          // for RIGHT→LEFT
        g.fillRect(cx - half, cy + half - 6, ROAD_W, 4);          // for DOWN→UP

        // traffic lights
        drawLight(g, cx + half + 12, cy - half - BOX_H - 24, lightRight);
        drawLight(g, cx + half + 12, cy + half + 12, lightDown);

        // cars
        carRight.draw(g);
        carBottom.draw(g);
    }

    private void drawLight(Graphics2D g, int x, int y, TrafficLight L) {
        g.setColor(new Color(70, 70, 70));
        g.fillRect(x + (BOX_W - 10) / 2, y + BOX_H, 10, POLE_H);

        g.setColor(new Color(25, 25, 25));
        g.fillRoundRect(x, y, BOX_W, BOX_H, 10, 10);

        int bx = x + (BOX_W - BULB) / 2;
        int redY = y + 8;
        int yellowY = redY + 20;
        int greenY = yellowY + 20;

        g.setColor(L.color() == LightColor.RED ? Color.RED : new Color(70, 0, 0));
        g.fillOval(bx, redY, BULB, BULB);

        g.setColor(L.color() == LightColor.YELLOW ? Color.YELLOW : new Color(70, 70, 0));
        g.fillOval(bx, yellowY, BULB, BULB);

        g.setColor(L.color() == LightColor.GREEN ? new Color(0, 200, 0) : new Color(0, 70, 0));
        g.fillOval(bx, greenY, BULB, BULB);
    }
}

//frame + timers
public class TrafficSimulation extends JFrame {
    static final int WIN_W = 900;
    static final int WIN_H = 600;

    private Timer anim;
    private Timer lights;

    public TrafficSimulation() {
        setTitle("Traffic Light Simulation");
        setSize(WIN_W, WIN_H);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        int cx = WIN_W / 2;
        int cy = WIN_H / 2;
        int half = IntersectionPanel.ROAD_W / 2;
        int lane = IntersectionPanel.ROAD_W / 4;

        TrafficLight rightLight = new TrafficLight();
        TrafficLight downLight = new TrafficLight();

        double speed = 2.2;

        //boundaries of the intersection - right car
        double stopXRight = cx + half - 8; // cx - center X of the window, half - half the road width
        double clearXRight = cx - half - 8;

        Car right = new Car(
                Car.Dir.RIGHT_TO_LEFT,
                rightLight,
                stopXRight + 180,
                cy - lane - (Car.WID / 2.0) - 20,
                stopXRight,
                clearXRight,
                speed
        );

        //boundaries of the intersection - left car
        double stopYDown = cy + half - 8;
        double clearYDown = cy - half - 8;

        Car bottom = new Car(
                Car.Dir.DOWN_TO_UP,
                downLight,
                cx + lane - Car.WID / 2.0,
                WIN_H + 60,
                stopYDown,
                clearYDown,
                speed
        );

        IntersectionPanel panel = new IntersectionPanel(
                rightLight,
                downLight,
                right,
                bottom
        );
        add(panel);

        rightLight.set(LightColor.GREEN);
        downLight.set(LightColor.RED);

        anim = new Timer(16, (ActionEvent ignored) -> {
            right.tick();
            bottom.tick();
            panel.repaint();

            if (right.finished() && bottom.finished()) {
                anim.stop();
                if (lights != null){
                    lights.stop();
                }
            }
        });
        anim.start();

        //trafic light cycle
        lights = new Timer(1000, null);
        lights.addActionListener(new java.awt.event.ActionListener() {
            int phase = 0;
            int sec = 0;

            @Override
            public void actionPerformed(ActionEvent ignored) {
                sec++;
                switch (phase) {
                    case 0: {
                        rightLight.set(LightColor.GREEN);
                        downLight.set(LightColor.RED);
                        if (sec >= 6) {
                            sec = 0;
                            phase = 1;
                        }
                        break;
                    }
                    case 1: {
                        rightLight.set(LightColor.RED);
                        downLight.set(LightColor.RED);
                        if (sec >= 1) {
                            sec = 0;
                            phase = 2;
                        }
                        break;
                    }
                    case 2: {
                        rightLight.set(LightColor.RED);
                        downLight.set(LightColor.GREEN);
                        if (sec >= 6) {
                            sec = 0;
                            phase = 3;
                        }
                        break;
                    }
                    case 3: {
                        rightLight.set(LightColor.RED);
                        downLight.set(LightColor.RED);
                        lights.stop();
                        break;
                    }
                }
            }
        });
        lights.start();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (anim != null) anim.stop();
                if (lights != null) lights.stop();
            }
        });
    }

    public static void main(String[] args) {
        TrafficSimulation app = new TrafficSimulation();
        app.setVisible(true);
    }
}
