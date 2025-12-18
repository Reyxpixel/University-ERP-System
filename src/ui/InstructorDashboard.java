package ui;

import db.erpDB;
import model.*;
import service.AuthService;
import service.ErpService;
import util.ThemeManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InstructorDashboard extends JFrame {
    private static final Color PANEL_ACCENT = new Color(0x42, 0xB0, 0xAC);
    private static final Color BUTTON_DEFAULT = new Color(235, 238, 243);
    private static final Color BUTTON_TEXT = new Color(60, 60, 60);
    private static final String[] NAV_ITEMS = {
            "Home", "Grading"
    };

    private final User user;
    private final erpDB erpDb;
    private Instructor instructor;
    private Image headerBackgroundImage;

    private JTable coursesTable;
    private JTable gradingTable;

    private CardLayout contentLayout;
    private JPanel contentPanel;
    private final Map<String, NavigationButton> navButtons = new LinkedHashMap<>();

    public InstructorDashboard(User user) {
        this.user = user;
        this.erpDb = new erpDB();
        String username = user.getUsername();


        this.instructor = ErpService.getInstructorByEmail(username);

        if (this.instructor == null) {

            List<Instructor> allInstructors = erpDb.getAllInstructors();
            for (Instructor i : allInstructors) {
                String email = i.getEmail() != null ? i.getEmail().toLowerCase() : "";
                String name = i.getName() != null ? i.getName().toLowerCase() : "";
                String usernameLower = username.toLowerCase();

                if (email.equals(usernameLower) ||
                        email.startsWith(usernameLower + "@") ||
                        name.equals(usernameLower)) {
                    this.instructor = i;
                    break;
                }
            }
        }

        if (this.instructor == null) {
            JOptionPane.showMessageDialog(null, "Instructor profile not found. Please contact administrator.");
            dispose();
            new LoginScreen().setVisible(true);
            return;
        }

        loadHeaderBackground();
        initUI();
        refreshAllData();
    }

    private void loadHeaderBackground() {
        try {
            File imgFile = new File("src/ui/iiitdbackground.png");
            if (!imgFile.exists()) {
                imgFile = new File("ui/iiitdbackground.png");
            }
            if (imgFile.exists()) {
                headerBackgroundImage = ImageIO.read(imgFile);
            }
        } catch (IOException e) {
            headerBackgroundImage = null;
        }
    }

    private void initUI() {
        setTitle("Instructor Dashboard - " + instructor.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeManager.getBackgroundColor());

        add(createHeader(), BorderLayout.NORTH);
        
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setOpaque(false);
        mainContainer.add(createSidebar(), BorderLayout.WEST);

        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setOpaque(false);
        contentPanel.add(createHomePanel(), "Home");
        contentPanel.add(createGradingPanel(), "Grading");
        mainContainer.add(contentPanel, BorderLayout.CENTER);
        
        add(mainContainer, BorderLayout.CENTER);

        setActiveSection("Home");
        
        // Update maintenance banner visibility
        updateMaintenanceBannerVisibility();
    }
    
    private void updateMaintenanceBannerVisibility() {
        if (maintenanceBannerRef != null) {
            maintenanceBannerRef.setVisible(isMaintenanceEnabled());
            revalidate();
            repaint();
        }
    }
    
    @Override
    public void setVisible(boolean b) {
        super.setVisible(b);
        if (b) {
            SwingUtilities.invokeLater(() -> {
                setExtendedState(JFrame.MAXIMIZED_BOTH);
            });
        }
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (headerBackgroundImage != null) {
                    int imgW = headerBackgroundImage.getWidth(null);
                    int imgH = headerBackgroundImage.getHeight(null);
                    if (imgW > 0 && imgH > 0) {
                        double scale = Math.max((double) getWidth() / imgW, (double) getHeight() / imgH);
                        int drawW = (int) (imgW * scale);
                        int drawH = (int) (imgH * scale);
                        int x = (getWidth() - drawW) / 2;
                        int y = (getHeight() - drawH) / 2;
                        g2.drawImage(headerBackgroundImage, x, y, drawW, drawH, null);
                    }
                }
                g2.setColor(new Color(25, 25, 25, 160));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(PANEL_ACCENT);
                g2.fillRect(0, getHeight() - 4, getWidth(), 4);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 80));
        header.setBorder(new EmptyBorder(0, 25, 0, 25));

        JLabel title = new JLabel("IIITD ERP • Instructor Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setVerticalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel("Welcome, " + instructor.getName());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(220, 220, 220));
        subtitle.setVerticalAlignment(SwingConstants.CENTER);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(Box.createVerticalGlue());
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);
        titlePanel.add(Box.createVerticalGlue());

        JButton changePasswordBtn = createButton("Change Password", BUTTON_DEFAULT, BUTTON_TEXT);
        changePasswordBtn.setPreferredSize(new Dimension(150, 36));
        changePasswordBtn.setMinimumSize(new Dimension(150, 36));
        changePasswordBtn.setMaximumSize(new Dimension(150, 36));
        changePasswordBtn.addActionListener(e -> openChangePasswordDialog());

        JButton logoutBtn = createButton("Logout", new Color(220, 53, 69));
        logoutBtn.setPreferredSize(new Dimension(100, 36));
        logoutBtn.setMinimumSize(new Dimension(100, 36));
        logoutBtn.setMaximumSize(new Dimension(100, 36));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginScreen().setVisible(true);
        });

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.add(Box.createHorizontalGlue());
        actions.add(changePasswordBtn);
        actions.add(Box.createHorizontalStrut(10));
        actions.add(logoutBtn);

        header.setLayout(new BorderLayout());
        header.add(titlePanel, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        // Add maintenance banner at the top
        JPanel maintenanceBanner = createMaintenanceBanner();
        JPanel headerWithBanner = new JPanel(new BorderLayout());
        headerWithBanner.setOpaque(false);
        headerWithBanner.add(maintenanceBanner, BorderLayout.NORTH);
        headerWithBanner.add(header, BorderLayout.CENTER);
        
        return headerWithBanner;
    }
    
    private JPanel maintenanceBannerRef; // Store reference for dynamic updates
    
    private JPanel createMaintenanceBanner() {
        JPanel banner = new JPanel();
        banner.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        banner.setBackground(new Color(255, 193, 7)); // Warning yellow
        banner.setBorder(new EmptyBorder(8, 0, 8, 0));
        
        JLabel bannerLabel = new JLabel("⚠️ Website is under maintenance - Some features may be unavailable");
        bannerLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bannerLabel.setForeground(new Color(140, 80, 0)); // Dark orange text
        bannerLabel.setIconTextGap(8);
        
        banner.add(bannerLabel);
        banner.setVisible(isMaintenanceEnabled());
        
        // Store reference to update visibility dynamically
        maintenanceBannerRef = banner;
        
        return banner;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(ThemeManager.getNavBackgroundColor());
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));
        sidebar.setPreferredSize(new Dimension(220, 0));
        
        navButtons.clear();
        for (String key : NAV_ITEMS) {
            NavigationButton button = new NavigationButton(key, ThemeManager.getAccentColor());
            button.addActionListener(e -> setActiveSection(key));
            navButtons.put(key, button);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(8));
        }
        
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private void setActiveSection(String key) {
        contentLayout.show(contentPanel, key);
        navButtons.forEach((name, button) -> button.setSelected(name.equals(key)));
        if (key.equals("Grading")) {
            loadGradingCourses();
        }
    }


    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ThemeManager.getBackgroundColor());
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        DefaultTableModel model = new DefaultTableModel(new String[]{"Course Code", "Title", "Credits", "Section", "Students Enrolled", "Capacity", "Manage Weightage"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };
        coursesTable = new JTable(model);
        styleTable(coursesTable);
        coursesTable.setRowHeight(34);
        attachButtonColumn(coursesTable, 6, "Manage", this::handleManageWeightage);

        JButton refreshBtn = createButton("Refresh");
        refreshBtn.addActionListener(e -> loadCourses());

        JPanel actions = createActionBar(refreshBtn);
        return buildModulePanel(actions, coursesTable);
    }
    
    private void handleManageWeightage(int viewRow) {
        int modelRow = coursesTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0) return;
        
        @SuppressWarnings("unchecked")
        List<Section> sections = (List<Section>) coursesTable.getClientProperty("sections");
        if (sections == null || modelRow >= sections.size()) return;
        
        Section section = sections.get(modelRow);
        openWeightageManagementDialog(section);
    }
    
    private void openManageCriteriaForSelection(JComboBox<Course> courseCombo) {
        Course selectedCourse = (Course) courseCombo.getSelectedItem();
        if (selectedCourse == null) {
            showMessage("Select a course to manage its grading criteria.", MessageType.INFO);
            return;
        }

        List<Section> allSections = erpDb.getSectionsByInstructor(instructor.getId());
        List<Section> courseSections = new ArrayList<>();
        for (Section section : allSections) {
            if (section.getCourseId() == selectedCourse.getId()) {
                courseSections.add(section);
            }
        }

        if (courseSections.isEmpty()) {
            showMessage("No sections found for the selected course.", MessageType.INFO);
            return;
        }

        Section targetSection;
        if (courseSections.size() == 1) {
            targetSection = courseSections.get(0);
        } else {
            DefaultComboBoxModel<Section> sectionModel = new DefaultComboBoxModel<>(courseSections.toArray(new Section[0]));
            JComboBox<Section> sectionCombo = new JComboBox<>(sectionModel);
            sectionCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    Component comp = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Section sec) {
                        setText(formatSectionDisplay(sec));
                    }
                    return comp;
                }
            });
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(new EmptyBorder(10, 10, 10, 10));
            panel.add(new JLabel("Select Section:"), BorderLayout.NORTH);
            panel.add(sectionCombo, BorderLayout.CENTER);

            int result = JOptionPane.showConfirmDialog(this, panel, "Select Section", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }
            targetSection = (Section) sectionCombo.getSelectedItem();
            if (targetSection == null) {
                showMessage("Please pick a section to continue.", MessageType.INFO);
                return;
            }
        }

        openWeightageManagementDialog(targetSection);
    }

    private String formatSectionDisplay(Section section) {
        Course course = erpDb.getCourseById(section.getCourseId());
        String courseCode = course != null ? course.getCode() : "Course";
        return courseCode + " • " + section.getName();
    }

    private void openWeightageManagementDialog(Section section) {
        List<GradingCriteria> criteriaList = erpDb.getGradingCriteriaBySection(section.getId());
        if (criteriaList.isEmpty()) {
            erpDb.addGradingCriteria(section.getId(), "midsem", "Midsem Examination", 50.0f);
            erpDb.addGradingCriteria(section.getId(), "endsem", "Endsem Examination", 50.0f);
            criteriaList = erpDb.getGradingCriteriaBySection(section.getId());
        }

        Course course = erpDb.getCourseById(section.getCourseId());
        JDialog dialog = new JDialog(this, "Manage Criteria • " + (course != null ? course.getCode() : "") + " - " + section.getName(), true);
        dialog.setSize(700, 600);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        content.setBackground(Color.WHITE);

        JPanel criteriaPanel = new JPanel();
        criteriaPanel.setLayout(new BoxLayout(criteriaPanel, BoxLayout.Y_AXIS));
        criteriaPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(criteriaPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Grading Criteria"));
        scrollPane.setPreferredSize(new Dimension(650, 400));

        List<WeightageControl> controls = new ArrayList<>();
        for (GradingCriteria criteria : criteriaList) {
            WeightageControl control = createWeightageControl(criteria, controls, section.getId());
            controls.add(control);
            criteriaPanel.add(control.panel);
            criteriaPanel.add(Box.createVerticalStrut(8));
        }

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        addPanel.setBackground(Color.WHITE);

        JButton addQuizBtn = createButton("Add Quiz", PANEL_ACCENT, Color.WHITE);
        JButton addAssignmentBtn = createButton("Add Assignment", PANEL_ACCENT, Color.WHITE);
        JButton addProjectBtn = createButton("Add Project", PANEL_ACCENT, Color.WHITE);
        JButton addBonusBtn = createButton("Add Bonus", PANEL_ACCENT, Color.WHITE);

        JLabel totalLabel = new JLabel("Total: 100%");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addPanel.add(addQuizBtn);
        addPanel.add(addAssignmentBtn);
        addPanel.add(addProjectBtn);
        addPanel.add(addBonusBtn);
        addPanel.add(Box.createHorizontalGlue());
        addPanel.add(totalLabel);

        Runnable updateTotal = () -> {
            float total = calculateTotalWeight(controls);
            totalLabel.setText(String.format("Total: %.1f%%", total));
            if (Math.abs(total - 100.0f) < 0.1f) {
                totalLabel.setForeground(new Color(76, 175, 80));
            } else {
                totalLabel.setForeground(new Color(220, 53, 69));
            }
        };
        for (WeightageControl control : controls) {
            control.setTotalUpdater(updateTotal);
        }
        updateTotal.run();

        addQuizBtn.addActionListener(e -> {
            int quizCount = erpDb.getQuizCountForSection(section.getId());
            String name = "Quiz " + (quizCount + 1);
            float currentTotal = calculateTotalWeight(controls);
            float newWeightage = Math.max(0, Math.min(20, 100 - currentTotal));
            int criteriaId = erpDb.addGradingCriteria(section.getId(), "quiz", name, newWeightage);
            if (criteriaId > 0) {
                GradingCriteria newCriteria = new GradingCriteria(criteriaId, section.getId(), "quiz", name, newWeightage);
                WeightageControl control = createWeightageControl(newCriteria, controls, section.getId());
                controls.add(control);
                control.setTotalUpdater(updateTotal);
                criteriaPanel.add(control.panel, criteriaPanel.getComponentCount());
                criteriaPanel.add(Box.createVerticalStrut(8), criteriaPanel.getComponentCount());
                criteriaPanel.revalidate();
                criteriaPanel.repaint();
                updateTotal.run();
            }
        });

        addAssignmentBtn.addActionListener(e -> {
            int count = (int) controls.stream().filter(c -> "assignment".equalsIgnoreCase(c.criteria.getType())).count();
            String name = "Assignment " + (count + 1);
            float currentTotal = calculateTotalWeight(controls);
            float newWeightage = Math.max(0, Math.min(20, 100 - currentTotal));
            int criteriaId = erpDb.addGradingCriteria(section.getId(), "assignment", name, newWeightage);
            if (criteriaId > 0) {
                GradingCriteria newCriteria = new GradingCriteria(criteriaId, section.getId(), "assignment", name, newWeightage);
                WeightageControl control = createWeightageControl(newCriteria, controls, section.getId());
                controls.add(control);
                control.setTotalUpdater(updateTotal);
                criteriaPanel.add(control.panel, criteriaPanel.getComponentCount());
                criteriaPanel.add(Box.createVerticalStrut(8), criteriaPanel.getComponentCount());
                criteriaPanel.revalidate();
                criteriaPanel.repaint();
                updateTotal.run();
            }
        });

        addProjectBtn.addActionListener(e -> {
            int count = (int) controls.stream().filter(c -> "project".equalsIgnoreCase(c.criteria.getType())).count();
            String name = "Project " + (count + 1);
            float currentTotal = calculateTotalWeight(controls);
            float newWeightage = Math.max(0, Math.min(30, 100 - currentTotal));
            int criteriaId = erpDb.addGradingCriteria(section.getId(), "project", name, newWeightage);
            if (criteriaId > 0) {
                GradingCriteria newCriteria = new GradingCriteria(criteriaId, section.getId(), "project", name, newWeightage);
                WeightageControl control = createWeightageControl(newCriteria, controls, section.getId());
                controls.add(control);
                control.setTotalUpdater(updateTotal);
                criteriaPanel.add(control.panel, criteriaPanel.getComponentCount());
                criteriaPanel.add(Box.createVerticalStrut(8), criteriaPanel.getComponentCount());
                criteriaPanel.revalidate();
                criteriaPanel.repaint();
                updateTotal.run();
            }
        });

        addBonusBtn.addActionListener(e -> {
            int count = (int) controls.stream().filter(c -> "bonus".equalsIgnoreCase(c.criteria.getType())).count();
            String name = "Bonus " + (count + 1);
            float currentTotal = calculateTotalWeight(controls);
            float newWeightage = Math.max(0, Math.min(10, 100 - currentTotal));
            int criteriaId = erpDb.addGradingCriteria(section.getId(), "bonus", name, newWeightage);
            if (criteriaId > 0) {
                GradingCriteria newCriteria = new GradingCriteria(criteriaId, section.getId(), "bonus", name, newWeightage);
                WeightageControl control = createWeightageControl(newCriteria, controls, section.getId());
                controls.add(control);
                control.setTotalUpdater(updateTotal);
                criteriaPanel.add(control.panel, criteriaPanel.getComponentCount());
                criteriaPanel.add(Box.createVerticalStrut(8), criteriaPanel.getComponentCount());
                criteriaPanel.revalidate();
                criteriaPanel.repaint();
                updateTotal.run();
            }
        });

        JButton saveBtn = createButton("Save", PANEL_ACCENT, Color.WHITE);
        saveBtn.addActionListener(e -> {
            float total = calculateTotalWeight(controls);
            if (Math.abs(total - 100.0f) > 0.1f) {
                showMessage("Weightages must sum to 100% before saving.", MessageType.ERROR);
                return;
            }
            for (WeightageControl control : controls) {
                erpDb.updateGradingCriteriaWeightage(control.criteria.getId(), control.slider.getValue());
            }
            showMessage("Weightages saved successfully.", MessageType.SUCCESS);
            dialog.dispose();
        });

        JButton cancelBtn = createButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);

        content.add(scrollPane, BorderLayout.CENTER);
        content.add(addPanel, BorderLayout.NORTH);
        content.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    private float calculateTotalWeight(List<WeightageControl> controls) {
        float total = 0;
        for (WeightageControl control : controls) {
            total += control.slider.getValue();
        }
        return total;
    }

    private static class WeightageControl {
        GradingCriteria criteria;
        JPanel panel;
        JSlider slider;
        Runnable totalUpdater;

        void setTotalUpdater(Runnable updater) {
            this.totalUpdater = updater;
        }
    }

    private WeightageControl createWeightageControl(GradingCriteria criteria, List<WeightageControl> allControls, int sectionId) {
        WeightageControl control = new WeightageControl();
        control.criteria = criteria;

        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel nameLabel = new JLabel(criteria.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(new Color(50, 50, 50));

        JSlider slider = new JSlider(0, 100, Math.round(criteria.getWeightage()));
        slider.setPaintTicks(true);
        slider.setMajorTickSpacing(25);
        slider.setMinorTickSpacing(5);
        slider.setSnapToTicks(false);

        JTextField textField = new JTextField(String.format("%.1f", criteria.getWeightage()));
        textField.setPreferredSize(new Dimension(60, 25));
        textField.setHorizontalAlignment(SwingConstants.CENTER);

        slider.addChangeListener(e -> {
            textField.setText(String.format("%.1f", (float) slider.getValue()));
            if (control.totalUpdater != null) {
                control.totalUpdater.run();
            }
        });

        textField.addActionListener(e -> {
            try {
                float value = Float.parseFloat(textField.getText());
                value = Math.max(0, Math.min(100, value));
                slider.setValue(Math.round(value));
                if (control.totalUpdater != null) {
                    control.totalUpdater.run();
                }
            } catch (NumberFormatException ex) {
                textField.setText(String.format("%.1f", (float) slider.getValue()));
            }
        });

        JButton deleteBtn = null;
        if (!"midsem".equalsIgnoreCase(criteria.getType()) && !"endsem".equalsIgnoreCase(criteria.getType())) {
            deleteBtn = createButton("Delete", new Color(220, 53, 69), Color.WHITE);
            deleteBtn.setPreferredSize(new Dimension(70, 25));
            deleteBtn.addActionListener(e -> {
                if (allControls.size() <= 2) {
                    showMessage("At least two criteria (midsem and endsem) must remain.", MessageType.ERROR);
                    return;
                }
                if (confirmAction("Delete " + criteria.getName() + "?")) {
                    erpDb.deleteGradingCriteria(criteria.getId());
                    Container parent = panel.getParent();
                    if (parent != null) {
                        int index = parent.getComponentZOrder(panel);
                        parent.remove(panel);
                        if (index >= 0 && index < parent.getComponentCount()) {
                            Component spacer = parent.getComponent(index);
                            if (spacer instanceof Box.Filler) {
                                parent.remove(spacer);
                            }
                        }
                        parent.revalidate();
                        parent.repaint();
                    }
                    allControls.remove(control);
                    if (control.totalUpdater != null) {
                        control.totalUpdater.run();
                    }
                }
            });
        }

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.add(new JLabel("%"));
        rightPanel.add(textField);
        if (deleteBtn != null) {
            rightPanel.add(deleteBtn);
        }

        JPanel centerPanel = new JPanel(new BorderLayout(10, 5));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(slider, BorderLayout.CENTER);
        centerPanel.add(rightPanel, BorderLayout.EAST);

        panel.add(nameLabel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        control.panel = panel;
        control.slider = slider;
        return control;
    }
    
    private JPanel createGradingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ThemeManager.getBackgroundColor());
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));


        JPanel courseSelectionPanel = new RoundedPanel(28, ThemeManager.getPanelColor());
        courseSelectionPanel.setLayout(new BorderLayout());
        courseSelectionPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel selectLabel = new JLabel("Select Course to Grade:");
        selectLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        selectLabel.setForeground(new Color(50, 50, 50));

        DefaultComboBoxModel<Course> courseModel = new DefaultComboBoxModel<>();
        JComboBox<Course> courseCombo = new JComboBox<>(courseModel);
        styleComboBox(courseCombo);
        courseCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component component = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Course course) {
                    setText(course.getCode() + " • " + course.getTitle());
                } else if (value == null) {
                    setText("Select a course...");
                }
                return component;
            }
        });

        JButton loadStudentsBtn = createButton("Load Students", PANEL_ACCENT, Color.WHITE);
        loadStudentsBtn.addActionListener(e -> {
            Course selected = (Course) courseCombo.getSelectedItem();
            if (selected != null) {
                loadStudentsForGrading(selected);
            } else {
                showMessage("Please select a course first.", MessageType.INFO);
            }
        });

        JButton manageCriteriaBtn = createButton("Manage Criteria", PANEL_ACCENT, Color.WHITE);
        manageCriteriaBtn.addActionListener(e -> openManageCriteriaForSelection(courseCombo));

        JPanel coursePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        coursePanel.setOpaque(false);
        coursePanel.add(selectLabel);
        coursePanel.add(Box.createHorizontalStrut(10));
        coursePanel.add(courseCombo);
        coursePanel.add(Box.createHorizontalStrut(10));
        coursePanel.add(loadStudentsBtn);
        coursePanel.add(manageCriteriaBtn);

        coursePanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        courseSelectionPanel.add(coursePanel, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Student Name", "Email", "SGPA"}, 0);
        gradingTable = new JTable(model);
        styleTable(gradingTable);
        gradingTable.setRowHeight(34);

        JButton expandBtn = createButton("Expand Selected", PANEL_ACCENT, Color.WHITE);
        expandBtn.addActionListener(e -> {
            int row = gradingTable.getSelectedRow();
            if (row >= 0) {
                handleExpandGrading(row);
            } else {
                showMessage("Select a student first.", MessageType.INFO);
            }
        });

        JPanel tableActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        tableActions.setOpaque(false);
        tableActions.add(expandBtn);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.add(tableActions, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(gradingTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        courseSelectionPanel.add(tablePanel, BorderLayout.CENTER);

        panel.add(courseSelectionPanel, BorderLayout.CENTER);


        gradingTable.putClientProperty("courseCombo", courseCombo);

        return panel;
    }

    private void loadCourses() {
        DefaultTableModel model = (DefaultTableModel) coursesTable.getModel();
        model.setRowCount(0);
        List<Section> sections = erpDb.getSectionsByInstructor(instructor.getId());
        coursesTable.putClientProperty("sections", sections);

        for (Section section : sections) {
            Course course = erpDb.getCourseById(section.getCourseId());
            int enrolled = erpDb.getEnrollmentCountForSection(section.getId());

            model.addRow(new Object[]{
                    course != null ? course.getCode() : "?",
                    course != null ? course.getTitle() : "?",
                    course != null ? course.getCredits() : 0,
                    section.getName(),
                    enrolled,
                    section.getCapacity(),
                    "Manage"
            });
        }
    }
    
    private void attachButtonColumn(JTable table, int columnIndex, String label, java.util.function.IntConsumer handler) {
        TableColumn column = table.getColumnModel().getColumn(columnIndex);
        column.setCellRenderer(new ButtonCellRenderer(label));
        column.setCellEditor(new ButtonCellEditor(table, label, handler));
        column.setPreferredWidth(100);
        column.setMinWidth(80);
        column.setMaxWidth(120);
    }

    private void loadGradingCourses() {
        @SuppressWarnings("unchecked")
        JComboBox<Course> courseCombo = (JComboBox<Course>) gradingTable.getClientProperty("courseCombo");
        if (courseCombo == null) return;

        DefaultComboBoxModel<Course> model = (DefaultComboBoxModel<Course>) courseCombo.getModel();
        model.removeAllElements();

        List<Section> sections = erpDb.getSectionsByInstructor(instructor.getId());
        List<Course> courses = new ArrayList<>();
        java.util.Set<Integer> courseIds = new java.util.HashSet<>();
        for (Section section : sections) {
            Course course = erpDb.getCourseById(section.getCourseId());
            if (course != null && !courseIds.contains(course.getId())) {
                courses.add(course);
                courseIds.add(course.getId());
            }
        }

        for (Course course : courses) {
            model.addElement(course);
        }
    }

    private void loadStudentsForGrading(Course course) {
        DefaultTableModel model = (DefaultTableModel) gradingTable.getModel();
        model.setRowCount(0);


        List<Section> allSections = erpDb.getSectionsByInstructor(instructor.getId());
        List<Section> courseSections = new ArrayList<>();
        for (Section section : allSections) {
            if (section.getCourseId() == course.getId()) {
                courseSections.add(section);
            }
        }

        List<Enrollment> allEnrollments = new ArrayList<>();
        for (Section section : courseSections) {
            allEnrollments.addAll(erpDb.getEnrollmentsBySection(section.getId()));
        }

        gradingTable.putClientProperty("enrollments", allEnrollments);

        for (Enrollment enrollment : allEnrollments) {
            Student student = erpDb.getStudentById(enrollment.getStudentId());
            if (student == null) continue;

            Grade grade = enrollment.getGradeId() != null
                    ? erpDb.getGradeById(enrollment.getGradeId())
                    : null;

            String sgpa = "-";
            if (grade != null && grade.getSGPA() != null) {
                sgpa = String.format("%.2f", grade.getSGPA());
            }

            model.addRow(new Object[]{
                    student.getName(),
                    student.getEmail(),
                    sgpa
            });
        }
    }

    private void handleExpandGrading(int viewRow) {
        if (isMaintenanceEnabled()) {
            showMessage("Grading is currently disabled due to maintenance mode.", MessageType.ERROR);
            return;
        }
        
        @SuppressWarnings("unchecked")
        List<Enrollment> enrollments = (List<Enrollment>) gradingTable.getClientProperty("enrollments");
        if (enrollments == null || viewRow < 0) {
            return;
        }
        int modelRow = gradingTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= enrollments.size()) {
            return;
        }
        Enrollment enrollment = enrollments.get(modelRow);
        openGradingDialog(enrollment);
    }
    
    private boolean isMaintenanceEnabled() {
        Settings setting = erpDb.getSetting("maintenance_mode");
        return setting != null && "ON".equalsIgnoreCase(setting.getValue());
    }

    private void openGradingDialog(Enrollment enrollment) {
        Student student = erpDb.getStudentById(enrollment.getStudentId());
        Section section = erpDb.getSectionById(enrollment.getSectionId());
        Course course = section != null ? erpDb.getCourseById(section.getCourseId()) : null;
        
        // Get grading criteria for this section
        List<GradingCriteria> criteriaList = erpDb.getGradingCriteriaBySection(section.getId());
        if (criteriaList.isEmpty()) {
            showMessage("No grading criteria set for this section. Please set weightages first.", MessageType.ERROR);
            return;
        }
        
        // Get existing grade breakdown
        List<GradeBreakdown> existingBreakdown = erpDb.getGradeBreakdownByEnrollment(enrollment.getId());
        Map<Integer, Float> existingScores = new java.util.HashMap<>();
        for (GradeBreakdown bd : existingBreakdown) {
            existingScores.put(bd.getCriteriaId(), bd.getScore());
        }

        JDialog dialog = new JDialog(this, "Grade Student • " + (student != null ? student.getName() : "Unknown"), true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        content.setBackground(Color.WHITE);

        // Info panel
        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        infoPanel.setBackground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(new JLabel("Student:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(student != null ? student.getName() : "-"), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        infoPanel.add(new JLabel("Course:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(course != null ? course.getCode() + " • " + course.getTitle() : "-"), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        infoPanel.add(new JLabel("Section:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(section != null ? section.getName() : "-"), gbc);

        // Criteria input panel
        JPanel criteriaPanel = new JPanel();
        criteriaPanel.setLayout(new BoxLayout(criteriaPanel, BoxLayout.Y_AXIS));
        criteriaPanel.setBackground(Color.WHITE);
        criteriaPanel.setBorder(BorderFactory.createTitledBorder("Enter Scores (out of 100)"));

        Map<Integer, JTextField> scoreFields = new java.util.HashMap<>();
        Map<Integer, GradingCriteria> criteriaMap = new java.util.HashMap<>();
        
        for (GradingCriteria criteria : criteriaList) {
            criteriaMap.put(criteria.getId(), criteria);
            
            JPanel row = new JPanel(new BorderLayout(10, 5));
            row.setBackground(Color.WHITE);
            
            JLabel label = new JLabel(criteria.getName() + " (" + String.format("%.1f", criteria.getWeightage()) + "%):");
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            
            JTextField scoreField = createInputField(existingScores.containsKey(criteria.getId()) 
                ? String.format("%.2f", existingScores.get(criteria.getId())) : "");
            scoreField.setPreferredSize(new Dimension(100, 25));
            scoreField.setHorizontalAlignment(SwingConstants.RIGHT);
            
            JLabel outOfLabel = new JLabel("/ 100");
            outOfLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            outOfLabel.setForeground(new Color(100, 100, 100));
            
            JPanel fieldPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
            fieldPanel.setBackground(Color.WHITE);
            fieldPanel.add(scoreField);
            fieldPanel.add(outOfLabel);
            
            row.add(label, BorderLayout.WEST);
            row.add(fieldPanel, BorderLayout.EAST);
            row.setBorder(new EmptyBorder(5, 0, 5, 0));
            
            criteriaPanel.add(row);
            scoreFields.put(criteria.getId(), scoreField);
        }
        
        JScrollPane criteriaScroll = new JScrollPane(criteriaPanel);
        criteriaScroll.setPreferredSize(new Dimension(550, 200));
        
        // Result panel
        JPanel resultPanel = new JPanel(new BorderLayout(10, 5));
        resultPanel.setBackground(Color.WHITE);
        resultPanel.setBorder(BorderFactory.createTitledBorder("Final Result"));
        
        JLabel calculatedLabel = new JLabel("Final Score: - / 100");
        calculatedLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        calculatedLabel.setForeground(new Color(50, 50, 50));
        
        JLabel sgpaLabel = new JLabel("SGPA: - / 10.0");
        sgpaLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sgpaLabel.setForeground(PANEL_ACCENT);
        
        // Update calculation when fields change
        java.util.function.Consumer<Void> updateCalculation = v -> {
            float totalScore = 0;
            boolean allFilled = true;
            
            for (Map.Entry<Integer, JTextField> entry : scoreFields.entrySet()) {
                int criteriaId = entry.getKey();
                String text = entry.getValue().getText().trim();
                if (text.isEmpty()) {
                    allFilled = false;
                    continue;
                }
                try {
                    float score = Float.parseFloat(text);
                    score = Math.max(0, Math.min(100, score));
                    GradingCriteria criteria = criteriaMap.get(criteriaId);
                    totalScore += score * (criteria.getWeightage() / 100.0f);
                } catch (NumberFormatException e) {
                    allFilled = false;
                }
            }
            
            if (allFilled && !scoreFields.isEmpty()) {
                totalScore = Math.min(100, totalScore);
                float sgpa = (totalScore / 100.0f) * 10.0f;
                calculatedLabel.setText(String.format("Final Score: %.2f / 100", totalScore));
                sgpaLabel.setText(String.format("SGPA: %.2f / 10.0", sgpa));
            } else {
                calculatedLabel.setText("Final Score: - / 100");
                sgpaLabel.setText("SGPA: - / 10.0");
            }
        };
        
        for (JTextField field : scoreFields.values()) {
            field.addActionListener(e -> updateCalculation.accept(null));
            field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void changedUpdate(javax.swing.event.DocumentEvent e) { updateCalculation.accept(null); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { updateCalculation.accept(null); }
                public void insertUpdate(javax.swing.event.DocumentEvent e) { updateCalculation.accept(null); }
            });
        }
        
        resultPanel.add(calculatedLabel, BorderLayout.WEST);
        resultPanel.add(sgpaLabel, BorderLayout.EAST);

        JButton saveBtn = createButton("Save", PANEL_ACCENT, Color.WHITE);
        saveBtn.addActionListener(e -> {
            // Validate all fields are filled
            boolean allValid = true;
            for (JTextField field : scoreFields.values()) {
                String text = field.getText().trim();
                if (text.isEmpty()) {
                    allValid = false;
                    break;
                }
                try {
                    float score = Float.parseFloat(text);
                    if (score < 0 || score > 100) {
                        allValid = false;
                        break;
                    }
                } catch (NumberFormatException ex) {
                    allValid = false;
                    break;
                }
            }
            
            if (!allValid) {
                showMessage("Please enter valid scores (0-100) for all criteria.", MessageType.ERROR);
                return;
            }
            
            // Save all score breakdowns
            boolean allSaved = true;
            for (Map.Entry<Integer, JTextField> entry : scoreFields.entrySet()) {
                int criteriaId = entry.getKey();
                float score = Float.parseFloat(entry.getValue().getText().trim());
                score = Math.max(0, Math.min(100, score));
                
                if (!erpDb.saveOrUpdateGradeBreakdown(enrollment.getId(), criteriaId, score)) {
                    allSaved = false;
                }
            }
            
            if (!allSaved) {
                showMessage("Unable to save some scores.", MessageType.ERROR);
                return;
            }
            
            // Calculate and save final SGPA
            float finalScore = erpDb.calculateFinalScore(enrollment.getId());
            float sgpa = (finalScore / 100.0f) * 10.0f;
            sgpa = Math.min(10.0f, sgpa);
            
            int gradeId = erpDb.createOrUpdateGrade(enrollment.getId(), sgpa);
            if (gradeId > 0) {
                showMessage("Grades saved successfully.", MessageType.SUCCESS);
                loadStudentsForGrading(course);
                dialog.dispose();
            } else {
                showMessage("Unable to save final grade.", MessageType.ERROR);
            }
        });

        JButton cancelBtn = createButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(infoPanel, BorderLayout.NORTH);
        centerPanel.add(criteriaScroll, BorderLayout.CENTER);
        centerPanel.add(resultPanel, BorderLayout.SOUTH);

        content.add(centerPanel, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        
        // Initial calculation
        updateCalculation.accept(null);
        
        dialog.setVisible(true);
    }

    private void refreshAllData() {
        loadCourses();
    }

    private void openChangePasswordDialog() {
        RoundedPasswordField currentField = createPasswordField();
        RoundedPasswordField newField = createPasswordField();
        RoundedPasswordField confirmField = createPasswordField();

        JPanel form = createFormPanel();
        GridBagConstraints gbc = createFormConstraints();
        addFormHeading(form, gbc, "Change Password");
        addFormRow(form, gbc, "Current Password", currentField);
        addFormRow(form, gbc, "New Password", newField);
        addFormRow(form, gbc, "Confirm New Password", confirmField);

        if (!showFormDialog("Change Password", form)) {
            return;
        }

        String current = new String(currentField.getPassword());
        String next = new String(newField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (next.isEmpty() || !next.equals(confirm)) {
            showMessage("New passwords do not match or are empty.", MessageType.ERROR);
            return;
        }

        boolean changed = AuthService.changePassword(user.getUsername(), current, next);
        if (!changed) {
            showMessage("Unable to change password. Verify your current password.", MessageType.ERROR);
            return;
        }

        showMessage("Password updated successfully.", MessageType.SUCCESS);
    }

    private JPanel buildModulePanel(JPanel actions, JTable table) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(ThemeManager.getBackgroundColor());
        wrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        RoundedPanel card = new RoundedPanel(28, ThemeManager.getPanelColor());
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.add(actions, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        card.add(scrollPane, BorderLayout.CENTER);

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createActionBar(JButton... buttons) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        for (JButton button : buttons) {
            actions.add(button);
        }
        return actions;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new SimpleTableCellRenderer());
        table.setBackground(ThemeManager.getTableBackgroundColor());
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(ThemeManager.getAccentColor());
        table.setSelectionForeground(Color.WHITE);
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 42));
        header.setBackground(ThemeManager.getTableHeaderColor());
        header.setForeground(ThemeManager.getTextColor());
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, ThemeManager.getBorderColor()),
                new EmptyBorder(10, 12, 10, 12)
        ));
    }


    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(228, 233, 240)),
                new EmptyBorder(20, 25, 20, 25)
        ));
        return panel;
    }

    private GridBagConstraints createFormConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridy = -1;
        return gbc;
    }

    private void addFormHeading(JPanel panel, GridBagConstraints gbc, String heading) {
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        JLabel label = new JLabel(heading);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(new Color(45, 45, 45));
        panel.add(label, gbc);
        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 15);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field) {
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(90, 95, 105));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private RoundedTextField createInputField(String value) {
        RoundedTextField field = new RoundedTextField();
        if (value != null) {
            field.setText(value);
        }
        return field;
    }

    private RoundedPasswordField createPasswordField() {
        return new RoundedPasswordField();
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(ThemeManager.getPanelColor());
        combo.setForeground(ThemeManager.getTextColor());
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorderColor(), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton();
                button.setBorderPainted(false);
                button.setContentAreaFilled(false);
                button.setFocusPainted(false);
                button.setIcon(new javax.swing.ImageIcon() {
                    @Override
                    public void paintIcon(Component c, Graphics g, int x, int y) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ThemeManager.getTextColor());
                        int[] xPoints = {x, x + 6, x + 12};
                        int[] yPoints = {y + 4, y + 10, y + 4};
                        g2.fillPolygon(xPoints, yPoints, 3);
                        g2.dispose();
                    }
                    @Override
                    public int getIconWidth() { return 12; }
                    @Override
                    public int getIconHeight() { return 14; }
                });
                return button;
            }
        });
    }

    private boolean showFormDialog(String title, JPanel form) {
        final boolean[] result = {false};

        JButton saveBtn = createButton("Save", PANEL_ACCENT, Color.WHITE);
        JButton cancelBtn = createButton("Cancel");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);

        JPanel dialogPanel = new JPanel(new BorderLayout());
        dialogPanel.setBackground(Color.WHITE);
        dialogPanel.setBorder(new EmptyBorder(0, 0, 0, 0));
        dialogPanel.add(form, BorderLayout.CENTER);
        dialogPanel.add(buttonPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, title, true);
        dialog.setContentPane(dialogPanel);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        saveBtn.addActionListener(e -> {
            result[0] = true;
            dialog.setVisible(false);
            dialog.dispose();
        });
        cancelBtn.addActionListener(e -> {
            result[0] = false;
            dialog.setVisible(false);
            dialog.dispose();
        });

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);

        return result[0];
    }

    private boolean confirmAction(String message) {
        final boolean[] result = {false};

        JLabel label = new JLabel("<html><div style='width:360px'>" + message.replace("\n", "<br>") + "</div></html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(new Color(60, 60, 60));
        label.setBorder(new EmptyBorder(25, 25, 15, 25));

        JButton yesBtn = createButton("Yes", PANEL_ACCENT, Color.WHITE);
        JButton noBtn = createButton("No");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(0, 20, 20, 20));
        buttonPanel.add(noBtn);
        buttonPanel.add(yesBtn);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(label, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "Please Confirm", true);
        dialog.setContentPane(contentPanel);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        yesBtn.addActionListener(e -> {
            result[0] = true;
            dialog.setVisible(false);
            dialog.dispose();
        });

        noBtn.addActionListener(e -> {
            result[0] = false;
            dialog.setVisible(false);
            dialog.dispose();
        });

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);

        return result[0];
    }

    private void showMessage(String message, MessageType type) {
        JLabel label = new JLabel(message);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(new Color(50, 50, 50));
        label.setBorder(new EmptyBorder(25, 25, 15, 25));

        JButton okBtn = createButton("OK", type.background, type.foreground);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.add(okBtn);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(label, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, type.title, true);
        dialog.setContentPane(contentPanel);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        okBtn.addActionListener(e -> {
            dialog.setVisible(false);
            dialog.dispose();
        });

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
    }

    private JButton createButton(String text) {
        return createButton(text, ThemeManager.getButtonDefaultColor(), ThemeManager.getButtonTextColor());
    }

    private JButton createButton(String text, Color color) {
        return createButton(text, color, Color.WHITE);
    }

    private JButton createButton(String text, Color color, Color foreground) {
        RoundedButton button = new RoundedButton(text, color, foreground);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return button;
    }


    private static class NavigationButton extends JToggleButton {
        private final Color activeColor;

        NavigationButton(String text, Color activeColor) {
            super(text);
            this.activeColor = activeColor;
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(14, 20, 14, 20));
            setBorder(new EmptyBorder(14, 20, 14, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (isSelected()) {
                g2.setColor(activeColor);
                g2.fillRoundRect(8, 4, getWidth() - 16, getHeight() - 8, 12, 12);
                setForeground(Color.WHITE);
            } else {
                setForeground(ThemeManager.getTextColor());
                if (getModel().isRollover()) {
                    g2.setColor(ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(245, 245, 245));
                    g2.fillRoundRect(8, 4, getWidth() - 16, getHeight() - 8, 12, 12);
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedTextField extends JTextField {
        private final int radius = 24;

        RoundedTextField() {
            super(20);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(new Color(40, 40, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(248, 250, 252));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(new Color(228, 233, 240));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {

        }
    }

    private static class RoundedPasswordField extends JPasswordField {
        private final int radius = 24;

        RoundedPasswordField() {
            super(20);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(new Color(40, 40, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(248, 250, 252));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(new Color(228, 233, 240));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {

        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg;

        RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg = bg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class SimpleTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            component.setBackground(isSelected ? table.getSelectionBackground() : ThemeManager.getTableBackgroundColor());
            component.setForeground(isSelected ? table.getSelectionForeground() : ThemeManager.getTextColor());
            if (component instanceof JComponent jComponent) {
                jComponent.setBorder(new EmptyBorder(10, 12, 10, 12));
            }
            JLabel label = (JLabel) component;
            String columnName = table.getColumnName(column);
            if (columnName.equals("Credits") || columnName.equals("Students Enrolled") || columnName.equals("Capacity")) {
                label.setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                label.setHorizontalAlignment(SwingConstants.LEFT);
            }
            return component;
        }
    }


    private static class RoundedButton extends JButton {
        private final int cornerRadius = 22;
        private final Color baseColor;
        private final Color textColor;

        RoundedButton(String text, Color baseColor, Color textColor) {
            super(text);
            this.baseColor = baseColor;
            this.textColor = textColor;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(10, 22, 10, 22));
            setForeground(textColor);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color paintColor = baseColor;
            if (!isEnabled()) {
                paintColor = baseColor.darker();
            } else if (getModel().isPressed()) {
                paintColor = baseColor.darker();
            } else if (getModel().isRollover()) {
                paintColor = baseColor.brighter();
            }
            g2.setColor(paintColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
            g2.setColor(new Color(0, 0, 0, 25));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            g2.dispose();
            setForeground(textColor);
            super.paintComponent(g);
        }
    }

    private class ButtonCellRenderer extends RoundedButton implements TableCellRenderer {
        ButtonCellRenderer(String text) {
            super(text, ThemeManager.getAccentColor(), Color.WHITE);
            setFont(new Font("Segoe UI", Font.PLAIN, 10));
            setMargin(new Insets(2, 6, 2, 6));
            setPreferredSize(new Dimension(80, 22));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    private class ButtonCellEditor extends AbstractCellEditor implements TableCellEditor, ActionListener {
        private final java.util.function.IntConsumer handler;
        private final RoundedButton button;
        private int viewRow;

        ButtonCellEditor(JTable table, String label, java.util.function.IntConsumer handler) {
            this.handler = handler;
            this.button = new RoundedButton(label, ThemeManager.getAccentColor(), Color.WHITE);
            this.button.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            this.button.setMargin(new Insets(2, 8, 2, 8));
            this.button.setPreferredSize(new Dimension(80, 22));
            this.button.addActionListener(this);
        }

        @Override
        public Object getCellEditorValue() {
            return button.getText();
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.viewRow = row;
            return button;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            handler.accept(viewRow);
            fireEditingStopped();
        }
    }

    private enum MessageType {
        SUCCESS("Success", new Color(76, 175, 80), Color.WHITE),
        ERROR("Action Needed", new Color(220, 53, 69), Color.WHITE),
        INFO("Heads Up", new Color(66, 176, 172), Color.WHITE);

        final String title;
        final Color background;
        final Color foreground;

        MessageType(String title, Color background, Color foreground) {
            this.title = title;
            this.background = background;
            this.foreground = foreground;
        }
    }
}
