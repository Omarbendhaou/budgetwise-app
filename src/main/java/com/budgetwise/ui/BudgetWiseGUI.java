package com.budgetwise.ui;

import com.budgetwise.exception.BudgetWiseException;
import com.budgetwise.model.Account;
import com.budgetwise.model.Alert;
import com.budgetwise.model.Budget;
import com.budgetwise.model.Category;
import com.budgetwise.model.CheckingAccount;
import com.budgetwise.model.CreditAccount;
import com.budgetwise.model.FinancialGoal;
import com.budgetwise.model.Transaction;
import com.budgetwise.service.SavingsAdvisor;
import com.budgetwise.service.SpendingAnalyzer;
import com.budgetwise.storage.CsvStorage;
import com.budgetwise.strategy.MonthlyTotalStrategy;
import com.budgetwise.strategy.RollingAverageStrategy;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Modern FinTech Java Swing + Java2D GUI for BudgetWise (Member 4 — Presentation Layer).
 * Single-class UI with custom-painted rounded cards, circular health gauge, gradient meters,
 * and sidebar navigation. Zero changes to backend classes.
 */
public class BudgetWiseGUI extends JFrame {

    private static final File CSV_FILE = new File("data/transactions.csv");

    // Modern FinTech Color Palette
    private static final Color SIDEBAR_BG = new Color(15, 23, 42);        // Slate 900
    private static final Color SIDEBAR_ACTIVE = new Color(30, 41, 59);    // Slate 800
    private static final Color SIDEBAR_HOVER = new Color(24, 34, 52);
    private static final Color CANVAS_BG = new Color(241, 245, 249);      // Slate 100
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_SUBTLE = new Color(226, 232, 240);  // Slate 200
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color INDIGO = new Color(79, 70, 229);
    private static final Color INDIGO_DARK = new Color(49, 46, 129);
    private static final Color TEAL = new Color(13, 148, 136);
    private static final Color TEAL_DARK = new Color(17, 94, 89);
    private static final Color EMERALD = new Color(16, 185, 129);
    private static final Color AMBER = new Color(245, 158, 11);
    private static final Color CORAL_RED = new Color(239, 68, 68);

    private final List<Account> accounts = new ArrayList<>();
    private final List<Budget> budgets = new ArrayList<>();
    private final YearMonth currentMonth = YearMonth.now();
    private final FinancialGoal goal = new FinancialGoal(
            "Emergency Fund", new BigDecimal("3000.00"), new BigDecimal("1200.00"), YearMonth.of(2027, 4));
    private List<Transaction> transactions = new ArrayList<>();
    private final SpendingAnalyzer analyzer = new SpendingAnalyzer(new MonthlyTotalStrategy());
    private final SavingsAdvisor advisor = new SavingsAdvisor();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final List<SidebarButton> navButtons = new ArrayList<>();

    // Overview components
    private JLabel checkingBalanceLabel;
    private JLabel creditBalanceLabel;
    private HealthGaugePanel healthGaugePanel;
    private JLabel healthRatingLabel;
    private JPanel budgetBarsPanel;
    private JTextField transferAmountField;
    private JLabel statusBannerLabel;

    // Transactions components
    private JComboBox<String> txAccountBox;
    private JComboBox<String> txTypeBox;
    private JComboBox<Category> txCategoryBox;
    private JTextField txDescField;
    private JTextField txAmountField;
    private JComboBox<String> filterBox;
    private JComboBox<String> sortBox;
    private DefaultTableModel txTableModel;

    // Simulator components
    private JComboBox<Category> simCategoryBox;
    private JTextField simAmountField;
    private JTextArea simOutputArea;

    // Reports components
    private JComboBox<String> strategyBox;
    private JTextArea reportArea;

    public BudgetWiseGUI() {
        super("BudgetWise — AI-Assisted Personal Finance & Budgeting");
        initDomainState();
        initUI();
        refreshAll();
    }

    private void initDomainState() {
        accounts.add(new CheckingAccount("CHK-101", "Primary Checking", new BigDecimal("1500.00")));
        accounts.add(new CreditAccount("CRD-202", "Rewards Credit Card", new BigDecimal("0.00"), new BigDecimal("2000.00")));

        budgets.add(new Budget(Category.FOOD, currentMonth, new BigDecimal("400.00")));
        budgets.add(new Budget(Category.ENTERTAINMENT, currentMonth, new BigDecimal("150.00")));
        budgets.add(new Budget(Category.TRANSPORTATION, currentMonth, new BigDecimal("200.00")));

        try {
            if (CSV_FILE.exists()) {
                transactions = CsvStorage.loadTransactions(CSV_FILE);
            }
        } catch (Exception ignored) {}

        analyzer.addAlertListener(alert -> SwingUtilities.invokeLater(() -> {
            int msgType = alert.getSeverity() == Alert.Severity.CRITICAL
                    ? JOptionPane.ERROR_MESSAGE
                    : JOptionPane.WARNING_MESSAGE;
            JOptionPane.showMessageDialog(
                    this,
                    alert.getMessage(),
                    "Live Observer Alert [" + alert.getSeverity() + "]",
                    msgType);
        }));
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);

        JPanel mainShell = new JPanel(new BorderLayout());
        mainShell.setBackground(CANVAS_BG);
        mainShell.add(buildTopBar(), BorderLayout.NORTH);

        contentPanel.setBackground(CANVAS_BG);
        contentPanel.setBorder(new EmptyBorder(16, 22, 22, 22));
        contentPanel.add(buildOverviewPage(), "OVERVIEW");
        contentPanel.add(buildTransactionsPage(), "TRANSACTIONS");
        contentPanel.add(buildSimulatorPage(), "SIMULATOR");
        contentPanel.add(buildReportsPage(), "REPORTS");

        mainShell.add(contentPanel, BorderLayout.CENTER);
        add(mainShell, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(236, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(new EmptyBorder(22, 16, 22, 16));

        // Brand Logo Header
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setOpaque(false);

        JPanel logoBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, INDIGO, getWidth(), getHeight(), EMERALD));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g2.drawString("BW", 7, 24);
                g2.dispose();
            }
        };
        logoBadge.setPreferredSize(new Dimension(38, 38));
        logoBadge.setOpaque(false);

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel appName = new JLabel("BudgetWise");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        appName.setForeground(Color.WHITE);
        JLabel appTag = new JLabel("AI FinTech Suite");
        appTag.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        appTag.setForeground(new Color(148, 163, 184));
        brandText.add(appName);
        brandText.add(appTag);

        brandPanel.add(logoBadge);
        brandPanel.add(brandText);

        // Navigation Menu
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(new EmptyBorder(28, 0, 0, 0));

        JLabel menuHeader = new JLabel("WORKSPACE");
        menuHeader.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuHeader.setForeground(new Color(100, 116, 139));
        menuHeader.setBorder(new EmptyBorder(0, 10, 10, 0));
        navList.add(menuHeader);

        addNavButton(navList, "Overview & Budgets", "OVERVIEW", true);
        addNavButton(navList, "Transactions & CSV", "TRANSACTIONS", false);
        addNavButton(navList, "\"What-If\" AI Simulator", "SIMULATOR", false);
        addNavButton(navList, "Advice & Statements", "REPORTS", false);

        JPanel topGroup = new JPanel(new BorderLayout());
        topGroup.setOpaque(false);
        topGroup.add(brandPanel, BorderLayout.NORTH);
        topGroup.add(navList, BorderLayout.CENTER);
        sidebar.add(topGroup, BorderLayout.NORTH);

        // Footer Card in Sidebar
        JPanel footer = new RoundedPanel(12, new Color(30, 41, 59), null);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel goalTitle = new JLabel("GOAL: " + goal.getName().toUpperCase());
        goalTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        goalTitle.setForeground(EMERALD);
        JLabel goalSub = new JLabel(String.format("$%.0f / $%.0f saved", goal.getSavedAmount(), goal.getTargetAmount()));
        goalSub.setFont(new Font("Segoe UI", Font.BOLD, 13));
        goalSub.setForeground(Color.WHITE);
        JLabel goalDate = new JLabel("Target: " + goal.getTargetMonth());
        goalDate.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        goalDate.setForeground(new Color(148, 163, 184));
        footer.add(goalTitle);
        footer.add(Box.createVerticalStrut(4));
        footer.add(goalSub);
        footer.add(Box.createVerticalStrut(2));
        footer.add(goalDate);

        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel parent, String text, String cardName, boolean selected) {
        SidebarButton btn = new SidebarButton(text, selected);
        btn.addActionListener(e -> {
            for (SidebarButton b : navButtons) {
                b.setActive(b == btn);
            }
            cardLayout.show(contentPanel, cardName);
        });
        navButtons.add(btn);
        parent.add(btn);
        parent.add(Box.createVerticalStrut(6));
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                new EmptyBorder(14, 24, 14, 24)));

        JLabel title = new JLabel("Personal Finance Dashboard  |  Period: " + currentMonth);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT_DARK);

        statusBannerLabel = new JLabel("Ready");
        statusBannerLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusBannerLabel.setForeground(TEAL);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(statusBannerLabel, BorderLayout.EAST);
        return topBar;
    }

    private JPanel buildOverviewPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        // Top 3 Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiRow.setOpaque(false);
        kpiRow.setPreferredSize(new Dimension(0, 148));

        checkingBalanceLabel = new JLabel("$0.00");
        kpiRow.add(createGradientCard(
                "PRIMARY CHECKING", "CHK-101 • Zero-Overdraft", checkingBalanceLabel, INDIGO_DARK, INDIGO));

        creditBalanceLabel = new JLabel("$0.00");
        kpiRow.add(createGradientCard(
                "REWARDS CREDIT CARD", "CRD-202 • Limit $2,000.00", creditBalanceLabel, TEAL_DARK, TEAL));

        // Health Score Ring Card
        RoundedPanel healthCard = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        healthCard.setLayout(new BorderLayout(12, 0));
        healthCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        healthGaugePanel = new HealthGaugePanel();
        healthGaugePanel.setPreferredSize(new Dimension(96, 96));

        JPanel healthMeta = new JPanel();
        healthMeta.setOpaque(false);
        healthMeta.setLayout(new BoxLayout(healthMeta, BoxLayout.Y_AXIS));
        JLabel hTitle = new JLabel("FINANCIAL HEALTH");
        hTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        hTitle.setForeground(TEXT_MUTED);
        healthRatingLabel = new JLabel("EXCELLENT");
        healthRatingLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        healthRatingLabel.setForeground(EMERALD);
        JLabel hNote = new JLabel("<html>Real-time discipline<br>score out of 100</html>");
        hNote.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hNote.setForeground(TEXT_MUTED);

        healthMeta.add(Box.createVerticalGlue());
        healthMeta.add(hTitle);
        healthMeta.add(Box.createVerticalStrut(4));
        healthMeta.add(healthRatingLabel);
        healthMeta.add(Box.createVerticalStrut(4));
        healthMeta.add(hNote);
        healthMeta.add(Box.createVerticalGlue());

        healthCard.add(healthGaugePanel, BorderLayout.WEST);
        healthCard.add(healthMeta, BorderLayout.CENTER);
        kpiRow.add(healthCard);

        page.add(kpiRow, BorderLayout.NORTH);

        // Center: Category Budget Meters
        RoundedPanel budgetsCard = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        budgetsCard.setLayout(new BorderLayout(0, 12));
        budgetsCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel bHeader = new JLabel("Monthly Category Budgets");
        bHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bHeader.setForeground(TEXT_DARK);
        budgetsCard.add(bHeader, BorderLayout.NORTH);

        budgetBarsPanel = new JPanel();
        budgetBarsPanel.setOpaque(false);
        budgetBarsPanel.setLayout(new BoxLayout(budgetBarsPanel, BoxLayout.Y_AXIS));
        JScrollPane sp = new JScrollPane(budgetBarsPanel);
        sp.setBorder(null);
        sp.getViewport().setBackground(CARD_BG);
        budgetsCard.add(sp, BorderLayout.CENTER);

        page.add(budgetsCard, BorderLayout.CENTER);

        // Bottom: Quick Transfer Card
        RoundedPanel transferCard = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        transferCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        transferCard.setBorder(new EmptyBorder(6, 12, 6, 12));

        JLabel tTitle = new JLabel("Quick Inter-Account Transfer (Checking → Credit):  $");
        tTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tTitle.setForeground(TEXT_DARK);

        transferAmountField = styledField(10);
        ModernButton transferBtn = new ModernButton("Transfer Funds", INDIGO);
        transferBtn.addActionListener(e -> handleTransfer());

        transferCard.add(tTitle);
        transferCard.add(transferAmountField);
        transferCard.add(transferBtn);

        page.add(transferCard, BorderLayout.SOUTH);
        return page;
    }

    private JPanel createGradientCard(String title, String sub, JLabel valueLabel, Color c1, Color c2) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                // Subtle decorative circle accent
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval(getWidth() - 90, -25, 120, 120);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel h = new JLabel(title);
        h.setFont(new Font("Segoe UI", Font.BOLD, 11));
        h.setForeground(new Color(226, 232, 240));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(Color.WHITE);

        JLabel f = new JLabel(sub);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        f.setForeground(new Color(203, 213, 225));

        card.add(h);
        card.add(Box.createVerticalGlue());
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(f);
        return card;
    }

    private JPanel buildTransactionsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);

        // Top Card: Add Transaction
        RoundedPanel entryCard = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        entryCard.setLayout(new BorderLayout(0, 12));
        entryCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel fields = new JPanel(new GridLayout(1, 5, 10, 0));
        fields.setOpaque(false);

        txAccountBox = new JComboBox<>(new String[]{"CHK-101 (Checking)", "CRD-202 (Credit)"});
        txTypeBox = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
        txCategoryBox = new JComboBox<>(Category.values());
        txDescField = styledField(12);
        txAmountField = styledField(8);

        fields.add(labeled("Account", txAccountBox));
        fields.add(labeled("Type", txTypeBox));
        fields.add(labeled("Category", txCategoryBox));
        fields.add(labeled("Description", txDescField));
        fields.add(labeled("Amount ($)", txAmountField));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        ModernButton addBtn = new ModernButton("Record & Save to CSV", EMERALD);
        addBtn.addActionListener(e -> handleAddTransaction());
        ModernButton sampleBtn = new ModernButton("Load Sample Data", TEAL);
        sampleBtn.addActionListener(e -> handleLoadSample());
        ModernButton clearBtn = new ModernButton("Clear All", CORAL_RED);
        clearBtn.addActionListener(e -> handleClearAll());

        actions.add(addBtn);
        actions.add(sampleBtn);
        actions.add(clearBtn);

        entryCard.add(fields, BorderLayout.CENTER);
        entryCard.add(actions, BorderLayout.SOUTH);
        page.add(entryCard, BorderLayout.NORTH);

        // Bottom Card: Filter/Sort + Styled Table
        RoundedPanel tableCard = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterBar.setOpaque(false);

        List<String> filterOptions = new ArrayList<>();
        filterOptions.add("ALL");
        filterOptions.add("EXPENSE");
        filterOptions.add("INCOME");
        for (Category c : Category.values()) {
            filterOptions.add("Category: " + c.name());
        }
        filterBox = new JComboBox<>(filterOptions.toArray(new String[0]));
        sortBox = new JComboBox<>(new String[]{"Date Newest (Comparable)", "Highest Amount (Comparator)"});
        filterBox.addActionListener(e -> refreshTransactionsTable());
        sortBox.addActionListener(e -> refreshTransactionsTable());

        JLabel fl = new JLabel("Filter:");
        fl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel sl = new JLabel("Sort:");
        sl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterBar.add(fl);
        filterBar.add(filterBox);
        filterBar.add(sl);
        filterBar.add(sortBox);

        txTableModel = new DefaultTableModel(
                new Object[]{"ID", "Date", "Account", "Type", "Category", "Description", "Amount"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(txTableModel);
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_SUBTLE);
        table.setSelectionBackground(new Color(224, 231, 255));
        table.setSelectionForeground(TEXT_DARK);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 34));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (col == 3 && val != null) {
                    boolean isExp = "EXPENSE".equals(val.toString());
                    setForeground(isExp ? CORAL_RED : EMERALD);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (col == 6) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    setForeground(TEXT_DARK);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setForeground(TEXT_DARK);
                }
                return c;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));
        sp.getViewport().setBackground(Color.WHITE);

        tableCard.add(filterBar, BorderLayout.NORTH);
        tableCard.add(sp, BorderLayout.CENTER);

        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildSimulatorPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);

        RoundedPanel controls = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        controls.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 12));
        controls.setBorder(new EmptyBorder(6, 12, 6, 12));

        simCategoryBox = new JComboBox<>(Category.values());
        simAmountField = styledField(10);
        ModernButton simBtn = new ModernButton("Run \"What-If\" AI Simulation", INDIGO);
        simBtn.addActionListener(e -> handleSimulation());

        controls.add(new JLabel("Category:"));
        controls.add(simCategoryBox);
        controls.add(new JLabel("Proposed Purchase ($):"));
        controls.add(simAmountField);
        controls.add(simBtn);

        RoundedPanel outputCard = new RoundedPanel(16, new Color(15, 23, 42), null);
        outputCard.setLayout(new BorderLayout());
        outputCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        simOutputArea = new JTextArea(
                "AI \"WHAT-IF\" DECISION SANDBOX\n"
                + "────────────────────────────────────────────────────────────────\n"
                + "Select a category and enter a proposed purchase amount above.\n"
                + "BudgetWise will predict budget breaches, Health Score impact,\n"
                + "and goal delays WITHOUT modifying any real balances or CSV data.");
        simOutputArea.setEditable(false);
        simOutputArea.setOpaque(false);
        simOutputArea.setForeground(new Color(226, 232, 240));
        simOutputArea.setFont(new Font("Consolas", Font.PLAIN, 13));

        JScrollPane sp = new JScrollPane(simOutputArea);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        outputCard.add(sp, BorderLayout.CENTER);

        page.add(controls, BorderLayout.NORTH);
        page.add(outputCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildReportsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);

        RoundedPanel toolbar = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        toolbar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBorder(new EmptyBorder(4, 10, 4, 10));

        strategyBox = new JComboBox<>(new String[]{
            "MonthlyTotalStrategy", "RollingAverageStrategy (3 Months)"
        });
        strategyBox.addActionListener(e -> {
            if (strategyBox.getSelectedIndex() == 1) {
                analyzer.setStrategy(new RollingAverageStrategy(3));
            } else {
                analyzer.setStrategy(new MonthlyTotalStrategy());
            }
            refreshBudgetsAndHealth();
        });

        ModernButton adviceBtn = new ModernButton("AI Savings Advice", TEAL);
        adviceBtn.addActionListener(e -> showAdviceReport());

        ModernButton watchdogBtn = new ModernButton("Anomaly Watchdog", AMBER);
        watchdogBtn.addActionListener(e -> showWatchdogReport());

        ModernButton statementBtn = new ModernButton("Export Statement (.txt)", INDIGO);
        statementBtn.addActionListener(e -> showAndExportStatement());

        toolbar.add(new JLabel("Strategy:"));
        toolbar.add(strategyBox);
        toolbar.add(adviceBtn);
        toolbar.add(watchdogBtn);
        toolbar.add(statementBtn);

        RoundedPanel reportCard = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        reportCard.setLayout(new BorderLayout());
        reportCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        reportArea = new JTextArea(
                "Click a button above to view AI Savings Recommendations, run the Anomaly Watchdog,\n"
                + "or generate and export your Official Monthly Bank Statement.");
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        reportArea.setForeground(TEXT_DARK);
        reportArea.setBackground(CARD_BG);

        JScrollPane sp = new JScrollPane(reportArea);
        sp.setBorder(null);
        reportCard.add(sp, BorderLayout.CENTER);

        page.add(toolbar, BorderLayout.NORTH);
        page.add(reportCard, BorderLayout.CENTER);
        return page;
    }

    private JTextField styledField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                new EmptyBorder(6, 8, 6, 8)));
        return tf;
    }

    private JPanel labeled(String label, Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(TEXT_MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void handleTransfer() {
        try {
            BigDecimal amount = new BigDecimal(transferAmountField.getText().trim());
            boolean ok = accounts.get(0).transferTo(accounts.get(1), amount, "GUI Card Payment Transfer");
            if (ok) {
                transferAmountField.setText("");
                refreshBudgetsAndHealth();
                JOptionPane.showMessageDialog(this,
                        String.format("Transferred $%.2f from Checking to Credit.", amount),
                        "Transfer Successful", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Transfer rejected: Insufficient funds in Checking Account.",
                        "Transfer Rejected", JOptionPane.WARNING_MESSAGE);
            }
        } catch (BudgetWiseException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage() + " (Error Code: " + ex.getErrorCode() + ")",
                    "Invariant Enforced", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid positive number.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleAddTransaction() {
        try {
            Account acc = accounts.get(txAccountBox.getSelectedIndex());
            Transaction.Type type = txTypeBox.getSelectedIndex() == 1
                    ? Transaction.Type.INCOME : Transaction.Type.EXPENSE;
            Category cat = (type == Transaction.Type.INCOME)
                    ? Category.OTHER : (Category) txCategoryBox.getSelectedItem();
            String desc = txDescField.getText().trim();
            if (desc.isEmpty()) {
                desc = (type == Transaction.Type.INCOME) ? "Income" : "Expense";
            }
            BigDecimal amount = new BigDecimal(txAmountField.getText().trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than zero.");
                return;
            }

            if (type == Transaction.Type.EXPENSE) {
                acc.withdraw(amount);
            } else {
                acc.deposit(amount);
            }

            String id = "TX-" + String.format("%03d", transactions.size() + 1);
            Transaction tx = new Transaction(id, acc.getId(), LocalDate.now(), desc, amount, type, cat);
            transactions.add(tx);
            CsvStorage.saveTransactions(CSV_FILE, transactions);

            txDescField.setText("");
            txAmountField.setText("");
            refreshAll();

            if (type == Transaction.Type.EXPENSE) {
                analyzer.evaluateTransaction(tx, transactions, budgets);
            }
        } catch (BudgetWiseException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage() + " (Error Code: " + ex.getErrorCode() + ")",
                    "Transaction Rejected", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not record transaction: " + ex.getMessage(),
                    "Input Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleLoadSample() {
        transactions.clear();
        transactions.add(new Transaction("TX-001", "CHK-101", currentMonth.atDay(2), "Monthly Salary", new BigDecimal("3200.00"), Transaction.Type.INCOME, Category.OTHER));
        transactions.add(new Transaction("TX-002", "CHK-101", currentMonth.atDay(4), "Supermarket Groceries", new BigDecimal("145.50"), Transaction.Type.EXPENSE, Category.FOOD));
        transactions.add(new Transaction("TX-003", "CRD-202", currentMonth.atDay(8), "Fine Dining Dinner", new BigDecimal("185.00"), Transaction.Type.EXPENSE, Category.FOOD));
        transactions.add(new Transaction("TX-004", "CHK-101", currentMonth.atDay(10), "Concert Tickets", new BigDecimal("120.00"), Transaction.Type.EXPENSE, Category.ENTERTAINMENT));
        try {
            CsvStorage.saveTransactions(CSV_FILE, transactions);
        } catch (Exception ignored) {}
        refreshAll();
    }

    private void handleClearAll() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Clear all transactions and reset to clean slate?",
                "Confirm Clean Slate", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            transactions.clear();
            try {
                CsvStorage.saveTransactions(CSV_FILE, transactions);
            } catch (Exception ignored) {}
            refreshAll();
        }
    }

    private void handleSimulation() {
        try {
            Category cat = (Category) simCategoryBox.getSelectedItem();
            BigDecimal amount = new BigDecimal(simAmountField.getText().trim());
            String report = advisor.simulatePurchaseImpact(cat, amount, budgets, transactions, currentMonth, goal);
            simOutputArea.setText(report);
            simOutputArea.setCaretPosition(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive purchase amount.");
        }
    }

    private void showAdviceReport() {
        StringBuilder sb = new StringBuilder("=== AI SAVINGS ADVISOR ===\n\n");
        for (String tip : advisor.generateAdvice(goal, currentMonth, transactions)) {
            sb.append(" • ").append(tip).append("\n");
        }
        reportArea.setText(sb.toString());
        reportArea.setCaretPosition(0);
    }

    private void showWatchdogReport() {
        List<Alert> alerts = analyzer.runAnalysis(currentMonth, transactions, budgets);
        StringBuilder sb = new StringBuilder("=== SPENDING ANOMALY & ALERT WATCHDOG ===\n\n");
        if (alerts.isEmpty()) {
            sb.append("No anomalies detected. All spending is within safe thresholds.\n");
        } else {
            for (Alert a : alerts) {
                sb.append(" • ").append(a).append("\n");
            }
        }
        reportArea.setText(sb.toString());
        reportArea.setCaretPosition(0);
    }

    private void showAndExportStatement() {
        Account primary = accounts.isEmpty() ? null : accounts.get(0);
        String statement = analyzer.generateMonthlyStatement(currentMonth, primary, transactions, budgets);
        StringBuilder breakdown = new StringBuilder("\nCategory Spending Breakdown (Java 21 Streams):\n");
        analyzer.getCategorySpendingBreakdown(currentMonth, transactions)
                .forEach((cat, amt) -> breakdown.append(String.format(" • %-16s: $%.2f%n", cat, amt)));

        File outFile = new File("data/statement_" + currentMonth + ".txt");
        try {
            File parent = outFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (PrintWriter pw = new PrintWriter(new FileWriter(outFile, StandardCharsets.UTF_8))) {
                pw.print(statement);
                pw.println(breakdown.toString());
            }
            reportArea.setText(statement + breakdown + "\n[EXPORTED] Saved to: " + outFile.getPath());
            reportArea.setCaretPosition(0);
        } catch (Exception ex) {
            reportArea.setText(statement + breakdown + "\n[EXPORT ERROR] " + ex.getMessage());
        }
    }

    private void refreshAll() {
        refreshBudgetsAndHealth();
        refreshTransactionsTable();
        statusBannerLabel.setText(transactions.size() + " Transaction(s) Loaded  •  Strategy: "
                + analyzer.getStrategy().getStrategyName());
    }

    private void refreshBudgetsAndHealth() {
        checkingBalanceLabel.setText(String.format("$%.2f", accounts.get(0).getBalance()));
        creditBalanceLabel.setText(String.format("$%.2f", accounts.get(1).getBalance()));

        int score = advisor.calculateFinancialHealthScore(budgets, transactions, currentMonth);
        Color scoreColor = score >= 80 ? EMERALD : (score >= 50 ? AMBER : CORAL_RED);
        healthGaugePanel.setScore(score, scoreColor);
        healthRatingLabel.setText(advisor.getHealthRating(score));
        healthRatingLabel.setForeground(scoreColor);

        budgetBarsPanel.removeAll();
        for (Budget b : budgets) {
            BigDecimal spent = analyzer.calculateSpending(currentMonth, b.getCategory(), transactions);
            double pct = b.calculateUsagePercentage(spent);

            JPanel row = new JPanel(new BorderLayout(0, 6));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(10, 2, 10, 2));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);
            JLabel catLbl = new JLabel(b.getCategory().name());
            catLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            catLbl.setForeground(TEXT_DARK);

            String status = pct >= 100.0 ? "EXCEEDED" : (pct >= 80.0 ? "WARNING" : "NORMAL");
            JLabel valLbl = new JLabel(String.format("$%.2f / $%.2f  (%.1f%%)  •  %s",
                    spent, b.getLimit(), pct, status));
            valLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            valLbl.setForeground(pct >= 100.0 ? CORAL_RED : (pct >= 80.0 ? AMBER : TEXT_MUTED));

            topRow.add(catLbl, BorderLayout.WEST);
            topRow.add(valLbl, BorderLayout.EAST);

            ModernMeter bar = new ModernMeter(pct);
            row.add(topRow, BorderLayout.NORTH);
            row.add(bar, BorderLayout.CENTER);
            budgetBarsPanel.add(row);
        }
        budgetBarsPanel.revalidate();
        budgetBarsPanel.repaint();
    }

    private void refreshTransactionsTable() {
        List<Transaction> list = new ArrayList<>(transactions);
        String filter = (String) filterBox.getSelectedItem();
        if ("EXPENSE".equals(filter)) {
            list = list.stream().filter(t -> t.getType() == Transaction.Type.EXPENSE).toList();
        } else if ("INCOME".equals(filter)) {
            list = list.stream().filter(t -> t.getType() == Transaction.Type.INCOME).toList();
        } else if (filter != null && filter.startsWith("Category: ")) {
            Category cat = Category.valueOf(filter.replace("Category: ", ""));
            list = list.stream().filter(t -> t.getCategory() == cat).toList();
        }

        List<Transaction> sorted = new ArrayList<>(list);
        if (sortBox.getSelectedIndex() == 1) {
            sorted.sort(Transaction.BY_AMOUNT_DESC);
        } else {
            Collections.sort(sorted);
        }

        txTableModel.setRowCount(0);
        for (Transaction tx : sorted) {
            txTableModel.addRow(new Object[]{
                tx.getId(),
                tx.getDate(),
                tx.getAccountId(),
                tx.getType(),
                tx.getCategory(),
                tx.getDescription(),
                String.format("$%.2f", tx.getAmount())
            });
        }
    }

    // --- Custom Java2D Components (keeps everything inside 1 file) ---

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg;
        private final Color border;

        RoundedPanel(int radius, Color bg, Color border) {
            this.radius = radius;
            this.bg = bg;
            this.border = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (border != null) {
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ModernButton extends JButton {
        private final Color baseColor;
        private boolean hovered = false;

        ModernButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 16, 8, 16));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? baseColor.darker() : baseColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class SidebarButton extends JButton {
        private boolean active;
        private boolean hovered = false;

        SidebarButton(String text, boolean active) {
            super(text);
            this.active = active;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(active ? Color.WHITE : new Color(148, 163, 184));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setBorder(new EmptyBorder(10, 14, 10, 12));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(148, 163, 184));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(SIDEBAR_ACTIVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(EMERALD);
                g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
            } else if (hovered) {
                g2.setColor(SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ModernMeter extends JComponent {
        private final double pct;

        ModernMeter(double pct) {
            this.pct = pct;
            setPreferredSize(new Dimension(300, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(226, 232, 240));
            g2.fillRoundRect(0, 0, w, h, h, h);

            double clamped = Math.max(0.0, Math.min(100.0, pct));
            int fillW = (int) Math.round((clamped / 100.0) * w);
            if (fillW > 0) {
                Color c1 = pct >= 100.0 ? CORAL_RED : (pct >= 80.0 ? AMBER : EMERALD);
                Color c2 = pct >= 100.0 ? new Color(185, 28, 28) : (pct >= 80.0 ? new Color(217, 119, 6) : TEAL);
                g2.setPaint(new GradientPaint(0, 0, c2, fillW, 0, c1));
                g2.fillRoundRect(0, 0, Math.max(fillW, h), h, h, h);
            }
            g2.dispose();
        }
    }

    private static class HealthGaugePanel extends JPanel {
        private int score = 100;
        private Color ringColor = EMERALD;

        HealthGaugePanel() {
            setOpaque(false);
        }

        void setScore(int score, Color ringColor) {
            this.score = score;
            this.ringColor = ringColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int size = Math.min(getWidth(), getHeight()) - 12;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g2.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(226, 232, 240));
            g2.drawOval(x, y, size, size);

            int angle = (int) Math.round((score / 100.0) * 360.0);
            g2.setColor(ringColor);
            g2.drawArc(x, y, size, size, 90, -angle);

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            String txt = String.valueOf(score);
            int sw = g2.getFontMetrics().stringWidth(txt);
            g2.drawString(txt, (getWidth() - sw) / 2, getHeight() / 2 + 7);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new BudgetWiseGUI().setVisible(true));
    }
}
