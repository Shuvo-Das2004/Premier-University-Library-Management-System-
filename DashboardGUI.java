import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardGUI extends JFrame {
    private final Library library;
    private final SearchManager search;
    private final IssueBook issue;

    private final CardLayout cardLayout;
    private final JPanel contentPanel;

    private JTextArea dashboardArea;
    private JTextArea searchResultArea;
    private JTextArea searchDetailArea;
    private JTextArea recentActivityArea;
    private JLabel statusLabel;
    private JLabel booksCountLabel;
    private JLabel studentsCountLabel;
    private JLabel issuedCountLabel;
    private JLabel capacityLabel;
    private JProgressBar stockProgressBar;
    private JLabel liveBadgeLabel;
    private Timer metricsTimer;
    private Timer autoRefreshTimer;
    private Timer searchTypingTimer;
    private int booksTarget;
    private int studentsTarget;
    private int issuedTarget;
    private int capacityTarget;
    private int booksDisplayed;
    private int studentsDisplayed;
    private int issuedDisplayed;
    private int capacityDisplayed;
    private DefaultTableModel searchResultModel;
    private JTable searchResultTable;
    private JComboBox<String> searchTypeCombo;

    private JTable booksTable;
    private JTable studentsTable;
    private DefaultTableModel booksModel;
    private DefaultTableModel studentsModel;

    private JPanel headerPanel;
    private Timer headerTimer;
    private int pulsePhase = 0;

    public DashboardGUI() {
        library = new Library();
        search = new SearchManager(library);
        issue = new IssueBook(library);

        setTitle("PUC Library Management System");
        setSize(980, 660);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        add(createNavbar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.add(createDashboardPanel(), "dashboard");
        contentPanel.add(createBooksPanel(), "books");
        contentPanel.add(createStudentsPanel(), "students");
        contentPanel.add(createAddBookPanel(), "addBook");
        contentPanel.add(createRegisterStudentPanel(), "registerStudent");
        contentPanel.add(createIssueBookPanel(), "issueBook");
        contentPanel.add(createReturnBookPanel(), "returnBook");
        contentPanel.add(createUpdateQuantityPanel(), "updateQuantity");
        contentPanel.add(createSearchBookPanel(), "searchBook");

        add(contentPanel, BorderLayout.CENTER);
        add(statusBar(), BorderLayout.SOUTH);
        showCard("dashboard");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        initHeaderAnimation();
        initAutoRefresh();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        header.setBackground(new Color(31, 60, 98));

        JLabel title = new JLabel("PUC Library Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Professional library control with modern workflows and quick analytics");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(200, 210, 220));

        JPanel titlePanel = new JPanel(new BorderLayout(6, 6));
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);
        topHeader.add(titlePanel, BorderLayout.WEST);

        JLabel dateLabel = new JLabel(
                "Last update: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(new Color(189, 195, 199));

        liveBadgeLabel = new JLabel("● Live Dashboard");
        liveBadgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        liveBadgeLabel.setForeground(new Color(46, 204, 113));

        JPanel bottomHeader = new JPanel(new BorderLayout());
        bottomHeader.setOpaque(false);
        bottomHeader.add(dateLabel, BorderLayout.WEST);
        bottomHeader.add(liveBadgeLabel, BorderLayout.EAST);

        header.add(topHeader, BorderLayout.CENTER);
        header.add(bottomHeader, BorderLayout.SOUTH);
        return header;
    }

    private void initAutoRefresh() {
        autoRefreshTimer = new Timer(5000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateDashboard();
                statusLabel.setText("Dashboard auto-updated.");
            }
        });
        autoRefreshTimer.start();
    }

    private JPanel createNavbar() {
        JPanel nav = new JPanel();
        nav.setLayout(new GridLayout(0, 1, 0, 8));
        nav.setBackground(new Color(44, 62, 80));
        nav.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
        nav.setPreferredSize(new Dimension(180, 0));

        String[] buttons = {
                "Dashboard",
                "Books",
                "Students",
                "Add Book",
                "Register Student",
                "Issue Book",
                "Return Book",
                "Update Quantity",
                "Search Book",
                "Logout"
        };

        for (String label : buttons) {
            JButton button = new JButton(label);
            styleNavButton(button);
            button.addActionListener(e -> {
                if (label.equals("Logout")) {
                    new LoginGUI();
                    dispose();
                } else {
                    showCard(mapLabelToCard(label));
                }
            });
            nav.add(button);
        }

        return nav;
    }

    private void styleNavButton(JButton button) {
        button.setBackground(Color.WHITE);
        button.setForeground(new Color(17, 24, 39));
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        JPanel topPanel = new JPanel(new BorderLayout(14, 14));
        topPanel.setOpaque(false);
        topPanel.add(createMetricsPanel(), BorderLayout.CENTER);
        topPanel.add(createProgressPanel(), BorderLayout.SOUTH);

        dashboardArea = createTextArea(12);
        dashboardArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Library Overview"),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        recentActivityArea = createTextArea(12);
        recentActivityArea.setBorder(BorderFactory.createTitledBorder("Recent Activity"));
        recentActivityArea.setText("No activity yet.");

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(dashboardArea), new JScrollPane(recentActivityArea));
        splitPane.setResizeWeight(0.65);
        splitPane.setBorder(null);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMetricsPanel() {
        JPanel metrics = new JPanel(new GridLayout(1, 4, 14, 14));
        metrics.setOpaque(false);

        booksCountLabel = createStatCard("Total Books", "0", new Color(52, 152, 219));
        studentsCountLabel = createStatCard("Students", "0", new Color(46, 204, 113));
        issuedCountLabel = createStatCard("Issued Books", "0", new Color(155, 89, 182));
        capacityLabel = createStatCard("Stock Level", "0 copies", new Color(241, 196, 15));

        metrics.add(booksCountLabel.getParent());
        metrics.add(studentsCountLabel.getParent());
        metrics.add(issuedCountLabel.getParent());
        metrics.add(capacityLabel.getParent());

        return metrics;
    }

    private JPanel createProgressPanel() {
        JPanel progressPanel = new JPanel(new BorderLayout(10, 10));
        progressPanel.setOpaque(false);

        JLabel label = new JLabel("Inventory Utilization");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(44, 62, 80));

        stockProgressBar = new JProgressBar(0, 100);
        stockProgressBar.setStringPainted(true);
        stockProgressBar.setForeground(new Color(39, 174, 96));
        stockProgressBar.setBackground(new Color(236, 240, 241));

        progressPanel.add(label, BorderLayout.NORTH);
        progressPanel.add(stockProgressBar, BorderLayout.CENTER);

        return progressPanel;
    }

    private JPanel createBooksPanel() {
        String[] headers = { "Book ID", "Title", "Author", "Quantity", "Category" };
        booksModel = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        booksTable = new JTable(booksModel);
        styleTable(booksTable);
        return createCardPanel("Books Inventory", new JScrollPane(booksTable));
    }

    private JPanel createStudentsPanel() {
        String[] headers = { "Student ID", "Name", "Department", "Semester" };
        studentsModel = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentsTable = new JTable(studentsModel);
        styleTable(studentsTable);
        return createCardPanel("Registered Students", new JScrollPane(studentsTable));
    }

    private JPanel createCardPanel(String title, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        panel.add(heading, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 231, 233));
        table.setSelectionBackground(new Color(184, 204, 228));
        table.setGridColor(new Color(220, 224, 229));
    }

    private void styleActionButton(JButton button) {
        // Use a light background with dark text for better readability
        button.setBackground(new Color(229, 241, 251));
        button.setForeground(new Color(17, 24, 39));
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(174, 200, 231), 1),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setHorizontalTextPosition(SwingConstants.CENTER);
    }

    private JLabel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(221, 226, 232), 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(95, 106, 118));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return valueLabel;
    }

    private JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 40);
        area.setEditable(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(Color.WHITE);
        return area;
    }

    private void styleInfoLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(108, 122, 137));
    }

    private void populateSearchResultTable(List<Book> books) {
        searchResultModel.setRowCount(0);
        if (books.isEmpty()) {
            statusLabel.setText("No matching books found.");
            searchDetailArea.setText("Use search options to find books by ID, title, author, or category.");
            return;
        }
        statusLabel.setText(books.size() + " books matched the search.");
        for (Book b : books) {
            searchResultModel
                    .addRow(new Object[] { b.getId(), b.getTitle(), b.getAuthor(), b.getQuantity(), b.getCategory() });
        }
        searchDetailArea.setText("Select a result to view details.");
    }

    private void showSearchDetails(Book book) {
        if (book == null) {
            searchDetailArea.setText("No book details available.");
            return;
        }
        searchDetailArea.setText(book.displayInfo());
    }

    private GridBagConstraints newGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }

    private JPanel createAddBookPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        panel.add(createFieldLabel("Book ID:"), gbc);
        JTextField idField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(idField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createFieldLabel("Title:"), gbc);
        JTextField titleField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createFieldLabel("Author:"), gbc);
        JTextField authorField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(authorField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createFieldLabel("Quantity:"), gbc);
        JTextField qtyField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(qtyField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createFieldLabel("Category:"), gbc);
        JTextField categoryField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(categoryField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton saveBtn = new JButton("Save Book");
        styleActionButton(saveBtn);
        saveBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                int qty = Integer.parseInt(qtyField.getText().trim());
                Book book = new Book(id, titleField.getText().trim(), authorField.getText().trim(), qty,
                        categoryField.getText().trim());
                library.addBook(book);
                addRecentActivity("Added book: " + titleField.getText().trim());
                statusLabel.setText("Book added successfully.");
                clearFields(idField, titleField, authorField, qtyField, categoryField);
                updateDashboard();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric values for Book ID and Quantity.",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        panel.add(saveBtn, gbc);

        return panel;
    }

    private JPanel createRegisterStudentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = newGbc();

        panel.add(createFieldLabel("Student ID:"), gbc);
        JTextField idField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(idField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createFieldLabel("Name:"), gbc);
        JTextField nameField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createFieldLabel("Department:"), gbc);
        JTextField deptField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(deptField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createFieldLabel("Semester:"), gbc);
        JTextField semField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(semField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton saveBtn = new JButton("Register Student");
        styleActionButton(saveBtn);
        saveBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                Student student = new Student(id, nameField.getText().trim(), deptField.getText().trim(),
                        semField.getText().trim());
                library.registerStudent(student);
                addRecentActivity("Registered student: " + nameField.getText().trim());
                statusLabel.setText("Student registered successfully.");
                clearFields(idField, nameField, deptField, semField);
                updateDashboard();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric Student ID.", "Input Error",
                        JOptionPane.WARNING_MESSAGE);
            }
        });
        panel.add(saveBtn, gbc);

        return panel;
    }

    private JPanel createIssueBookPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = newGbc();

        panel.add(createFieldLabel("Student ID:"), gbc);
        JTextField studentIdField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(studentIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(createFieldLabel("Book ID to Issue:"), gbc);
        JTextField bookIdField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(bookIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel studentInfoLabel = new JLabel("Student details will show here.");
        styleInfoLabel(studentInfoLabel);
        panel.add(studentInfoLabel, gbc);

        gbc.gridy = 3;
        JLabel bookInfoLabel = new JLabel("Book details will show here when you enter a Book ID.");
        styleInfoLabel(bookInfoLabel);
        panel.add(bookInfoLabel, gbc);

        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actionRow.setOpaque(false);
        JButton previewButton = new JButton("Preview");
        JButton issueButton = new JButton("Issue Book");
        styleActionButton(previewButton);
        styleActionButton(issueButton);
        actionRow.add(previewButton);
        actionRow.add(issueButton);
        panel.add(actionRow, gbc);

        previewButton.addActionListener(e -> {
            try {
                int studentId = Integer.parseInt(studentIdField.getText().trim());
                Student student = library.findStudentById(studentId);
                if (student != null) {
                    studentInfoLabel.setText("Student: " + student.getName() + " (" + student.getDepartment() + ")");
                } else {
                    studentInfoLabel.setText("Student not found. Register the student first.");
                }
            } catch (NumberFormatException ex) {
                studentInfoLabel.setText("Enter a valid numeric Student ID.");
            }

            try {
                int bookId = Integer.parseInt(bookIdField.getText().trim());
                Book book = library.findBookById(bookId);
                if (book != null) {
                    bookInfoLabel.setText("Book: " + book.getTitle() + " — available qty " + book.getQuantity());
                } else {
                    bookInfoLabel.setText("Book not found. Try a different Book ID.");
                }
            } catch (NumberFormatException ex) {
                bookInfoLabel.setText("Enter a valid numeric Book ID.");
            }
        });

        issueButton.addActionListener(e -> {
            try {
                int studentId = Integer.parseInt(studentIdField.getText().trim());
                int bookId = Integer.parseInt(bookIdField.getText().trim());
                Student student = library.findStudentById(studentId);
                Book book = library.findBookById(bookId);
                if (student == null) {
                    JOptionPane.showMessageDialog(this, "Student is not registered.", "Issue Error",
                            JOptionPane.WARNING_MESSAGE);
                    statusLabel.setText("Student not registered.");
                    return;
                }
                if (book == null) {
                    JOptionPane.showMessageDialog(this, "Book ID not found.", "Issue Error",
                            JOptionPane.WARNING_MESSAGE);
                    statusLabel.setText("Book not found.");
                    return;
                }
                if (book.getQuantity() <= 0) {
                    JOptionPane.showMessageDialog(this, "Selected book is currently unavailable.", "Issue Error",
                            JOptionPane.WARNING_MESSAGE);
                    statusLabel.setText("Book unavailable.");
                    return;
                }
                String result = issue.issueBook(bookId, studentId);
                addRecentActivity("Issued '" + book.getTitle() + "' to " + student.getName());
                statusLabel.setText(result);
                clearFields(studentIdField, bookIdField);
                studentInfoLabel.setText("Student details will show here.");
                bookInfoLabel.setText("Book details will show here when you enter a Book ID.");
                updateDashboard();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric Student ID and Book ID.", "Input Error",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createReturnBookPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = newGbc();

        panel.add(createFieldLabel("Return By:"), gbc);
        JComboBox<String> returnTypeCombo = new JComboBox<>(new String[] { "Book ID", "Title" });
        gbc.gridx = 1;
        panel.add(returnTypeCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(createFieldLabel("Search Query:"), gbc);
        JTextField returnQueryField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(returnQueryField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel returnBookInfoLabel = new JLabel("Enter details and click preview to check the book before returning.");
        styleInfoLabel(returnBookInfoLabel);
        panel.add(returnBookInfoLabel, gbc);

        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actionRow.setOpaque(false);
        JButton previewButton = new JButton("Preview");
        JButton returnButton = new JButton("Return Book");
        styleActionButton(previewButton);
        styleActionButton(returnButton);
        actionRow.add(previewButton);
        actionRow.add(returnButton);
        panel.add(actionRow, gbc);

        previewButton.addActionListener(e -> {
            String type = (String) returnTypeCombo.getSelectedItem();
            String query = returnQueryField.getText().trim();
            if (query.isEmpty()) {
                returnBookInfoLabel.setText("Add a search query to preview the return.");
                return;
            }
            if (type.equals("Book ID")) {
                try {
                    int bookId = Integer.parseInt(query);
                    Book book = library.findBookById(bookId);
                    if (book != null) {
                        returnBookInfoLabel.setText("Return: " + book.getTitle() + " (Qty " + book.getQuantity() + ")");
                    } else {
                        returnBookInfoLabel.setText("Book not found by ID.");
                    }
                } catch (NumberFormatException ex) {
                    returnBookInfoLabel.setText("Enter a valid numeric Book ID.");
                }
            } else {
                Book book = library.findBookByTitle(query);
                if (book != null) {
                    returnBookInfoLabel.setText("Return: " + book.getTitle() + " (Qty " + book.getQuantity() + ")");
                } else {
                    returnBookInfoLabel.setText("Book not found by title.");
                }
            }
        });

        returnButton.addActionListener(e -> {
            String type = (String) returnTypeCombo.getSelectedItem();
            String query = returnQueryField.getText().trim();
            if (query.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a Book ID or Title to return.", "Input Required",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            Book bookToReturn = null;
            if (type.equals("Book ID")) {
                try {
                    int bookId = Integer.parseInt(query);
                    bookToReturn = library.findBookById(bookId);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Book ID must be numeric.", "Input Error",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } else {
                bookToReturn = library.findBookByTitle(query);
            }
            if (bookToReturn == null) {
                JOptionPane.showMessageDialog(this, "Could not locate the book to return.", "Return Error",
                        JOptionPane.WARNING_MESSAGE);
                statusLabel.setText("Return failed: book not found.");
                return;
            }
            String result = issue.returnBook(bookToReturn.getId());
            addRecentActivity("Returned book: " + bookToReturn.getTitle());
            statusLabel.setText(result);
            returnBookInfoLabel.setText("Return complete for: " + bookToReturn.getTitle());
            clearFields(returnQueryField);
            updateDashboard();
        });

        return panel;
    }

    private JPanel createUpdateQuantityPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = newGbc();

        panel.add(createFieldLabel("Book ID:"), gbc);
        JTextField idField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(idField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(createFieldLabel("New Quantity:"), gbc);
        JTextField qtyField = new JTextField(18);
        gbc.gridx = 1;
        panel.add(qtyField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton updateButton = new JButton("Update Quantity");
        styleActionButton(updateButton);
        updateButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                int qty = Integer.parseInt(qtyField.getText().trim());
                String result = library.updateQuantity(id, qty);
                addRecentActivity("Updated quantity for book ID " + id + " to " + qty);
                statusLabel.setText(result);
                clearFields(idField, qtyField);
                updateDashboard();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric Book ID and Quantity.", "Input Error",
                        JOptionPane.WARNING_MESSAGE);
            }
        });
        panel.add(updateButton, gbc);

        return panel;
    }

    private JPanel createSearchBookPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = newGbc();

        panel.add(createFieldLabel("Search By:"), gbc);
        searchTypeCombo = new JComboBox<>(new String[] { "ID", "Title", "Author", "Category" });
        gbc.gridx = 1;
        panel.add(searchTypeCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(createFieldLabel("Search Query:"), gbc);
        JTextField queryField = new JTextField();
        queryField.setPreferredSize(new Dimension(360, 36));
        queryField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        queryField.setForeground(new Color(102, 112, 128));
        final String placeholder = "Type search terms (press Enter or wait)";
        queryField.setText(placeholder);
        // placeholder behavior (clear on focus or first key typed)
        queryField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (queryField.getText().equals(placeholder)) {
                    queryField.setText("");
                    queryField.setForeground(new Color(33, 43, 54));
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (queryField.getText().isBlank()) {
                    queryField.setForeground(new Color(102, 112, 128));
                    queryField.setText(placeholder);
                }
            }
        });
        queryField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                if (queryField.getText().equals(placeholder)) {
                    // clear placeholder on first typed character
                    queryField.setText("");
                    queryField.setForeground(new Color(33, 43, 54));
                }
            }
        });
        gbc.gridx = 1;
        panel.add(queryField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actionRow.setOpaque(false);
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        styleActionButton(searchButton);
        styleActionButton(clearButton);
        actionRow.add(searchButton);
        actionRow.add(clearButton);
        panel.add(actionRow, gbc);

        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.5;
        searchResultModel = new DefaultTableModel(new Object[] { "Book ID", "Title", "Author", "Qty", "Category" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        searchResultTable = new JTable(searchResultModel);
        styleTable(searchResultTable);
        searchResultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        searchResultTable.setRowHeight(28);
        // sensible column widths
        if (searchResultTable.getColumnModel().getColumnCount() >= 5) {
            searchResultTable.getColumnModel().getColumn(0).setPreferredWidth(80);
            searchResultTable.getColumnModel().getColumn(1).setPreferredWidth(260);
            searchResultTable.getColumnModel().getColumn(2).setPreferredWidth(160);
            searchResultTable.getColumnModel().getColumn(3).setPreferredWidth(60);
            searchResultTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        }
        JScrollPane resultScroll = new JScrollPane(searchResultTable);
        resultScroll.setPreferredSize(new Dimension(720, 220));
        panel.add(resultScroll, gbc);

        gbc.gridy = 4;
        gbc.weighty = 0.3;
        searchDetailArea = createTextArea(6);
        searchDetailArea.setBorder(BorderFactory.createTitledBorder("Book Details"));
        searchDetailArea.setText("Use the search box above to explore the catalog. Select a row to view details.");
        panel.add(new JScrollPane(searchDetailArea), gbc);

        // live-search debounce timer (400ms)
        searchTypingTimer = new Timer(400, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String field = (String) searchTypeCombo.getSelectedItem();
                String q = queryField.getText().trim();
                if (q.isBlank() || q.equals(placeholder)) {
                    // do not search for empty placeholder
                    return;
                }
                List<Book> books = search.searchBooks(field, q);
                populateSearchResultTable(books);
                addRecentActivity("Searched books by " + field + ": " + q);
                searchTypingTimer.stop();
            }
        });
        searchTypingTimer.setRepeats(false);

        // document listener to trigger live search
        queryField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void schedule() {
                if (searchTypingTimer.isRunning())
                    searchTypingTimer.restart();
                else
                    searchTypingTimer.start();
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                schedule();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                schedule();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                schedule();
            }
        });

        // search on Enter as well
        queryField.addActionListener(e -> {
            if (queryField.getText().trim().isEmpty()
                    || queryField.getText().equals(placeholder)) {
                JOptionPane.showMessageDialog(this, "Enter a search query to continue.", "Input Required",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String field = (String) searchTypeCombo.getSelectedItem();
            String q = queryField.getText().trim();
            List<Book> books = search.searchBooks(field, q);
            populateSearchResultTable(books);
            addRecentActivity("Searched books by " + field + ": " + q);
        });

        searchButton.addActionListener(e -> queryField.postActionEvent());

        clearButton.addActionListener(e -> {
            queryField.setText("");
            searchResultModel.setRowCount(0);
            searchDetailArea.setText("Search results cleared.");
            statusLabel.setText("Ready for a new search.");
        });

        // double-click row to show details
        searchResultTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = searchResultTable.getSelectedRow();
                    if (row >= 0) {
                        int bookId = (int) searchResultModel.getValueAt(row, 0);
                        Book b = library.findBookById(bookId);
                        if (b != null) {
                            searchDetailArea.setText(b.displayInfo());
                        }
                    }
                } else if (e.getClickCount() == 1) {
                    int row = searchResultTable.getSelectedRow();
                    if (row >= 0) {
                        searchDetailArea.setText("Select a row and double-click for full details.");
                    }
                }
            }
        });

        searchResultTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && searchResultTable.getSelectedRow() >= 0) {
                    int selectedId = Integer
                            .parseInt(searchResultModel.getValueAt(searchResultTable.getSelectedRow(), 0).toString());
                    Book selectedBook = library.findBookById(selectedId);
                    showSearchDetails(selectedBook);
                }
            }
        });

        return panel;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(Color.BLACK);
        return label;
    }

    private JPanel statusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(239, 241, 243));
        statusLabel = new JLabel("Ready.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        panel.add(statusLabel, BorderLayout.WEST);
        return panel;
    }

    private String mapLabelToCard(String label) {
        return switch (label) {
            case "Dashboard" -> "dashboard";
            case "Books" -> "books";
            case "Students" -> "students";
            case "Add Book" -> "addBook";
            case "Register Student" -> "registerStudent";
            case "Issue Book" -> "issueBook";
            case "Return Book" -> "returnBook";
            case "Update Quantity" -> "updateQuantity";
            case "Search Book" -> "searchBook";
            default -> "dashboard";
        };
    }

    private void showCard(String cardName) {
        if (cardName.equals("dashboard")) {
            updateDashboard();
        } else if (cardName.equals("books")) {
            refreshBookTable();
        } else if (cardName.equals("students")) {
            refreshStudentTable();
        }
        cardLayout.show(contentPanel, cardName);
    }

    private void refreshBookTable() {
        booksModel.setRowCount(0);
        for (Book b : library.getBooks()) {
            booksModel
                    .addRow(new Object[] { b.getId(), b.getTitle(), b.getAuthor(), b.getQuantity(), b.getCategory() });
        }
        if (booksModel.getRowCount() == 0) {
            statusLabel.setText("No books available.");
        }
    }

    private void refreshStudentTable() {
        studentsModel.setRowCount(0);
        for (Student s : library.getStudents()) {
            studentsModel.addRow(new Object[] { s.getId(), s.getName(), s.getDepartment(), s.getSemester() });
        }
        if (studentsModel.getRowCount() == 0) {
            statusLabel.setText("No students registered.");
        }
    }

    private void updateDashboard() {
        booksTarget = library.getBookCount();
        studentsTarget = library.getStudentCount();
        issuedTarget = library.getIssueRecords().size();

        int totalQuantity = 0;
        for (Book b : library.getBooks()) {
            totalQuantity += b.getQuantity();
        }
        capacityTarget = totalQuantity;

        if (metricsTimer == null) {
            initMetricsTimer();
        }
        if (!metricsTimer.isRunning()) {
            metricsTimer.start();
        }

        updateDashboardText();
    }

    private void updateDashboardText() {
        StringBuilder dashboardText = new StringBuilder();
        dashboardText.append("Total Books: ").append(library.getBookCount()).append("\n");
        dashboardText.append("Total Students: ").append(library.getStudentCount()).append("\n\n");
        dashboardText.append("Issued Books:\n");
        String issueText = library.showIssueRecords();
        dashboardText.append(issueText.isBlank() ? "No issued books yet." : issueText).append("\n\n");
        dashboardText.append("Books Summary:\n");
        dashboardText.append(library.getAllDataSummary());

        dashboardArea.setText(dashboardText.toString());
    }

    private void initMetricsTimer() {
        metricsTimer = new Timer(30, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean updated = false;
                booksDisplayed = animateValue(booksDisplayed, booksTarget);
                studentsDisplayed = animateValue(studentsDisplayed, studentsTarget);
                issuedDisplayed = animateValue(issuedDisplayed, issuedTarget);
                capacityDisplayed = animateValue(capacityDisplayed, capacityTarget);

                if (booksDisplayed != booksTarget || studentsDisplayed != studentsTarget ||
                        issuedDisplayed != issuedTarget || capacityDisplayed != capacityTarget) {
                    updated = true;
                }

                booksCountLabel.setText(String.valueOf(booksDisplayed));
                studentsCountLabel.setText(String.valueOf(studentsDisplayed));
                issuedCountLabel.setText(String.valueOf(issuedDisplayed));
                capacityLabel.setText(capacityDisplayed + " copies");
                stockProgressBar.setValue(Math.min(100, capacityDisplayed * 5));

                if (!updated) {
                    metricsTimer.stop();
                }
            }
        });
    }

    private int animateValue(int current, int target) {
        if (current >= target) {
            return target;
        }
        int diff = target - current;
        return current + Math.max(1, Math.min(8, diff / 3));
    }

    private void loadDemoData() {
        library.addBook(new Book(9001, "Introduction to Algorithms", "Thomas H. Cormen", 8, "Computer Science"));
        library.addBook(new Book(9002, "Design Patterns", "Erich Gamma", 5, "Software Engineering"));
        library.addBook(new Book(9003, "Effective Java", "Joshua Bloch", 6, "Programming"));
        library.registerStudent(new Student(3001, "Aria Khan", "Computer Science", "6th"));
        library.registerStudent(new Student(3002, "Naveen Singh", "Information Systems", "4th"));
        addRecentActivity("Loaded demo collection and sample students.");
        statusLabel.setText("Demo data loaded successfully.");
        updateDashboard();
    }

    private void addRecentActivity(String activity) {
        if (recentActivityArea == null) {
            return;
        }
        String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        recentActivityArea.setText(timestamp + " - " + activity + "\n" + recentActivityArea.getText());
    }

    private void initHeaderAnimation() {
        headerTimer = new Timer(500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pulsePhase = (pulsePhase + 1) % 4;
                int offset = 10 * pulsePhase;
                Color base = new Color(39, 55, 77);
                headerPanel.setBackground(new Color(
                        Math.min(255, base.getRed() + offset),
                        Math.min(255, base.getGreen() + offset),
                        Math.min(255, base.getBlue() + offset)));
                if (liveBadgeLabel != null) {
                    if (pulsePhase % 2 == 0) {
                        liveBadgeLabel.setForeground(new Color(46, 204, 113));
                    } else {
                        liveBadgeLabel.setForeground(new Color(26, 188, 156));
                    }
                }
            }
        });
        headerTimer.start();
    }
}
