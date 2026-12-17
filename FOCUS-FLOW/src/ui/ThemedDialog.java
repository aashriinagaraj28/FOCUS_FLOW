package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import manager.ThemeManager.Role;
import ui.components.*;

/** Base class for all custom themed dialogs. */
public class ThemedDialog extends JDialog {
    protected final JPanel form = Fx.panel(new GridBagLayout());
    protected final JPanel buttons = Fx.panel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    private int row = 0;

    public ThemedDialog(Window owner, String title, String subtitle) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        RoundedPanel root = new RoundedPanel(Role.BG, 0, false, new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(24, 28, 22, 28));
        setContentPane(root);
        JPanel head = Fx.panel(new BorderLayout(0, 4));
        head.add(new ThemedLabel(title, 22, true), BorderLayout.NORTH);
        if (subtitle != null && !subtitle.isEmpty()) head.add(new ThemedLabel(subtitle, 13, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
        root.add(head, BorderLayout.NORTH);
        JPanel formWrap = Fx.panel(new BorderLayout());
        formWrap.add(form, BorderLayout.NORTH);
        root.add(formWrap, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    protected void addRow(JComponent c) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = row++; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST; gc.insets = new Insets(0, 0, 12, 0);
        form.add(c, gc);
    }

    protected static JPanel labeled(String label, JComponent field) {
        JPanel p = Fx.panel(new BorderLayout(0, 5));
        p.add(new ThemedLabel(label, 12, true, ThemedLabel.Kind.MUTED), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    protected void addButton(RoundedButton b) { buttons.add(b); }

    public void showDialog() {
        pack();
        Dimension d = getSize();
        setSize(Math.max(d.width, 480), d.height);
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    // ---- simple message / confirm dialogs ---------------------------------------------
    public static void message(Component parent, String title, String text) {
        ThemedDialog d = new ThemedDialog(SwingUtilities.getWindowAncestor(parent), title, null);
        ThemedTextArea ta = new ThemedTextArea(3, 28, true);
        ta.setText(text);
        d.addRow(ta);
        RoundedButton ok = new RoundedButton("OK", RoundedButton.Style.PRIMARY);
        ok.addActionListener(e -> d.dispose());
        d.addButton(ok);
        d.getRootPane().setDefaultButton(ok);
        d.showDialog();
    }

    public static boolean confirm(Component parent, String title, String text, String yesLabel) {
        boolean[] result = {false};
        ThemedDialog d = new ThemedDialog(SwingUtilities.getWindowAncestor(parent), title, null);
        ThemedTextArea ta = new ThemedTextArea(3, 28, true);
        ta.setText(text);
        d.addRow(ta);
        RoundedButton no = new RoundedButton("Cancel", RoundedButton.Style.SECONDARY);
        RoundedButton yes = new RoundedButton(yesLabel, RoundedButton.Style.DANGER);
        no.addActionListener(e -> d.dispose());
        yes.addActionListener(e -> { result[0] = true; d.dispose(); });
        d.addButton(no);
        d.addButton(yes);
        d.showDialog();
        return result[0];
    }
}
