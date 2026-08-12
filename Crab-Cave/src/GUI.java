import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GUI extends JFrame {
    private JButton startButton;
    private JSlider endScriptSlider;
    private JCheckBox enableScriptTimerCheck;
    private JCheckBox potionsCheck;

    // Spawn type radios
    JPanel spawnPanel = new JPanel();
    private JRadioButton oneSpawnRadio;
    private JRadioButton twoSpawnRadio;
    private JRadioButton threeSpawnRadio;
    private JRadioButton fourSpawnRadio;
    private ButtonGroup spawnGroup;

    // Combat type radios
    JPanel combatPanel = new JPanel();
    private JRadioButton meleeRadio;
    private JRadioButton rangeRadio;
    private JRadioButton magicRadio;
    private ButtonGroup combatTypeGroup;

    // Melee style radios (only visible if Melee is selected)
    private JPanel combatStylePanel;
    private JRadioButton attackRadio;
    private JRadioButton strengthRadio;
    private JRadioButton defenceRadio;
    private ButtonGroup combatStyleGroup;

    // Food type radios
    private JPanel foodTypePanel;
    private JRadioButton lobsterRadio;
    private JRadioButton monkfishRadio;
    private ButtonGroup foodTypeGroup;

    public GUI() {
        setTitle("Netcore Sand Crabs Cave");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Spawn selection panel
        spawnPanel.setBorder(BorderFactory.createTitledBorder("Spawn size"));
        oneSpawnRadio = new JRadioButton("1 Crab");
        twoSpawnRadio = new JRadioButton("2 Crabs");
        threeSpawnRadio = new JRadioButton("3 Crabs");
        fourSpawnRadio = new JRadioButton("4 Crabs");
        spawnGroup = new ButtonGroup();
        spawnGroup.add(oneSpawnRadio);
        spawnGroup.add(twoSpawnRadio);
        spawnGroup.add(threeSpawnRadio);
        spawnGroup.add(fourSpawnRadio);
        spawnPanel.add(oneSpawnRadio);
        spawnPanel.add(twoSpawnRadio);
        spawnPanel.add(threeSpawnRadio);
        spawnPanel.add(fourSpawnRadio);

        // Combat type panel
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

        // Melee style panel (hidden by default)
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

        // Show/hide melee style panel based on selection
        ActionListener combatTypeListener = e -> {
            combatStylePanel.setVisible(meleeRadio.isSelected());
            if (!meleeRadio.isSelected()) {
                combatStyleGroup.clearSelection();
            }
            pack();
        };
        meleeRadio.addActionListener(combatTypeListener);
        rangeRadio.addActionListener(combatTypeListener);
        magicRadio.addActionListener(combatTypeListener);

        // Food type panel
        foodTypePanel = new JPanel();
        foodTypePanel.setBorder(BorderFactory.createTitledBorder("Food Type"));
        lobsterRadio = new JRadioButton("Lobster");
        monkfishRadio = new JRadioButton("Monkfish");
        foodTypeGroup = new ButtonGroup();
        foodTypeGroup.add(lobsterRadio);
        foodTypeGroup.add(monkfishRadio);
        foodTypePanel.add(lobsterRadio);
        foodTypePanel.add(monkfishRadio);

        // Sliders and potions panel (horizontal layout)
        enableScriptTimerCheck = new JCheckBox("Enable Script Timer", false);
        potionsCheck = new JCheckBox("Potions", false);
        JPanel checkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        enableScriptTimerCheck.setPreferredSize(new Dimension(150, 20));
        potionsCheck.setPreferredSize(new Dimension(100, 20));
        checkPanel.add(enableScriptTimerCheck);
        checkPanel.add(potionsCheck);

        JPanel slidersPanel = new JPanel();
        slidersPanel.setLayout(new GridLayout(2, 1, 5, 5));
        endScriptSlider = new JSlider(1, 6, 3);
        endScriptSlider.setMajorTickSpacing(1);
        endScriptSlider.setPaintTicks(true);
        endScriptSlider.setPaintLabels(true);
        endScriptSlider.setBorder(BorderFactory.createTitledBorder("Script timer hours"));
        enableScriptTimerCheck.addItemListener(e -> endScriptSlider.setEnabled(enableScriptTimerCheck.isSelected()));
        slidersPanel.add(checkPanel);
        slidersPanel.add(endScriptSlider);

        // Start button
        startButton = new JButton("Start");
        startButton.setPreferredSize(new Dimension(80, 30));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(startButton);

        // Layout
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(spawnPanel);
        topPanel.add(combatPanel);
        topPanel.add(combatStylePanel);
        topPanel.add(foodTypePanel);

        add(topPanel, BorderLayout.NORTH);
        add(slidersPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(400, getPreferredSize().height));
        setPreferredSize(new Dimension(450, getPreferredSize().width));
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public JButton getStartButton() { return startButton; }
    public boolean isScriptTimerEnabled() { return enableScriptTimerCheck.isSelected(); }
    public int getEndScriptSlider() { return endScriptSlider.getValue(); }
    public boolean isPotionsEnabled() { return potionsCheck.isSelected(); }
    public String getSelectedSpawn() {
        if (oneSpawnRadio.isSelected()) return "1";
        if (twoSpawnRadio.isSelected()) return "2";
        if (threeSpawnRadio.isSelected()) return "3";
        if (fourSpawnRadio.isSelected()) return "4";
        return null;
    }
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
    public int getSelectedFoodType() {
        if (lobsterRadio.isSelected()) return 379;
        if (monkfishRadio.isSelected()) return 7946;
        return 0;
    }
}