import java.awt.Dimension;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import manager.StorageManager;
import ui.AppShell;
import ui.components.Icons;

/** Main application window. */
public class FocusFlow extends JFrame {
    private final StorageManager storage = new StorageManager();

    public FocusFlow() {
        super("Focus Flow");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1400, 860);
        setIconImage(createIcon());
        setContentPane(new AppShell(storage));
        setExtendedState(MAXIMIZED_BOTH);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { storage.save(); }
        });
    }

    private static Image createIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new java.awt.Color(107, 143, 94));
        g.fillOval(2, 2, 60, 60);
        Icons.draw(g, Icons.Type.LEAF, 16, 16, 32, java.awt.Color.WHITE);
        g.dispose();
        return img;
    }
}
