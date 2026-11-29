import os
import shutil
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, HRFlowable
)
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.pdfgen import canvas

class NumberedCanvas(canvas.Canvas):
    def __init__(self, *args, **kwargs):
        super(NumberedCanvas, self).__init__(*args, **kwargs)
        self._saved_page_states = []

    def showPage(self):
        self._saved_page_states.append(dict(self.__dict__))
        self._startPage()

    def save(self):
        num_pages = len(self._saved_page_states)
        for state in self._saved_page_states:
            self.__dict__.update(state)
            self.draw_page_number(num_pages)
            canvas.Canvas.showPage(self)
        canvas.Canvas.save(self)

    def draw_page_number(self, page_count):
        self.saveState()
        self.setFont("Helvetica", 9)
        self.setFillColor(colors.HexColor("#64748B"))
        if self._pageNumber > 1:
            self.drawString(36, 756, "BudgetWise — Individual Member Action Guide & Defense Playbook")
            self.setStrokeColor(colors.HexColor("#E2E8F0"))
            self.setLineWidth(0.5)
            self.line(36, 750, 576, 750)
            
        text = f"Page {self._pageNumber} of {page_count}"
        self.drawRightString(576, 25, text)
        self.drawString(36, 25, "Confidential — UVT Object-Oriented Programming 2026 | Project 4")
        self.setStrokeColor(colors.HexColor("#E2E8F0"))
        self.setLineWidth(0.5)
        self.line(36, 35, 576, 35)
        self.restoreState()

def create_member_pdf(filename, member_name, title, branch, classes_owned, oop_focus, tests, duties, qna):
    base_dir = r"C:\Users\dhaou\OneDrive\Desktop\OOP project\documentation"
    pdf_path = os.path.join(base_dir, filename)

    doc = SimpleDocTemplate(
        pdf_path,
        pagesize=letter,
        leftMargin=36,
        rightMargin=36,
        topMargin=46,
        bottomMargin=46
    )

    styles = getSampleStyleSheet()
    primary_color = colors.HexColor("#1E3A8A")
    secondary_color = colors.HexColor("#0284C7")
    text_dark = colors.HexColor("#1F2937")

    title_style = ParagraphStyle(
        'DocTitle', parent=styles['Normal'],
        fontName='Helvetica-Bold', fontSize=20, leading=24,
        textColor=primary_color, spaceAfter=4
    )
    subtitle_style = ParagraphStyle(
        'DocSub', parent=styles['Normal'],
        fontName='Helvetica', fontSize=10.5, leading=14.5,
        textColor=colors.HexColor("#475569"), spaceAfter=10
    )
    h1_style = ParagraphStyle(
        'H1', parent=styles['Normal'],
        fontName='Helvetica-Bold', fontSize=12, leading=16,
        textColor=primary_color, spaceBefore=10, spaceAfter=4
    )
    bullet_style = ParagraphStyle(
        'Bullet', parent=styles['Normal'],
        fontName='Helvetica', fontSize=8.5, leading=12,
        textColor=text_dark, leftIndent=12, spaceAfter=2.5
    )
    callout_style = ParagraphStyle(
        'Callout', parent=styles['Normal'],
        fontName='Helvetica-Oblique', fontSize=9, leading=13,
        textColor=colors.HexColor("#1E293B")
    )
    qa_q_style = ParagraphStyle(
        'QA_Q', parent=styles['Normal'],
        fontName='Helvetica-Bold', fontSize=9, leading=12.5,
        textColor=colors.HexColor("#B91C1C"), spaceBefore=4
    )
    qa_a_style = ParagraphStyle(
        'QA_A', parent=styles['Normal'],
        fontName='Helvetica', fontSize=8.5, leading=12,
        textColor=colors.HexColor("#15803D"), spaceAfter=5
    )

    story = []

    # Title & Subtitle
    story.append(Paragraph(f"BudgetWise — {member_name} Action Guide", title_style))
    story.append(Paragraph(f"<b>Assigned Role:</b> {title} | Git Branch: <code>{branch}</code> | UVT OOP 2026", subtitle_style))
    story.append(HRFlowable(width="100%", thickness=1.5, color=primary_color, spaceAfter=8))

    # Summary Card
    box_content = (
        f"<b>Role Focus:</b> As <b>{title}</b>, you own 25% of the codebase. Your job is to understand your specific classes, "
        f"ensure your unit tests pass, and confidently explain your OOP concepts during the oral defense. This guide gives you "
        f"everything you need to get a 20/20 mark on your section."
    )
    summary_table = Table([[Paragraph(box_content, callout_style)]], colWidths=[540])
    summary_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor("#EFF6FF")),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor("#3B82F6")),
        ('TOPPADDING', (0,0), (-1,-1), 6),
        ('BOTTOMPADDING', (0,0), (-1,-1), 6),
        ('LEFTPADDING', (0,0), (-1,-1), 10),
        ('RIGHTPADDING', (0,0), (-1,-1), 10),
    ]))
    story.append(summary_table)
    story.append(Spacer(1, 6))

    # Section 1: Classes Owned
    story.append(Paragraph("1. Classes & Code You Own", h1_style))
    for cls_name, cls_desc in classes_owned:
        story.append(Paragraph(f"&bull; <b><code>{cls_name}</code>:</b> {cls_desc}", bullet_style))

    # Section 2: Core OOP Principles You Must Defend
    story.append(Paragraph("2. OOP Principles You Demonstrate", h1_style))
    for oop_title, oop_desc in oop_focus:
        story.append(Paragraph(f"&bull; <b>{oop_title}:</b> {oop_desc}", bullet_style))

    # Section 3: Unit Tests
    story.append(Paragraph("3. Your Unit Tests to Run & Show", h1_style))
    for t_file, t_desc in tests:
        story.append(Paragraph(f"&bull; <b><code>{t_file}</code>:</b> {t_desc}", bullet_style))

    story.append(PageBreak())

    # Page 2: Weekly Duties & Oral Defense Questions
    story.append(Paragraph("4. Step-by-Step Checklist for This Week", h1_style))
    for step_num, step_text in duties:
        story.append(Paragraph(f"<b>Step {step_num}:</b> {step_text}", bullet_style))

    story.append(Spacer(1, 6))
    story.append(Paragraph("5. Oral Defense Questions & Winning Answers (Prof Exam Prep)", h1_style))
    story.append(Paragraph("The professor will ask you specific questions about your classes. Memorize these simple, winning answers:", ParagraphStyle('Body', parent=styles['Normal'], fontSize=8.5, leading=12, textColor=text_dark, spaceAfter=4)))

    for q, a in qna:
        story.append(Paragraph(f"<b>Q: {q}</b>", qa_q_style))
        story.append(Paragraph(f"<b>Winning Answer:</b> <i>\"{a}\"</i>", qa_a_style))

    doc.build(story, canvasmaker=NumberedCanvas)
    print(f"Generated Member PDF: {pdf_path}")

    # Copy to team_deliverables/01_member_task_guides
    target_dir = os.path.join(os.path.dirname(base_dir), "team_deliverables", "01_member_task_guides")
    if os.path.exists(target_dir):
        dst = os.path.join(target_dir, filename)
        shutil.copy2(pdf_path, dst)
        print(f"Synced to team_deliverables: {dst}")

def generate_all_members():
    # -------------------------------------------------------------
    # MEMBER 1: DOMAIN & STORAGE (AHMED)
    # -------------------------------------------------------------
    create_member_pdf(
        filename="BudgetWise_Member1_Guide.pdf",
        member_name="Member 1 (Ahmed)",
        title="Domain Core & Inter-Account Transfers Lead",
        branch="feature/domain-and-storage",
        classes_owned=[
            ("Account.java", "Abstract base class defining balance, deposits, polymorphic withdraw contracts, and atomic transferTo(...) method."),
            ("CheckingAccount.java", "Subclass enforcing a strict cash balance floor. Throws BudgetWiseException(INSUFFICIENT_FUNDS) on overdraft."),
            ("CreditAccount.java", "Subclass allowing spending into the negative up to creditLimit. Throws BudgetWiseException(CREDIT_LIMIT_EXCEEDED)."),
            ("Transaction.java", "Immutable entity implementing Comparable<Transaction> (newest first) and providing BY_AMOUNT_DESC / BY_CATEGORY Comparators."),
            ("Category.java", "Enum representing fixed spending categories: FOOD, HOUSING, TRANSPORTATION, ENTERTAINMENT, HEALTHCARE, UTILITIES, OTHER."),
            ("CsvStorage.java", "File persistence utility using standard BufferedReader and PrintWriter to load and save transactions to CSV.")
        ],
        oop_focus=[
            ("Inheritance & Polymorphism", "Account is an abstract class with polymorphic withdraw() overridden differently by CheckingAccount and CreditAccount."),
            ("Encapsulation & Immutability", "Transaction has private final fields and no setters. Immutability guarantees financial audit integrity."),
            ("Collections Sorting (Comparable & Comparator)", "Transaction implements Comparable for natural chronological ordering and provides static Comparators for custom sorting."),
            ("Inter-Account Messaging", "Account.transferTo() atomically debits source and credits destination account, demonstrating object collaboration.")
        ],
        tests=[
            ("src/test/java/com/budgetwise/model/AccountTest.java", "Verifies deposits, zero-floor checks, credit overdraft, inter-account transfers, and Transaction sorting."),
            ("src/test/java/com/budgetwise/storage/CsvStorageTest.java", "Verifies that transactions are correctly written to and read back from a CSV file (round-trip test).")
        ],
        duties=[
            (1, "Clone the repo and switch to your branch: <code>git checkout feature/domain-and-storage</code>"),
            (2, "Open in NetBeans, Eclipse, or IntelliJ via <b>File -> Open Project</b>."),
            (3, "Run <code>AccountTest.java</code> and <code>CsvStorageTest.java</code> to confirm all green tests."),
            (4, "Review how Scenario 1 demonstrates overdraft prevention and fund transfer in <code>Main.java</code>."),
            (5, "Practice explaining Comparable vs Comparator using your Transaction class.")
        ],
        qna=[
            ("Why is Account an abstract class instead of a regular class?",
             "Because in real life, a generic 'Account' doesn't exist. You have either a Checking Account or a Credit Card with fundamentally different withdrawal rules. Account defines the contract, and subclasses provide the specific invariant checks."),
            ("What is the difference between Comparable and Comparator in your Transaction class?",
             "Comparable defines the natural ordering of Transaction (sorted by date descending so the newest appear first). Comparator allows alternative sorting criteria without modifying the class, such as BY_AMOUNT_DESC to find the largest expenses first."),
            ("How does your Account class handle fund transfers?",
             "Account.transferTo(target, amount, desc) coordinates an atomic transfer: it validates both accounts, ensures the source has sufficient funds via canWithdraw(), withdraws from source, and deposits into target.")
        ]
    )

    # -------------------------------------------------------------
    # MEMBER 2: BUDGETS & STRATEGY
    # -------------------------------------------------------------
    create_member_pdf(
        filename="BudgetWise_Member2_Guide.pdf",
        member_name="Member 2",
        title="Budgets & Spending Analytics Lead",
        branch="feature/analytics-and-strategy",
        classes_owned=[
            ("Budget.java", "Represents monthly category spending limits (e.g. $400 Food in Nov 2026) and calculates usage percentage."),
            ("SpendingStrategy.java", "The Strategy Pattern interface defining the calculateSpending(month, category, transactions) contract."),
            ("MonthlyTotalStrategy.java", "Concrete strategy that aggregates all expenses occurring within a single calendar month."),
            ("RollingAverageStrategy.java", "Alternative concrete strategy that computes average monthly spending over a 3-month historical window."),
            ("SpendingAnalyzer.java", "Controller holding the active strategy and orchestrating spending calculations across budgets.")
        ],
        oop_focus=[
            ("Strategy Design Pattern", "Decouples the spending calculation algorithm from SpendingAnalyzer. Algorithms can be swapped at runtime via analyzer.setStrategy(...) without modifying SpendingAnalyzer."),
            ("Open/Closed Principle", "New calculation strategies (e.g. YearToDateStrategy) can be added simply by implementing SpendingStrategy without touching existing code."),
            ("Aggregations & Math", "Rolling average sums the last N months and divides by N, providing a moving baseline for spending habits.")
        ],
        tests=[
            ("src/test/java/com/budgetwise/strategy/StrategyTest.java", "Tests that MonthlyTotalStrategy correctly sums monthly expenses and RollingAverageStrategy computes the exact 3-month average.")
        ],
        duties=[
            (1, "Create and checkout your branch: <code>git checkout -b feature/analytics-and-strategy</code>"),
            (2, "Open the project in your IDE and inspect <code>com.budgetwise.strategy</code>."),
            (3, "Run <code>StrategyTest.java</code> and verify all tests pass."),
            (4, "Look at Scenario 3 in <code>Main.java</code> to see how <code>analyzer.setStrategy()</code> swaps the algorithm live at runtime."),
            (5, "Push your branch: <code>git push -u origin feature/analytics-and-strategy</code>.")
        ],
        qna=[
            ("Why did you use the Strategy Pattern for spending analysis?",
             "Because users want to analyze their money in different ways: some want the current calendar month total, while others want a 3-month moving average to smooth out anomalies. The Strategy pattern lets us swap these algorithms dynamically at runtime."),
            ("How does your code satisfy the Open/Closed Principle?",
             "SpendingAnalyzer depends strictly on the SpendingStrategy interface. If we want to add a WeeklyAverageStrategy or a YearToDateStrategy, we create a new class implementing the interface without modifying a single line of SpendingAnalyzer."),
            ("How does RollingAverageStrategy handle months with zero transactions?",
             "It sums the spending for each of the last N months (ignoring missing months) and divides by the window size N, preventing division-by-zero errors.")
        ]
    )

    # -------------------------------------------------------------
    # MEMBER 3: RULES & AI ADVISOR
    # -------------------------------------------------------------
    create_member_pdf(
        filename="BudgetWise_Member3_Guide.pdf",
        member_name="Member 3",
        title="Rule Watchdog & AI Advisor Lead",
        branch="feature/rules-and-advisor",
        classes_owned=[
            ("SpendingRule.java", "The Rule Engine interface defining the evaluate(transaction, allTransactions, budget) contract."),
            ("AlertListener.java", "Observer interface for real-time alert notifications demonstrating the Gang-of-Four Observer Pattern."),
            ("BudgetThresholdRule.java", "Evaluates spending against budget: fires WARNING at >= 80% and CRITICAL when budget is exceeded (>= 100%)."),
            ("LargePurchaseRule.java", "Flags individual impulse purchases exceeding $150.00 as a WARNING anomaly."),
            ("SavingsAdvisor.java", "AI decision support service that calculates savings advice, 0-100 Financial Health Score, and 'What-If' purchase simulations."),
            ("FinancialGoal.java", "Tracks goal targets, saved amounts, deadlines, and calculates required monthly pace: (target - saved) / months."),
            ("Alert.java", "Value object encapsulating the rule name, message, and severity (INFO, WARNING, CRITICAL).")
        ],
        oop_focus=[
            ("Rule Engine Architecture", "Pluggable rule evaluation where SpendingAnalyzer maintains a List<SpendingRule> and runs all active rules polymorphically."),
            ("Observer Design Pattern", "AlertListener provides a real-time event subscription mechanism. Triggered both in batch analysis and live when users record transactions."),
            ("AI Decision Support & 'What-If' Sandbox", "SavingsAdvisor simulates prospective purchases without mutating account state, computing budget utilization deltas, score drops, and goal delays."),
            ("Value Objects & Enums", "Alert and Alert.Severity provide structured, immutable anomaly reporting.")
        ],
        tests=[
            ("src/test/java/com/budgetwise/rule/SpendingRuleTest.java", "Tests that BudgetThresholdRule triggers 80% warnings and 100% critical alerts, and LargePurchaseRule flags > $150 purchases."),
            ("src/test/java/com/budgetwise/service/SavingsAdvisorTest.java", "Tests goal pace calculation, category cut advice, 0-100 Health Score, and the 'What-If' Purchase Simulator (3 tests).")
        ],
        duties=[
            (1, "Create and checkout your branch: <code>git checkout -b feature/rules-and-advisor</code>"),
            (2, "Import the project into your IDE and inspect <code>com.budgetwise.rule</code> and <code>SavingsAdvisor.java</code>."),
            (3, "Run <code>SpendingRuleTest.java</code> and <code>SavingsAdvisorTest.java</code> in NetBeans (Alt+F6)."),
            (4, "Demonstrate Option 8 ('What-If' Simulation) in Main.java to show how AI predicts budget breaches without spending real money."),
            (5, "Push your branch: <code>git push -u origin feature/rules-and-advisor</code>.")
        ],
        qna=[
            ("How does your project implement the Observer Pattern?",
             "We created AlertListener as an observer interface. When a new transaction is recorded or analyzed, SpendingAnalyzer evaluates active rules and invokes onAlertTriggered() on all registered listeners, completely decoupling anomaly detection from presentation."),
            ("How does the 'What-If' spending simulator work?",
             "In SavingsAdvisor.simulatePurchaseImpact(), we take a proposed purchase amount and category, and project its impact on budget utilization, Financial Health Score, and savings goals without mutating account balances or CSV files, returning intelligent recommendations."),
            ("How is the Financial Health Score computed?",
             "Starting at 100 points, it deducts 25 points for every budget exceeded and 10 points for warning-level budgets, providing a transparent 0-100 discipline metric.")
        ]
    )

    # -------------------------------------------------------------
    # MEMBER 4: ARCHITECTURE & UI (OMAR)
    # -------------------------------------------------------------
    create_member_pdf(
        filename="BudgetWise_Member4_Guide.pdf",
        member_name="Member 4 (Omar)",
        title="System Architecture & Integration Lead",
        branch="main (Integrator)",
        classes_owned=[
            ("BudgetWiseException.java", "Domain exception hierarchy with ErrorCode enum (INSUFFICIENT_FUNDS, CREDIT_LIMIT_EXCEEDED, etc.) extending IllegalStateException."),
            ("CsvStorage.java", "File persistence utility using standard BufferedReader and PrintWriter with explicit StandardCharsets.UTF_8 encoding."),
            ("Main.java", "Interactive 12-option console CLI with clean-slate startup, live transaction recording, 'What-If' AI simulator, and 3-scenario demo backup."),
            ("pom.xml", "Maven build configuration configuring Java 21 LTS release, compiler plugins, and JUnit 5 Jupiter test dependencies."),
            ("BudgetWise_UML_Diagram.drawio", "Clean 4-column planar UML class diagram with zero line crossings."),
            ("Overall Integration", "Glues together domain models, strategies, rules, CSV persistence, and advisory services.")
        ],
        oop_focus=[
            ("Separation of Concerns", "UI layer handles presentation and user inputs; business logic resides strictly in models, strategies, rules, and services."),
            ("Custom Domain Exceptions", "BudgetWiseException encapsulates domain error codes, demonstrating rigorous OOP exception handling."),
            ("Real-Time Event Wiring & State Sync", "Connects interactive user inputs to account invariants, CSV storage, and live Observer alerts."),
            ("Deterministic Scenario Demos", "Built-in automated execution of the 3 scenarios required by the professor's specification.")
        ],
        tests=[
            ("All 5 Test Suites (17 Tests)", "Runs AccountTest, StrategyTest, SpendingRuleTest, CsvStorageTest, and SavingsAdvisorTest to verify 100% passing tests.")
        ],
        duties=[
            (1, "Open Apache NetBeans and run the test suite with Alt+F6 (confirm 16/16 green tests)."),
            (2, "Run Main.java (Shift+F6) and lead the interactive oral defense using live inputs (Option 2)."),
            (3, "Demonstrate the smooth Unicode progress bars (Option 4) and how they update live as transactions are added."),
            (4, "Showcase Option 10 (Automated 3-Scenario Demo) as a rapid 10-second proof of all syllabus requirements."),
            (5, "Distribute the updated PDF guides to Ahmed, Member 2, and Member 3.")
        ],
        qna=[
            ("How does live transaction recording work in your interactive CLI?",
             "Option 2 takes user inputs, validates account invariants (catching BudgetWiseException on overdrafts), persists to CSV with UTF-8, and immediately evaluates active spending rules so the Observer pattern prints live alerts to the screen."),
            ("Why did you upgrade to 20-character smooth Unicode progress bars?",
             "A 10-character ASCII bar made 80% and 82.6% look identical. A 20-character bar using smooth geometric symbols gives twice the visual resolution, letting users see subtle budget differences clearly."),
            ("Why did you create a custom BudgetWiseException class?",
             "Instead of generic runtime exceptions, BudgetWiseException provides domain-specific ErrorCode enums (like INSUFFICIENT_FUNDS or CREDIT_LIMIT_EXCEEDED), making error handling typed, predictable, and robust."),
            ("How did you ensure monetary precision across the entire app?",
             "Every single financial calculation uses BigDecimal with scale-2 and RoundingMode.HALF_UP. We strictly banned double/float for money to prevent floating-point rounding errors.")
        ]
    )

if __name__ == '__main__':
    generate_all_members()
