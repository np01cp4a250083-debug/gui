import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.io.*;

public class SubscriptionGUI extends JFrame
{
    private ArrayList<AIModel> plans = new ArrayList<>();

    private JTextField tfModelName;
    private JTextField tfPrice;
    private JTextField tfParameterCount;
    private JTextField tfContextWindow;
    private JTextField tfInitialPrompts;
    private JTextField tfInitialSlots;
    private JTextField tfPromptText;
    private JTextField tfResponseLength;
    private JTextField tfTeamMemberName;
    private JTextField tfIndex;

    private JTextArea taDisplay;

    public SubscriptionGUI()
    {
        setTitle("AI Subscription Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Plan Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 6, 3, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Model Name:"), gbc);
        gbc.gridx = 1; tfModelName = new JTextField(14); inputPanel.add(tfModelName, gbc);

        gbc.gridx = 2; inputPanel.add(new JLabel("Price ($):"), gbc);
        gbc.gridx = 3; tfPrice = new JTextField(8); inputPanel.add(tfPrice, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Parameter Count:"), gbc);
        gbc.gridx = 1; tfParameterCount = new JTextField(14); inputPanel.add(tfParameterCount, gbc);

        gbc.gridx = 2; inputPanel.add(new JLabel("Context Window:"), gbc);
        gbc.gridx = 3; tfContextWindow = new JTextField(8); inputPanel.add(tfContextWindow, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Initial Prompts (Personal):"), gbc);
        gbc.gridx = 1; tfInitialPrompts = new JTextField(14); inputPanel.add(tfInitialPrompts, gbc);

        gbc.gridx = 2; inputPanel.add(new JLabel("Initial Slots (Pro):"), gbc);
        gbc.gridx = 3; tfInitialSlots = new JTextField(8); inputPanel.add(tfInitialSlots, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Prompt Text:"), gbc);
        gbc.gridx = 1; tfPromptText = new JTextField(14); inputPanel.add(tfPromptText, gbc);

        gbc.gridx = 2; inputPanel.add(new JLabel("Response Length (tokens):"), gbc);
        gbc.gridx = 3; tfResponseLength = new JTextField(8); inputPanel.add(tfResponseLength, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Team Member Name:"), gbc);
        gbc.gridx = 1; tfTeamMemberName = new JTextField(14); inputPanel.add(tfTeamMemberName, gbc);

        gbc.gridx = 2; inputPanel.add(new JLabel("Plan Index (0-based):"), gbc);
        gbc.gridx = 3; tfIndex = new JTextField(8); inputPanel.add(tfIndex, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

        JButton btnAddPersonal   = new JButton("Add Personal Plan");
        JButton btnAddPro        = new JButton("Add Pro Plan");
        JButton btnDisplayAll    = new JButton("Display All");
        JButton btnClear         = new JButton("Clear");
        JButton btnGivePrompt    = new JButton("Give a Prompt");
        JButton btnAddMember     = new JButton("Add Team Member");
        JButton btnRemoveMember  = new JButton("Remove Team Member");
        JButton btnCheckType     = new JButton("Check Plan Type");
        JButton btnExport        = new JButton("Export to File");
        JButton btnLoad          = new JButton("Load From File");

        buttonPanel.add(btnAddPersonal);
        buttonPanel.add(btnAddPro);
        buttonPanel.add(btnDisplayAll);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnGivePrompt);
        buttonPanel.add(btnAddMember);
        buttonPanel.add(btnRemoveMember);
        buttonPanel.add(btnCheckType);
        buttonPanel.add(btnExport);
        buttonPanel.add(btnLoad);

        taDisplay = new JTextArea();
        taDisplay.setEditable(false);
        taDisplay.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(taDisplay);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Output"));
        scrollPane.setPreferredSize(new Dimension(860, 240));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        btnAddPersonal.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { addPersonalPlanAction(); }
        });
        btnAddPro.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { addProPlanAction(); }
        });
        btnDisplayAll.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { displayAllAction(); }
        });
        btnClear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { clearAction(); }
        });
        btnGivePrompt.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { givePromptAction(); }
        });
        btnAddMember.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { addTeamMemberAction(); }
        });
        btnRemoveMember.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { removeTeamMemberAction(); }
        });
        btnCheckType.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int idx = getDisplayNumber();
                if (idx != -1) { checkPlanType(idx); }
            }
        });
        btnExport.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { exportToFileAction(); }
        });
        btnLoad.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadFromFileAction(); }
        });

        setVisible(true);
    }

    private void addPersonalPlanAction()
    {
        try
        {
            String name    = tfModelName.getText().trim();
            double price   = Double.parseDouble(tfPrice.getText().trim());
            int params     = Integer.parseInt(tfParameterCount.getText().trim());
            String context = tfContextWindow.getText().trim();
            int prompts    = Integer.parseInt(tfInitialPrompts.getText().trim());

            if (name.isEmpty() || context.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Model name and context window cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (price < 0)
            {
                JOptionPane.showMessageDialog(this, "Price cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (prompts < 0)
            {
                JOptionPane.showMessageDialog(this, "Initial prompts cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            PersonalPlan p = new PersonalPlan(name, price, params, context, prompts);
            plans.add(p);
            taDisplay.append("Personal Plan added at index " + (plans.size() - 1) + ": " + p.display() + "\n");
        }
        catch (NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this, "Invalid numeric input. Please check Price, Parameter Count, and Initial Prompts.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addProPlanAction()
    {
        try
        {
            String name    = tfModelName.getText().trim();
            double price   = Double.parseDouble(tfPrice.getText().trim());
            int params     = Integer.parseInt(tfParameterCount.getText().trim());
            String context = tfContextWindow.getText().trim();
            int slots      = Integer.parseInt(tfInitialSlots.getText().trim());

            if (name.isEmpty() || context.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Model name and context window cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (price < 0)
            {
                JOptionPane.showMessageDialog(this, "Price cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (slots < 0)
            {
                JOptionPane.showMessageDialog(this, "Initial slots cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ProPlan p = new ProPlan(name, price, params, context, slots);
            plans.add(p);
            taDisplay.append("Pro Plan added at index " + (plans.size() - 1) + ": " + p.display() + "\n");
        }
        catch (NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this, "Invalid numeric input. Please check Price, Parameter Count, and Initial Slots.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayAllAction()
    {
        if (plans.isEmpty())
        {
            taDisplay.append("No plans available.\n");
            return;
        }
        taDisplay.append("--- All Plans ---\n");
        for (int i = 0; i < plans.size(); i++)
        {
            taDisplay.append("[" + i + "] " + plans.get(i).display() + "\n");
        }
        taDisplay.append("-----------------\n");
    }

    private void clearAction()
    {
        tfModelName.setText("");
        tfPrice.setText("");
        tfParameterCount.setText("");
        tfContextWindow.setText("");
        tfInitialPrompts.setText("");
        tfInitialSlots.setText("");
        tfPromptText.setText("");
        tfResponseLength.setText("");
        tfTeamMemberName.setText("");
        tfIndex.setText("");
    }

    private void givePromptAction()
    {
        int idx = getDisplayNumber();
        if (idx == -1) return;

        AIModel plan = plans.get(idx);
        if (plan instanceof PersonalPlan)
        {
            try
            {
                String promptText    = tfPromptText.getText().trim();
                int expectedTokens   = Integer.parseInt(tfResponseLength.getText().trim());

                if (promptText.isEmpty())
                {
                    JOptionPane.showMessageDialog(this, "Prompt text cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                PersonalPlan pp = (PersonalPlan) plan;
                String result = pp.enterPrompt(promptText, expectedTokens);
                JOptionPane.showMessageDialog(this, result, "Prompt Result", JOptionPane.INFORMATION_MESSAGE);
                taDisplay.append("[" + idx + "] Prompt sent. " + result.replace("\n", " ") + "\n");
            }
            catch (NumberFormatException ex)
            {
                JOptionPane.showMessageDialog(this, "Invalid value for Response Length (tokens). Please enter an integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        else
        {
            JOptionPane.showMessageDialog(this, "Selected plan is not a Personal Plan. Prompts are only available on Personal Plans.", "Plan Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addTeamMemberAction()
    {
        int idx = getDisplayNumber();
        if (idx == -1) return;

        AIModel plan = plans.get(idx);
        if (plan instanceof ProPlan)
        {
            String memberName = tfTeamMemberName.getText().trim();
            if (memberName.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Team member name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ProPlan pp = (ProPlan) plan;
            String result = pp.addTeamMember(memberName);
            JOptionPane.showMessageDialog(this, result, "Team Member", JOptionPane.INFORMATION_MESSAGE);
            taDisplay.append("[" + idx + "] " + result + "\n");
        }
        else
        {
            JOptionPane.showMessageDialog(this, "Selected plan is not a Pro Plan. Team members can only be added to Pro Plans.", "Plan Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeTeamMemberAction()
    {
        int idx = getDisplayNumber();
        if (idx == -1) return;

        AIModel plan = plans.get(idx);
        if (plan instanceof ProPlan)
        {
            String memberName = tfTeamMemberName.getText().trim();
            if (memberName.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Team member name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ProPlan pp = (ProPlan) plan;
            String result = pp.removeTeamMember(memberName);
            JOptionPane.showMessageDialog(this, result, "Team Member", JOptionPane.INFORMATION_MESSAGE);
            taDisplay.append("[" + idx + "] " + result + "\n");
        }
        else
        {
            JOptionPane.showMessageDialog(this, "Selected plan is not a Pro Plan.", "Plan Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void checkPlanType(int idx)
    {
        AIModel plan = plans.get(idx);
        String type;
        if (plan instanceof PersonalPlan)
        {
            type = "Personal Plan";
        }
        else if (plan instanceof ProPlan)
        {
            type = "Pro Plan";
        }
        else
        {
            type = "Unknown";
        }
        JOptionPane.showMessageDialog(this, "Plan at index " + idx + " is a: " + type, "Plan Type", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportToFileAction()
    {
        if (plans.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "No plans to export.", "Export Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Plans");
        fileChooser.setSelectedFile(new File("plans_export.txt"));
        int result = fileChooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = fileChooser.getSelectedFile();
        try
        {
            PrintWriter writer = new PrintWriter(new FileWriter(file));
            writer.println("=== AI Subscription Plans Export ===");
            writer.println("Total plans: " + plans.size());
            writer.println();
            for (int i = 0; i < plans.size(); i++)
            {
                AIModel plan = plans.get(i);
                writer.println("--- Plan [" + i + "] ---");
                writer.println("Model Name      : " + plan.getModelName());
                writer.println("Price           : $" + plan.getPrice());
                writer.println("Parameter Count : " + plan.getParameterCount());
                writer.println("Context Window  : " + plan.getContextWindow());
                if (plan instanceof PersonalPlan)
                {
                    PersonalPlan pp = (PersonalPlan) plan;
                    writer.println("Plan Type       : Personal Plan");
                    writer.println("Monthly Prompts : " + pp.getMonthlyPrompts());
                }
                else if (plan instanceof ProPlan)
                {
                    ProPlan pp = (ProPlan) plan;
                    writer.println("Plan Type       : Pro Plan");
                    writer.println("Available Slots : " + pp.getAvailableSlots());
                }
                writer.println();
            }
            writer.close();
            JOptionPane.showMessageDialog(this, "Plans exported successfully to:\n" + file.getAbsolutePath(), "Export Success", JOptionPane.INFORMATION_MESSAGE);
            taDisplay.append("Exported " + plans.size() + " plan(s) to " + file.getAbsolutePath() + "\n");
        }
        catch (IOException ex)
        {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "IO Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFromFileAction()
    {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Load Plans File");
        int result = fileChooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = fileChooser.getSelectedFile();
        try
        {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null)
            {
                sb.append(line).append("\n");
            }
            reader.close();

            JFrame loadFrame = new JFrame("Loaded File: " + file.getName());
            JTextArea loadArea = new JTextArea(sb.toString());
            loadArea.setEditable(false);
            loadArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            loadFrame.add(new JScrollPane(loadArea));
            loadFrame.setSize(700, 500);
            loadFrame.setLocationRelativeTo(this);
            loadFrame.setVisible(true);

            taDisplay.append("Loaded file: " + file.getAbsolutePath() + "\n");
        }
        catch (IOException ex)
        {
            JOptionPane.showMessageDialog(this, "Load failed: " + ex.getMessage(), "IO Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public int getDisplayNumber()
    {
        int displayNumber = -1;
        try
        {
            displayNumber = Integer.parseInt(tfIndex.getText().trim());
        }
        catch (NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this, "Invalid index. Please enter a valid integer.", "Index Error", JOptionPane.ERROR_MESSAGE);
            return -1;
        }

        if (displayNumber < 0 || displayNumber > plans.size() - 1)
        {
            JOptionPane.showMessageDialog(this, "Index out of range. Valid range is 0 to " + (plans.size() - 1) + ".", "Index Error", JOptionPane.ERROR_MESSAGE);
            return -1;
        }

        return displayNumber;
    }

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new SubscriptionGUI();
            }
        });
    }
}
