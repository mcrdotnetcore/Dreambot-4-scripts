import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GUI extends JFrame {
    private JRadioButton meleeRadio, rangeRadio, magicRadio;
    private ButtonGroup combatTypeGroup;
    private JPanel combatStylePanel;
    private JRadioButton attackRadio, strengthRadio, defenceRadio;
    private ButtonGroup combatStyleGroup;
    private JTextField enemyNamesField;
    private JTextField itemNamesField;
    private JButton startButton;

    // Timer and slider
    private JCheckBox enableScriptTimerCheck;
    private JSlider endScriptSlider;

    public GUI() {
        setTitle("Combat Style & Enemy Selector");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Combat type panel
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

        // Melee style panel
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

        // Show/hide melee style panel
        ActionListener combatTypeListener = e -> {
            combatStylePanel.setVisible(meleeRadio.isSelected());
            if (!meleeRadio.isSelected()) combatStyleGroup.clearSelection();
            pack();
        };
        meleeRadio.addActionListener(combatTypeListener);
        rangeRadio.addActionListener(combatTypeListener);
        magicRadio.addActionListener(combatTypeListener);

        // Enemy names input
        JPanel enemyPanel = new JPanel(new BorderLayout());
        enemyPanel.setBorder(BorderFactory.createTitledBorder("Enemy Names (comma separated, in priority order)"));
        enemyNamesField = new JTextField("Hill Giant");
        enemyPanel.add(enemyNamesField, BorderLayout.CENTER);

        // Items to loot
        JPanel itemPanel = new JPanel(new BorderLayout());
        itemPanel.setBorder(BorderFactory.createTitledBorder("Item Names (comma separated, in priority order)"));
        itemNamesField = new JTextField("Coins, Air rune, Fire rune, Cosmic rune, Chaos rune, Nature rune, Law rune, Death rune, Iron arrow, Steel arrow, Giant key, Onion seed, Potato seed, Cabbage seed, Tomato seed, Sweetcorn seed, Strawberry seed, Watermelon seed, Snape grass seed, Rune spear, Shield left half, Dragon spear, Loop half of key, Tooth half of key, Rune javelin, Big bones");
        itemPanel.add(itemNamesField, BorderLayout.CENTER);

        // Timer and slider panel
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

        // Start button
        startButton = new JButton("Start");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(startButton);

        // Layout
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(combatPanel);
        topPanel.add(combatStylePanel);
        topPanel.add(enemyPanel);
        topPanel.add(itemPanel); // <- add the item panel so the second text field shows
        topPanel.add(timerPanel);

        add(topPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(400, 340));
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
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

    public List<String> getEnemyNames() {
        return Arrays.stream(enemyNamesField.getText().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public List<String> getItemNames() {
        return Arrays.stream(itemNamesField.getText().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public boolean isScriptTimerEnabled() {
        return enableScriptTimerCheck.isSelected();
    }

    public int getEndScriptSlider() {
        return endScriptSlider.getValue();
    }
}