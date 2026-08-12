import javax.swing.*;
import java.awt.*;

public class SplashScriptGUI extends JFrame {
    private JRadioButton windStrikeRadio;
    private JRadioButton fireStrikeRadio;
    private JRadioButton portSarimRadio;
    //private JRadioButton catherbyRadio;
    private JRadioButton ardougnePierRadio;
    private JRadioButton randomRadio;
    private JSlider avgAfkSliderMin;
    private JSlider avgAfkSliderMax;
    private JSlider longAfkSliderMin;
    private JSlider longAfkSliderMax;
    private JSlider avgAfkChanceSlider;
    private JSlider endScriptSlider;
    private JButton startButton;
    private JCheckBox enableScriptTimerCheck;

    public SplashScriptGUI() {
        setTitle("Netcore Port Sarim Splash");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Spell selection
        JPanel spellPanel = new JPanel();
        spellPanel.setBorder(BorderFactory.createTitledBorder("Spell"));
        windStrikeRadio = new JRadioButton("Wind Strike");
        fireStrikeRadio = new JRadioButton("Fire Strike", true);
        ButtonGroup spellGroup = new ButtonGroup();
        spellGroup.add(windStrikeRadio);
        spellGroup.add(fireStrikeRadio);
        spellPanel.add(windStrikeRadio);
        spellPanel.add(fireStrikeRadio);

        // Location selection
        JPanel locationPanel = new JPanel();
        locationPanel.setBorder(BorderFactory.createTitledBorder("Location"));
        portSarimRadio = new JRadioButton("Port Sarim", true);
        //catherbyRadio = new JRadioButton("Catherby");
        ardougnePierRadio = new JRadioButton("Ardougne");
        randomRadio = new JRadioButton("Random");
        ButtonGroup locationGroup = new ButtonGroup();
        locationGroup.add(portSarimRadio);
        //locationGroup.add(catherbyRadio);
        locationGroup.add(ardougnePierRadio);
        locationGroup.add(randomRadio);
        locationPanel.add(portSarimRadio);
        //locationPanel.add(catherbyRadio);
        locationPanel.add(ardougnePierRadio);
        locationPanel.add(randomRadio);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topPanel.add(spellPanel);
        topPanel.add(locationPanel);
        enableScriptTimerCheck = new JCheckBox("Enable Script Timer", false);

        // Sliders panel
        JPanel slidersPanel = new JPanel();
        slidersPanel.setLayout(new GridLayout(4, 1, 5, 5));

        avgAfkSliderMin = new JSlider(8, 14, 12);
        avgAfkSliderMin.setMajorTickSpacing(1);
        avgAfkSliderMin.setPaintTicks(true);
        avgAfkSliderMin.setPaintLabels(true);
        avgAfkSliderMin.setBorder(BorderFactory.createTitledBorder("Average afk min"));

        avgAfkSliderMax = new JSlider(18, 25, 22);
        avgAfkSliderMax.setMajorTickSpacing(1);
        avgAfkSliderMax.setPaintTicks(true);
        avgAfkSliderMax.setPaintLabels(true);
        avgAfkSliderMax.setBorder(BorderFactory.createTitledBorder("Average afk max"));

        avgAfkChanceSlider = new JSlider(55, 80, 70);
        avgAfkChanceSlider.setMajorTickSpacing(5);
        avgAfkChanceSlider.setPaintTicks(true);
        avgAfkChanceSlider.setPaintLabels(true);
        avgAfkChanceSlider.setBorder(BorderFactory.createTitledBorder("Average afk chance %"));

        longAfkSliderMin = new JSlider(25, 35, 30);
        longAfkSliderMin.setMajorTickSpacing(5);
        longAfkSliderMin.setPaintTicks(true);
        longAfkSliderMin.setPaintLabels(true);
        longAfkSliderMin.setBorder(BorderFactory.createTitledBorder("Long afk min"));

        longAfkSliderMax = new JSlider(30, 60, 40);
        longAfkSliderMax.setMajorTickSpacing(5);
        longAfkSliderMax.setPaintTicks(true);
        longAfkSliderMax.setPaintLabels(true);
        longAfkSliderMax.setBorder(BorderFactory.createTitledBorder("Long afk max"));

        endScriptSlider = new JSlider(1, 6, 3);
        endScriptSlider.setMajorTickSpacing(1);
        endScriptSlider.setPaintTicks(true);
        endScriptSlider.setPaintLabels(true);
        endScriptSlider.setBorder(BorderFactory.createTitledBorder("Script timer hours"));

        enableScriptTimerCheck.addItemListener(e -> {
            boolean enabled = enableScriptTimerCheck.isSelected();
            endScriptSlider.setEnabled(enabled);
        });

        slidersPanel.add(avgAfkSliderMin);
        slidersPanel.add(avgAfkSliderMax);
        slidersPanel.add(avgAfkChanceSlider);
        slidersPanel.add(new JPanel());
        slidersPanel.add(longAfkSliderMin);
        slidersPanel.add(longAfkSliderMax);
        slidersPanel.add(enableScriptTimerCheck);
        slidersPanel.add(endScriptSlider);

        // Start button
        startButton = new JButton("Start");
        startButton.setPreferredSize(new Dimension(80, 30));
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(startButton);

        // Layout
        add(topPanel, BorderLayout.NORTH);
        add(slidersPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(375, getPreferredSize().height));
        setPreferredSize(new Dimension(600, getPreferredSize().width));

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public JButton getStartButton() {
        return startButton;
    }

    public boolean isScriptTimerEnabled() {
        return enableScriptTimerCheck.isSelected();
    }

    // In SplashScriptGUI.java
    public String getSelectedSpell() {
        if (windStrikeRadio.isSelected()) {
            return "Wind Strike";
        }
        else if (fireStrikeRadio.isSelected()) {
            return "Fire Strike";
        }
        return null;
    }

    public int getSplashLocation() {
        if (portSarimRadio.isSelected()) return 0;
        if (ardougnePierRadio.isSelected()) return 1;
        if (randomRadio.isSelected()) return 2;
        //if (catherbyRadio.isSelected()) return 1;
        return 0; // default
    }

    // In SplashScriptGUI.java

    public int getAvgAfkSliderMin() {
        return avgAfkSliderMin.getValue();
    }

    public int getAvgAfkSliderMax() {
        return avgAfkSliderMax.getValue();
    }

    public int getLongAfkSliderMin() {
        return longAfkSliderMin.getValue();
    }

    public int getLongAfkSliderMax() {
        return longAfkSliderMax.getValue();
    }

    public int getAvgAfkChance() {
        return avgAfkChanceSlider.getValue();
    }

    public int getEndScriptSlider() {
        return endScriptSlider.getValue();
    }
}