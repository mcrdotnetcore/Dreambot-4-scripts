// java
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class GUI extends JFrame {
    private JRadioButton meleeRadio, rangeRadio, magicRadio;
    private ButtonGroup combatTypeGroup;
    private JPanel combatStylePanel;
    private JRadioButton attackRadio, strengthRadio, defenceRadio;
    private ButtonGroup combatStyleGroup;
    private JCheckBox enableScriptTimerCheck;
    private JSlider endScriptSlider;
    private JButton startButton;

    public GUI() {
        setTitle("Combat Style & Timer");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        JPanel combatPanel = new JPanel();
        combatPanel.setBorder(BorderFactory.createTitledBorder("Combat Type"));
        meleeRadio = new JRadioButton("Melee");
        rangeRadio = new JRadioButton("Range");
        magicRadio = new JRadioButton("Magic");
        combatTypeGroup = new ButtonGroup();
        combatTypeGroup.add(meleeRadio);
        combatTypeGroup.add(rangeRadio);
        combatTypeGroup.add(magicRadio);
        combatPanel.add(meleeRadio);
        combatPanel.add(rangeRadio);
        combatPanel.add(magicRadio);

        combatStylePanel = new JPanel();
        combatStylePanel.setBorder(BorderFactory.createTitledBorder("Melee Style"));
        attackRadio = new JRadioButton("Attack");
        strengthRadio = new JRadioButton("Strength");
        defenceRadio = new JRadioButton("Defence");
        combatStyleGroup = new ButtonGroup();
        combatStyleGroup.add(attackRadio);
        combatStyleGroup.add(strengthRadio);
        combatStyleGroup.add(defenceRadio);
        combatStylePanel.add(attackRadio);
        combatStylePanel.add(strengthRadio);
        combatStylePanel.add(defenceRadio);
        combatStylePanel.setVisible(false);

        ActionListener combatTypeListener = e -> {
            boolean melee = meleeRadio.isSelected();
            combatStylePanel.setVisible(melee);
            if (!melee) combatStyleGroup.clearSelection();
            combatStylePanel.revalidate();
            combatStylePanel.repaint();
        };
        meleeRadio.addActionListener(combatTypeListener);
        rangeRadio.addActionListener(combatTypeListener);
        magicRadio.addActionListener(combatTypeListener);

        enableScriptTimerCheck = new JCheckBox("Enable Script Timer", false);
        endScriptSlider = new JSlider(1, 6, 3);
        endScriptSlider.setMajorTickSpacing(1);
        endScriptSlider.setPaintTicks(true);
        endScriptSlider.setPaintLabels(true);
        endScriptSlider.setBorder(BorderFactory.createTitledBorder("Script timer hours"));
        endScriptSlider.setEnabled(false);
        enableScriptTimerCheck.addItemListener(e -> endScriptSlider.setEnabled(enableScriptTimerCheck.isSelected()));

        JPanel timerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        timerPanel.add(enableScriptTimerCheck);
        timerPanel.add(endScriptSlider);

        startButton = new JButton("Start");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(startButton);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(combatPanel);
        topPanel.add(combatStylePanel);
        topPanel.add(timerPanel);

        add(topPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(400, 260));
        pack();
        // Removed: setLocationRelativeTo(null);
        // Visibility controlled from Main.
    }

    public JButton getStartButton() { return startButton; }
    public String getSelectedCombatType() {
        if (meleeRadio.isSelected()) return "Melee";
        if (rangeRadio.isSelected()) return "Range";
        if (magicRadio.isSelected()) return "Magic";
        return null;
    }
    public String getSelectedCombatStyle() {
        if (attackRadio.isSelected()) return "Attack";
        if (strengthRadio.isSelected()) return "Strength";
        if (defenceRadio.isSelected()) return "Defence";
        return null;
    }
    public boolean isScriptTimerEnabled() { return enableScriptTimerCheck.isSelected(); }
    public int getEndScriptSlider() { return endScriptSlider.getValue(); }
}