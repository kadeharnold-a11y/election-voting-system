import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class ElectionGUI extends JFrame {
    private static final Color NAVY = new Color(0x14, 0x2B, 0x4A);
    private static final Color LIGHT_BLUE = new Color(0xEA, 0xF1, 0xF8);
    private static final Color ACCENT = new Color(0x28, 0x78, 0xC8);
    private static final String DEMO_ADMIN_ID = "admin";
    private static final String DEMO_ADMIN_PASSWORD = "admin123";

    private enum AccessMode {
        NONE, ADMIN, VOTER
    }

    private Election election;
    private VotingPortal votingPortal;
    private AccessMode accessMode = AccessMode.NONE;
    private final JPanel mainContentPanel;
    private final JPanel screenPanel;
    private final JPanel sidebarPanel;
    private final CardLayout cardLayout;
    private final List<JComboBox<Candidate>> preferenceSelectors = new ArrayList<>();
    private CardLayout resultsCardLayout;
    private JPanel resultsContentPanel;
    private JLabel voterWinnerLabel;
    private String publishedWinnerText = "The administrator has not calculated results yet.";
    private String publishedMethodName = "";
    private JLabel dashboardStatusValue;
    private JLabel dashboardCandidateCount;
    private JLabel dashboardVoteCount;
    private JLabel accessStatusLabel;
    private JLabel adminLoginStatusLabel;
    private JLabel electionSetupStatusLabel;
    private JLabel managementElectionStatusLabel;
    private JPanel candidatesPanel;
    private Runnable resetVoterScreen = () -> {};

    public ElectionGUI() {
        super("VoteWise \u2013 Ashesi Election System");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        mainContentPanel = new JPanel(new BorderLayout());

        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(NAVY);
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setVisible(false);

        cardLayout = new CardLayout();
        screenPanel = new JPanel(cardLayout);
        screenPanel.add(createWelcomePanel(), "WELCOME");
        screenPanel.add(createAdminLoginPanel(), "ADMIN_LOGIN");
        screenPanel.add(createElectionSetupPanel(), "ELECTION_SETUP");

        mainContentPanel.add(sidebarPanel, BorderLayout.WEST);
        mainContentPanel.add(screenPanel, BorderLayout.CENTER);
        setContentPane(mainContentPanel);

        showScreen("WELCOME");
    }

    public ElectionGUI(Election election) {
        this();
        initializeElection(election);
    }

    private JPanel createWelcomePanel() {
        JPanel welcomePanel = new JPanel(new GridLayout(0, 1, 12, 12));
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(48, 80, 48, 80));

        JLabel heading = new JLabel("Welcome to VoteWise", JLabel.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        JLabel instructions = new JLabel(
            "Administrators set up elections. Voters can sign in to cast a ballot."
                + " Election data is kept only for this app session.",
            JLabel.CENTER
        );
        JButton adminLoginButton = new JButton("Administrator Login");
        JButton voterAccessButton = new JButton("Voter Access");
        accessStatusLabel = new JLabel(" ", JLabel.CENTER);

        adminLoginButton.addActionListener(event -> showScreen("ADMIN_LOGIN"));
        voterAccessButton.addActionListener(event -> {
            if (election == null) {
                accessStatusLabel.setText("An administrator must create an election first.");
                return;
            }
            accessMode = AccessMode.VOTER;
            updateSidebar();
            showScreen("VOTING");
        });

        welcomePanel.add(heading);
        welcomePanel.add(instructions);
        welcomePanel.add(adminLoginButton);
        welcomePanel.add(voterAccessButton);
        welcomePanel.add(accessStatusLabel);
        return welcomePanel;
    }

    private JPanel createAdminLoginPanel() {
        JPanel loginPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        loginPanel.setBorder(BorderFactory.createEmptyBorder(80, 300, 80, 300));

        JLabel heading = new JLabel("Administrator Login", JLabel.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        JTextField adminIdField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JButton loginButton = new JButton("Login");
        JButton backButton = new JButton("Back");
        adminLoginStatusLabel = new JLabel(
            "Temporary demo login; not suitable for production.", JLabel.CENTER
        );

        loginButton.addActionListener(event -> {
            String adminId = adminIdField.getText().trim();
            char[] passwordChars = passwordField.getPassword();
            boolean authenticated = DEMO_ADMIN_ID.equals(adminId)
                && DEMO_ADMIN_PASSWORD.equals(new String(passwordChars));
            java.util.Arrays.fill(passwordChars, '\0');
            passwordField.setText("");

            if (!authenticated) {
                adminLoginStatusLabel.setText("Invalid administrator ID or password.");
                return;
            }

            accessMode = AccessMode.ADMIN;
            if (election == null) {
                updateSidebar();
                showScreen("ELECTION_SETUP");
            } else {
                updateSidebar();
                showScreen("DASHBOARD");
            }
        });
        backButton.addActionListener(event -> showScreen("WELCOME"));

        loginPanel.add(heading);
        loginPanel.add(new JLabel("Administrator ID"));
        loginPanel.add(adminIdField);
        loginPanel.add(new JLabel("Password"));
        loginPanel.add(passwordField);
        loginPanel.add(loginButton);
        loginPanel.add(adminLoginStatusLabel);
        loginPanel.add(backButton);
        return loginPanel;
    }

    private JPanel createElectionSetupPanel() {
        JPanel setupPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        setupPanel.setBorder(BorderFactory.createEmptyBorder(80, 300, 80, 300));

        JLabel heading = new JLabel("Create Election", JLabel.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        JTextField titleField = new JTextField();
        JTextField positionField = new JTextField();
        JButton createButton = new JButton("Create Election");
        JButton signOutButton = new JButton("Sign Out");
        electionSetupStatusLabel = new JLabel("Enter the election title and position.", JLabel.CENTER);

        createButton.addActionListener(event -> {
            if (accessMode != AccessMode.ADMIN) {
                return;
            }
            String title = titleField.getText().trim();
            String position = positionField.getText().trim();
            if (title.isEmpty() || position.isEmpty()) {
                electionSetupStatusLabel.setText("Election title and position are required.");
                return;
            }

            initializeElection(new Election(title, position));
            updateSidebar();
            showScreen("DASHBOARD");
        });
        signOutButton.addActionListener(event -> leaveCurrentRole());

        setupPanel.add(heading);
        setupPanel.add(new JLabel("Election title"));
        setupPanel.add(titleField);
        setupPanel.add(new JLabel("Position"));
        setupPanel.add(positionField);
        setupPanel.add(createButton);
        setupPanel.add(electionSetupStatusLabel);
        setupPanel.add(signOutButton);
        return setupPanel;
    }

    private void initializeElection(Election election) {
        if (election == null) {
            throw new IllegalArgumentException("Election must not be null.");
        }
        if (this.election != null) {
            throw new IllegalStateException("An election has already been created.");
        }

        this.election = election;
        this.votingPortal = new VotingPortal(election);
        screenPanel.add(buildDashboard(), "DASHBOARD");
        candidatesPanel = createCandidatesPanel();
        screenPanel.add(candidatesPanel, "CANDIDATES");
        screenPanel.add(createVotingPanel(), "VOTING");
        screenPanel.add(createResultsPanel(), "RESULTS");
        screenPanel.add(createAdminManagementPanel(), "ADMIN_MANAGEMENT");
        screenPanel.revalidate();
    }

    private JPanel createAdminManagementPanel() {
        JPanel managementPanel = new JPanel(new BorderLayout(12, 12));
        managementPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Manage Election");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        managementElectionStatusLabel = new JLabel();
        JPanel header = new JPanel(new BorderLayout());
        header.add(heading, BorderLayout.NORTH);
        header.add(managementElectionStatusLabel, BorderLayout.SOUTH);
        managementPanel.add(header, BorderLayout.NORTH);

        JPanel registrationForms = new JPanel(new GridLayout(1, 2, 16, 0));
        JPanel candidateForm = new JPanel(new GridLayout(0, 2, 8, 8));
        candidateForm.setBorder(BorderFactory.createTitledBorder("Register Candidate"));
        JTextField candidateIdField = new JTextField();
        JTextField candidateNameField = new JTextField();
        JTextField manifestoField = new JTextField();
        JLabel candidateStatus = new JLabel(" ");
        JButton registerCandidateButton = new JButton("Register Candidate");
        candidateForm.add(new JLabel("Candidate ID"));
        candidateForm.add(candidateIdField);
        candidateForm.add(new JLabel("Name"));
        candidateForm.add(candidateNameField);
        candidateForm.add(new JLabel("Manifesto"));
        candidateForm.add(manifestoField);
        candidateForm.add(new JLabel());
        candidateForm.add(registerCandidateButton);
        candidateForm.add(new JLabel());
        candidateForm.add(candidateStatus);

        registerCandidateButton.addActionListener(event -> {
            if (accessMode != AccessMode.ADMIN) {
                return;
            }
            String id = candidateIdField.getText().trim();
            String name = candidateNameField.getText().trim();
            String manifesto = manifestoField.getText().trim();
            if (id.isEmpty() || name.isEmpty() || manifesto.isEmpty()) {
                candidateStatus.setText("Complete all candidate fields.");
                return;
            }

            Candidate candidate;
            try {
                candidate = new Candidate(id, name, election.getPosition(), manifesto);
            } catch (IllegalArgumentException exception) {
                candidateStatus.setText("Candidate could not be created: " + exception.getMessage());
                return;
            }

            if (election.getCandidates().contains(candidate)) {
                candidateStatus.setText("That candidate ID is already registered.");
                return;
            }

            election.registerCandidate(candidate);
            if (election.getCandidates().contains(candidate)) {
                candidateStatus.setText("Candidate registered.");
                candidateIdField.setText("");
                candidateNameField.setText("");
                manifestoField.setText("");
                refreshCandidatesPanel();
                refreshPreferenceSelectors();
                refreshDashboardStats();
                invalidatePublishedResults();
            } else {
                candidateStatus.setText("Candidate registration was rejected.");
            }
        });

        JPanel voterForm = new JPanel(new GridLayout(0, 2, 8, 8));
        voterForm.setBorder(BorderFactory.createTitledBorder("Register Voter"));
        JTextField voterIdField = new JTextField();
        JTextField voterNameField = new JTextField();
        JTextField voterEmailField = new JTextField();
        JPasswordField voterPasswordField = new JPasswordField();
        JLabel voterStatus = new JLabel(" ");
        JButton registerVoterButton = new JButton("Register Voter");
        voterForm.add(new JLabel("Voter ID"));
        voterForm.add(voterIdField);
        voterForm.add(new JLabel("Name"));
        voterForm.add(voterNameField);
        voterForm.add(new JLabel("Email"));
        voterForm.add(voterEmailField);
        voterForm.add(new JLabel("Password"));
        voterForm.add(voterPasswordField);
        voterForm.add(new JLabel());
        voterForm.add(registerVoterButton);
        voterForm.add(new JLabel());
        voterForm.add(voterStatus);

        registerVoterButton.addActionListener(event -> {
            if (accessMode != AccessMode.ADMIN) {
                return;
            }
            String id = voterIdField.getText().trim();
            String name = voterNameField.getText().trim();
            String email = voterEmailField.getText().trim();
            char[] passwordChars = voterPasswordField.getPassword();
            String password = new String(passwordChars);
            java.util.Arrays.fill(passwordChars, '\0');
            voterPasswordField.setText("");

            if (id.isEmpty() || name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                voterStatus.setText("Complete all voter fields.");
                return;
            }
            if (election.getVoter(id) != null) {
                voterStatus.setText("That voter ID is already registered.");
                return;
            }

            Voter voter;
            try {
                voter = new Voter(id, name, email, password);
            } catch (IllegalArgumentException exception) {
                voterStatus.setText("Voter could not be created: " + exception.getMessage());
                return;
            }

            election.registerVoter(voter);
            if (election.getVoter(id) != null) {
                voterStatus.setText("Voter registered.");
                voterIdField.setText("");
                voterNameField.setText("");
                voterEmailField.setText("");
            } else {
                voterStatus.setText("Voter registration was rejected.");
            }
        });

        registrationForms.add(candidateForm);
        registrationForms.add(voterForm);
        managementPanel.add(registrationForms, BorderLayout.CENTER);

        JPanel votingControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton openVotingButton = new JButton("Open Voting");
        JButton closeVotingButton = new JButton("Close Voting");
        votingControls.add(openVotingButton);
        votingControls.add(closeVotingButton);
        managementPanel.add(votingControls, BorderLayout.SOUTH);
        openVotingButton.addActionListener(event -> {
            if (accessMode != AccessMode.ADMIN) {
                return;
            }
            if (election.getCandidates().isEmpty()) {
                managementElectionStatusLabel.setText(
                    "Register at least one candidate before opening voting."
                );
                return;
            }
            election.openVoting();
            refreshManagementElectionStatus();
            refreshDashboardStats();
            invalidatePublishedResults();
            updateSidebar();
        });
        closeVotingButton.addActionListener(event -> {
            if (accessMode != AccessMode.ADMIN) {
                return;
            }
            election.closeVoting();
            refreshManagementElectionStatus();
            refreshDashboardStats();
            updateSidebar();
        });
        refreshManagementElectionStatus();
        return managementPanel;
    }

    private void refreshManagementElectionStatus() {
        if (managementElectionStatusLabel != null && election != null) {
            managementElectionStatusLabel.setText(
                election.getTitle() + " \u2014 " + election.getPosition()
                + " \u2014 Voting " + (election.isOpen() ? "open" : "closed")
            );
        }
    }

    private void refreshCandidatesPanel() {
        if (candidatesPanel == null) {
            return;
        }
        screenPanel.remove(candidatesPanel);
        candidatesPanel = createCandidatesPanel();
        screenPanel.add(candidatesPanel, "CANDIDATES");
        screenPanel.revalidate();
        screenPanel.repaint();
    }

    private void refreshPreferenceSelectors() {
        for (JComboBox<Candidate> selector : preferenceSelectors) {
            javax.swing.DefaultComboBoxModel<Candidate> model =
                new javax.swing.DefaultComboBoxModel<>();
            model.addElement(null);
            for (Candidate candidate : election.getCandidates()) {
                model.addElement(candidate);
            }
            selector.setModel(model);
        }
    }

    private void updateSidebar() {
        sidebarPanel.removeAll();
        if (accessMode == AccessMode.NONE || election == null) {
            sidebarPanel.setVisible(false);
            sidebarPanel.revalidate();
            sidebarPanel.repaint();
            return;
        }

        sidebarPanel.setVisible(true);
        JLabel roleLabel = new JLabel(
            accessMode == AccessMode.ADMIN ? "Administrator" : "Voter"
        );
        roleLabel.setForeground(Color.WHITE);
        roleLabel.setFont(roleLabel.getFont().deriveFont(Font.BOLD, 18f));
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarPanel.add(roleLabel);
        sidebarPanel.add(Box.createVerticalStrut(18));

        if (accessMode == AccessMode.ADMIN) {
            addNavigationButton(sidebarPanel, "Dashboard", "DASHBOARD");
            addNavigationButton(sidebarPanel, "Candidates", "CANDIDATES");
            addNavigationButton(sidebarPanel, "Manage Election", "ADMIN_MANAGEMENT");
            addNavigationButton(sidebarPanel, "Results", "RESULTS");
        } else {
            addNavigationButton(sidebarPanel, "Voting", "VOTING");
            if (!election.isOpen()) {
                addNavigationButton(sidebarPanel, "Results", "RESULTS");
            }
        }
        addNavigationButton(sidebarPanel, "Sign Out", "SIGN_OUT");
        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    private void leaveCurrentRole() {
        if (accessMode == AccessMode.VOTER) {
            resetVoterScreen.run();
        }
        accessMode = AccessMode.NONE;
        updateSidebar();
        showScreen("WELCOME");
    }

    private JPanel buildDashboard() {
        JPanel dashboard = new JPanel(new BorderLayout(16, 16));
        dashboard.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        dashboard.setBackground(LIGHT_BLUE);

        JPanel welcomeHeader = new JPanel();
        welcomeHeader.setLayout(new BoxLayout(welcomeHeader, BoxLayout.Y_AXIS));
        welcomeHeader.setBackground(NAVY);
        welcomeHeader.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel welcomeTitle = new JLabel("VoteWise");
        welcomeTitle.setFont(welcomeTitle.getFont().deriveFont(Font.BOLD, 28f));
        welcomeTitle.setForeground(Color.WHITE);
        JLabel welcomeMessage = new JLabel("Welcome to the Ashesi Election System.");
        welcomeMessage.setFont(welcomeMessage.getFont().deriveFont(15f));
        welcomeMessage.setForeground(Color.WHITE);
        JLabel electionTitle = new JLabel(election.getTitle());
        electionTitle.setFont(electionTitle.getFont().deriveFont(Font.BOLD, 20f));
        electionTitle.setForeground(Color.WHITE);
        JLabel electionPosition = new JLabel("Position: " + election.getPosition());
        electionPosition.setForeground(Color.WHITE);
        welcomeHeader.add(welcomeTitle);
        welcomeHeader.add(Box.createVerticalStrut(6));
        welcomeHeader.add(welcomeMessage);
        welcomeHeader.add(Box.createVerticalStrut(12));
        welcomeHeader.add(electionTitle);
        welcomeHeader.add(electionPosition);

        JPanel informationCards = new JPanel(new GridLayout(1, 3, 12, 12));
        informationCards.setOpaque(false);
        informationCards.setPreferredSize(new Dimension(0, 160));

        JPanel statusCard = createDashboardCard("Election Status");
        dashboardStatusValue = new JLabel();
        dashboardStatusValue.setFont(dashboardStatusValue.getFont().deriveFont(Font.BOLD, 26f));
        dashboardStatusValue.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusCard.add(dashboardStatusValue);
        informationCards.add(statusCard);

        JPanel candidateCard = createDashboardCard("Registered Candidates");
        dashboardCandidateCount = new JLabel();
        dashboardCandidateCount.setFont(
            dashboardCandidateCount.getFont().deriveFont(Font.BOLD, 32f)
        );
        dashboardCandidateCount.setForeground(NAVY);
        dashboardCandidateCount.setAlignmentX(Component.CENTER_ALIGNMENT);
        candidateCard.add(dashboardCandidateCount);
        JLabel candidateCaption = new JLabel("candidates");
        candidateCaption.setAlignmentX(Component.CENTER_ALIGNMENT);
        candidateCard.add(candidateCaption);
        informationCards.add(candidateCard);

        JPanel votesCard = createDashboardCard("Votes Cast");
        dashboardVoteCount = new JLabel();
        dashboardVoteCount.setFont(dashboardVoteCount.getFont().deriveFont(Font.BOLD, 32f));
        dashboardVoteCount.setForeground(NAVY);
        dashboardVoteCount.setAlignmentX(Component.CENTER_ALIGNMENT);
        votesCard.add(dashboardVoteCount);
        JLabel voteCaption = new JLabel("votes recorded");
        voteCaption.setAlignmentX(Component.CENTER_ALIGNMENT);
        votesCard.add(voteCaption);
        informationCards.add(votesCard);

        refreshDashboardStats();
        JPanel summary = new JPanel(new BorderLayout(0, 16));
        summary.setOpaque(false);
        summary.add(welcomeHeader, BorderLayout.NORTH);
        summary.add(informationCards, BorderLayout.CENTER);
        dashboard.add(summary, BorderLayout.NORTH);
        return dashboard;
    }

    private void refreshDashboardStats() {
        boolean votingOpen = election.isOpen();
        dashboardStatusValue.setText(votingOpen ? "Open" : "Closed");
        dashboardStatusValue.setForeground(votingOpen ? ACCENT : NAVY);
        dashboardCandidateCount.setText(Integer.toString(election.getCandidates().size()));
        dashboardVoteCount.setText(Integer.toString(election.getBallots().size()));
    }

    private JPanel createDashboardCard(String title) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xD5, 0xE2, 0xEF), 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
        heading.setForeground(NAVY);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(8));
        return card;
    }

    private JPanel createCandidatesPanel() {
        JPanel candidatesPanel = new JPanel(new BorderLayout(10, 10));
        JLabel heading = new JLabel("Registered Candidates");
        heading.setFont(heading.getFont().deriveFont(24f));
        candidatesPanel.add(heading, BorderLayout.NORTH);

        JPanel candidateEntries = new JPanel();
        candidateEntries.setLayout(new BoxLayout(candidateEntries, BoxLayout.Y_AXIS));

        List<Candidate> candidates = election.getCandidates();
        if (candidates.isEmpty()) {
            candidateEntries.add(new JLabel("No candidates registered."));
        } else {
            for (Candidate candidate : candidates) {
                JPanel candidateEntry = new JPanel();
                candidateEntry.setLayout(new BoxLayout(candidateEntry, BoxLayout.Y_AXIS));
                candidateEntry.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEtchedBorder(),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
                ));
                candidateEntry.add(new JLabel("Name: " + candidate.getName()));
                candidateEntry.add(new JLabel("Candidate ID: " + candidate.getCandidateId()));
                candidateEntry.add(new JLabel("Position: " + candidate.getPosition()));
                candidateEntry.add(new JLabel("Manifesto: " + candidate.getManifesto()));

                candidateEntries.add(candidateEntry);
                candidateEntries.add(Box.createVerticalStrut(8));
            }
        }

        candidatesPanel.add(new JScrollPane(candidateEntries), BorderLayout.CENTER);
        return candidatesPanel;
    }

    private JPanel createVotingPanel() {
        JPanel votingPanel = new JPanel(new BorderLayout(10, 10));
        votingPanel.setBackground(LIGHT_BLUE);
        votingPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel heading = new JLabel("Cast Your Vote");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 26f));
        heading.setForeground(NAVY);
        JLabel subtitle = new JLabel(
            "Choose your preferences carefully. You can vote only once."
        );
        subtitle.setForeground(NAVY);
        header.add(heading);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        votingPanel.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        content.setOpaque(false);

        JPanel loginPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        loginPanel.setPreferredSize(new Dimension(420, 270));
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xD5, 0xE2, 0xEF), 1),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        JLabel loginHeading = new JLabel("Voter Login");
        loginHeading.setFont(loginHeading.getFont().deriveFont(Font.BOLD, 20f));
        loginHeading.setForeground(NAVY);
        JTextField voterIdField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(ACCENT);
        loginButton.setForeground(Color.WHITE);
        loginButton.setOpaque(true);
        loginButton.setFocusPainted(false);

        loginPanel.add(loginHeading);
        loginPanel.add(new JLabel("Voter ID"));
        loginPanel.add(voterIdField);
        loginPanel.add(new JLabel("Password"));
        loginPanel.add(passwordField);
        loginPanel.add(loginButton);

        JPanel ballotPanel = new JPanel(new BorderLayout(12, 16));
        ballotPanel.setPreferredSize(new Dimension(760, 300));
        ballotPanel.setBackground(Color.WHITE);
        ballotPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xD5, 0xE2, 0xEF), 1),
            BorderFactory.createEmptyBorder(18, 20, 16, 20)
        ));
        ballotPanel.setVisible(false);

        JLabel instructions = new JLabel(
            "Rank your choices in order. The first preference is required; lower choices are optional."
        );
        instructions.setForeground(NAVY);
        JComboBox<Candidate> candidateSelector =
            createPreferenceSelector("Select first preference");
        JComboBox<Candidate> secondPreferenceSelector =
            createPreferenceSelector("Leave second preference blank");
        JComboBox<Candidate> thirdPreferenceSelector =
            createPreferenceSelector("Leave third preference blank");
        JButton submitButton = new JButton("Submit Vote");
        JButton logoutButton = new JButton("Logout");
        submitButton.setBackground(ACCENT);
        submitButton.setForeground(Color.WHITE);
        submitButton.setOpaque(true);
        submitButton.setFocusPainted(false);
        submitButton.setEnabled(false);

        JPanel preferencesPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        preferencesPanel.setOpaque(false);
        preferencesPanel.add(createPreferenceCard("1st preference", candidateSelector));
        preferencesPanel.add(createPreferenceCard("2nd preference", secondPreferenceSelector));
        preferencesPanel.add(createPreferenceCard("3rd preference", thirdPreferenceSelector));

        JPanel ballotActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ballotActions.setOpaque(false);
        ballotActions.add(logoutButton);
        ballotActions.add(submitButton);
        ballotPanel.add(instructions, BorderLayout.NORTH);
        ballotPanel.add(preferencesPanel, BorderLayout.CENTER);
        ballotPanel.add(ballotActions, BorderLayout.SOUTH);

        JLabel statusLabel = new JLabel("Log in with your voter credentials to continue.");
        statusLabel.setForeground(NAVY);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 4, 0, 4));

        resetVoterScreen = () -> {
            votingPortal.logout();
            for (JComboBox<Candidate> selector : preferenceSelectors) {
                selector.setSelectedIndex(0);
                selector.setEnabled(true);
            }
            submitButton.setText("Submit Vote");
            submitButton.setEnabled(false);
            voterIdField.setText("");
            passwordField.setText("");
            ballotPanel.setVisible(false);
            loginPanel.setVisible(true);
            statusLabel.setText("Log in with your voter credentials to continue.");
            content.revalidate();
            content.repaint();
        };

        loginButton.addActionListener(event -> {
            String voterId = voterIdField.getText().trim();
            char[] passwordChars = passwordField.getPassword();
            boolean loginSuccessful = votingPortal.login(voterId, new String(passwordChars));
            java.util.Arrays.fill(passwordChars, '\0');
            passwordField.setText("");

            if (loginSuccessful) {
                for (JComboBox<Candidate> selector : preferenceSelectors) {
                    selector.setSelectedIndex(0);
                    selector.setEnabled(true);
                }
                submitButton.setText("Submit Vote");
                if (election.hasVoted(voterId)) {
                    loginPanel.setVisible(false);
                    ballotPanel.setVisible(true);
                    submitButton.setEnabled(false);
                    submitButton.setText("Vote Already Submitted");
                    for (JComboBox<Candidate> selector : preferenceSelectors) {
                        selector.setEnabled(false);
                    }
                    statusLabel.setText(election.isOpen()
                        ? "Your vote is recorded. Results will be available after voting closes."
                        : "Your vote is recorded. Select Results to view the outcome.");
                    content.revalidate();
                    content.repaint();
                    return;
                }

                loginPanel.setVisible(false);
                ballotPanel.setVisible(true);
                submitButton.setEnabled(election.isOpen());
                statusLabel.setText(election.isOpen()
                    ? "Login successful. Select a candidate."
                    : "Login successful, but voting is closed.");
                content.revalidate();
                content.repaint();
            } else {
                statusLabel.setText("Login failed. Check your voter ID and password.");
            }
        });

        submitButton.addActionListener(event -> {
            if (!election.isOpen()) {
                submitButton.setEnabled(false);
                statusLabel.setText("Voting is closed. Your vote was not submitted.");
                return;
            }

            Candidate firstPreference = (Candidate) candidateSelector.getSelectedItem();
            Candidate secondPreference = (Candidate) secondPreferenceSelector.getSelectedItem();
            Candidate thirdPreference = (Candidate) thirdPreferenceSelector.getSelectedItem();

            if (firstPreference == null) {
                statusLabel.setText("Select a registered candidate before submitting.");
                return;
            }

            if (thirdPreference != null && secondPreference == null) {
                statusLabel.setText("Select a second preference before the third preference.");
                return;
            }

            List<Candidate> selectedCandidates = new ArrayList<>();
            Candidate[] preferences = {
                firstPreference, secondPreference, thirdPreference
            };
            for (Candidate preference : preferences) {
                if (preference == null) {
                    continue;
                }
                if (selectedCandidates.contains(preference)) {
                    statusLabel.setText("A candidate cannot appear more than once.");
                    return;
                }
                selectedCandidates.add(preference);
            }

            Ballot ballot = new Ballot(UUID.randomUUID().toString(), selectedCandidates);
            if (votingPortal.castVote(ballot)) {
                statusLabel.setText("Your vote was recorded successfully.");
                submitButton.setEnabled(false);
                submitButton.setText("Vote Submitted");
                for (JComboBox<Candidate> selector : preferenceSelectors) {
                    selector.setEnabled(false);
                }
                invalidatePublishedResults();
            } else {
                statusLabel.setText(
                    "Vote not accepted. The election may be closed or a vote may already be recorded."
                );
            }
        });

        logoutButton.addActionListener(event -> {
            resetVoterScreen.run();
        });

        content.add(loginPanel);
        content.add(ballotPanel);
        votingPanel.add(content, BorderLayout.CENTER);
        votingPanel.add(statusLabel, BorderLayout.SOUTH);
        return votingPanel;
    }

    private JComboBox<Candidate> createPreferenceSelector(String emptyOptionLabel) {
        List<Candidate> candidates = election.getCandidates();
        Candidate[] options = new Candidate[candidates.size() + 1];
        for (int i = 0; i < candidates.size(); i++) {
            options[i + 1] = candidates.get(i);
        }

        JComboBox<Candidate> selector = new JComboBox<>(options);
        selector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    javax.swing.JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus
                );
                if (value == null) {
                    setText(emptyOptionLabel);
                }
                return this;
            }
        });
        preferenceSelectors.add(selector);
        return selector;
    }

    private JPanel createPreferenceCard(String title, JComboBox<Candidate> selector) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(LIGHT_BLUE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xD5, 0xE2, 0xEF), 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        label.setForeground(NAVY);
        card.add(label, BorderLayout.NORTH);
        card.add(selector, BorderLayout.CENTER);
        return card;
    }

    private JPanel createResultsPanel() {
        resultsContentPanel = new JPanel(new CardLayout());
        resultsCardLayout = (CardLayout) resultsContentPanel.getLayout();

        JPanel adminResultsPanel = new JPanel(new BorderLayout(10, 10));
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Election Results");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        headerPanel.add(heading);
        headerPanel.add(new JLabel(
            "Choose a method when calculating: FPTP counts first choices; Ranked Choice uses preferences."
        ));

        CountingMethod[] methods = {
            new FirstPastThePost(),
            new RankedChoice()
        };
        JComboBox<CountingMethod> methodSelector = new JComboBox<>(methods);
        methodSelector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    javax.swing.JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus
                );
                if (value instanceof CountingMethod) {
                    setText(((CountingMethod) value).getName());
                }
                return this;
            }
        });

        JButton calculateButton = new JButton("Calculate Results");
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Counting method:"));
        controls.add(methodSelector);
        controls.add(calculateButton);
        headerPanel.add(controls);
        adminResultsPanel.add(headerPanel, BorderLayout.NORTH);

        DefaultTableModel tableModel = new DefaultTableModel(
                new Object[] {"Candidate", "Votes"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable resultsTable = new JTable(tableModel);
        adminResultsPanel.add(new JScrollPane(resultsTable), BorderLayout.CENTER);

        JLabel adminWinnerLabel = createWinnerLabel("Calculate results to see the winner.");
        adminResultsPanel.add(adminWinnerLabel, BorderLayout.SOUTH);

        calculateButton.addActionListener(event -> {
            tableModel.setRowCount(0);
            CountingMethod method = (CountingMethod) methodSelector.getSelectedItem();
            List<Candidate> candidates = election.getCandidates();
            if (candidates.isEmpty()) {
                adminWinnerLabel.setText("No candidates are registered.");
                publishWinner("No candidates are registered.");
                return;
            }

            Tally tally = new Tally(election, method);
            Map<Candidate, Integer> voteCounts = tally.countVotes();
            for (Candidate candidate : candidates) {
                Integer votes = voteCounts.get(candidate);
                if (votes != null) {
                    tableModel.addRow(new Object[] {candidate.getName(), votes});
                } else if (method instanceof RankedChoice) {
                    tableModel.addRow(new Object[] {
                        candidate.getName(), "Eliminated before final round"
                    });
                } else {
                    tableModel.addRow(new Object[] {candidate.getName(), "No count available"});
                }
            }

            if (election.getBallots().isEmpty()) {
                adminWinnerLabel.setText("No votes have been cast; there is no winner to display.");
                publishWinner("No votes have been cast; there is no winner to display.");
                return;
            }

            Candidate winner = tally.getWinner();
            String winnerText = winner == null
                ? "There is no unique winner (tie)."
                : "Winner: " + winner.getName();
            adminWinnerLabel.setText(winnerText);
            publishWinner(winnerText);
        });

        JPanel voterResultsPanel = new JPanel(new BorderLayout(12, 12));
        voterResultsPanel.setBackground(LIGHT_BLUE);
        voterResultsPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        JLabel voterHeading = new JLabel("Election Winner", JLabel.CENTER);
        voterHeading.setFont(voterHeading.getFont().deriveFont(Font.BOLD, 28f));
        voterHeading.setForeground(NAVY);
        voterWinnerLabel = createWinnerLabel(publishedWinnerText);
        voterResultsPanel.add(voterHeading, BorderLayout.NORTH);
        voterResultsPanel.add(voterWinnerLabel, BorderLayout.CENTER);

        resultsContentPanel.add(adminResultsPanel, "ADMIN_RESULTS");
        resultsContentPanel.add(voterResultsPanel, "VOTER_RESULTS");
        resultsCardLayout.show(resultsContentPanel, "ADMIN_RESULTS");
        return resultsContentPanel;
    }

    private JLabel createWinnerLabel(String initialText) {
        JLabel label = new JLabel(initialText, JLabel.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        label.setForeground(NAVY);
        label.setOpaque(true);
        label.setBackground(LIGHT_BLUE);
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xD5, 0xE2, 0xEF), 1),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return label;
    }

    private void publishWinner(String winnerText) {
        publishedWinnerText = winnerText;
        refreshVoterWinner();
    }

    private void invalidatePublishedResults() {
        publishedWinnerText = "The administrator has not calculated results yet.";
        refreshVoterWinner();
    }

    private void refreshVoterWinner() {
        if (voterWinnerLabel != null) {
            voterWinnerLabel.setText(publishedWinnerText);
        }
    }

    private void addNavigationButton(JPanel sidebar, String buttonLabel, String cardName) {
        JButton button = new JButton(buttonLabel);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.setForeground(NAVY);
        button.setBackground(LIGHT_BLUE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        button.setPreferredSize(new Dimension(196, 44));
        button.setMaximumSize(new Dimension(196, 44));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(event -> showScreen(cardName));
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(10));
    }

    private void showScreen(String screenName) {
        if ("SIGN_OUT".equals(screenName)) {
            leaveCurrentRole();
            return;
        }
        if (accessMode == AccessMode.NONE
                && !"WELCOME".equals(screenName)
                && !"ADMIN_LOGIN".equals(screenName)) {
            return;
        }
        if (accessMode == AccessMode.ADMIN) {
            if (election == null && !"ELECTION_SETUP".equals(screenName)
                    && !"WELCOME".equals(screenName)) {
                return;
            }
            if (election != null && !("DASHBOARD".equals(screenName)
                    || "CANDIDATES".equals(screenName)
                    || "ADMIN_MANAGEMENT".equals(screenName)
                    || "RESULTS".equals(screenName)
                    || "WELCOME".equals(screenName))) {
                return;
            }
        }
        if (accessMode == AccessMode.VOTER) {
            if (!("VOTING".equals(screenName) || "RESULTS".equals(screenName)
                    || "WELCOME".equals(screenName))) {
                return;
            }
            if ("RESULTS".equals(screenName) && election.isOpen()) {
                return;
            }
        }
        if ("DASHBOARD".equals(screenName)) {
            refreshDashboardStats();
        }
        if ("ADMIN_MANAGEMENT".equals(screenName)) {
            refreshManagementElectionStatus();
        }
        if ("RESULTS".equals(screenName)) {
            if (accessMode == AccessMode.ADMIN) {
                resultsCardLayout.show(resultsContentPanel, "ADMIN_RESULTS");
            } else {
                refreshVoterWinner();
                resultsCardLayout.show(resultsContentPanel, "VOTER_RESULTS");
            }
        }
        cardLayout.show(screenPanel, screenName);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ElectionGUI().setVisible(true);
        });
    }
}

