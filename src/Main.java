import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BasicStroke;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main extends JFrame implements java.awt.event.MouseListener, java.awt.event.ComponentListener {
    private static final double WINDOW_ASPECT_RATIO = 9.0 / 16.0;
    private static final int BASE_WIDTH = 576;
    private static final int BASE_HEIGHT = 1024;
    private static final int PIECE_COUNT = 4;
    private static final int BOARD_BASE_SIZE = 410;
    private static final int SPECIAL_BACK_DO_YUT_INDEX = 0;

    private static final int GIRL = 0;
    private static final int BOY = 1;

    private static final int BASIC = 0;
    private static final int HAPPY = 1;
    private static final int SAD = 2;

    private static final int ROUTE_HOME = -1;
    private static final int ROUTE_OUTER = 0;
    private static final int ROUTE_FROM_BL = 2;
    private static final int ROUTE_FROM_TL = 3;
    private static final int ROUTE_FROM_TR = 4;
    private static final int FINISHED_INDEX = -2;

    private static final int CENTER_NODE = 24;
    private static final int TL_DIAGONAL_1 = 25;
    private static final int TL_DIAGONAL_2 = 26;
    private static final int TR_DIAGONAL_1 = 27;
    private static final int TR_DIAGONAL_2 = 28;
    private static final int BL_DIAGONAL_1 = 29;
    private static final int BL_DIAGONAL_2 = 30;
    private static final int BR_DIAGONAL_1 = 31;
    private static final int BR_DIAGONAL_2 = 32;

    private static final String[] CHARACTER_KEYS = {"girl", "boy"};
    private static final String[] CHARACTER_NAMES = {"소녀", "소년"};
    private static final String[] MOOD_SUFFIXES = {"basics", "happy", "sad"};

    private static final int RESULT_NONE = 0;
    private static final int RESULT_DO = 1;
    private static final int RESULT_GAE = 2;
    private static final int RESULT_GEOL = 3;
    private static final int RESULT_YUT = 4;
    private static final int RESULT_MO = 5;
    private static final int RESULT_BACK_DO = 6;
    private static final int RESULT_NAK = 7;

    private static final String[] RESULT_NAMES = {"", "도", "개", "걸", "윷", "모", "빽도", "낙"};

    private static final Point[] OUTER_NODES = {
            new Point(408, 408),
            new Point(338, 408),
            new Point(269, 408),
            new Point(199, 408),
            new Point(130, 408),
            new Point(60, 408),
            new Point(60, 338),
            new Point(60, 269),
            new Point(60, 199),
            new Point(60, 130),
            new Point(60, 60),
            new Point(130, 60),
            new Point(199, 60),
            new Point(269, 60),
            new Point(338, 60),
            new Point(408, 60),
            new Point(408, 130),
            new Point(408, 199),
            new Point(408, 269),
            new Point(408, 338)
    };
    private static final Point CENTER = new Point(234, 234);
    private static final Point[] DIAGONAL_FROM_TOP_LEFT = {
            new Point(118, 118),
            new Point(176, 176)
    };
    private static final Point[] DIAGONAL_FROM_TOP_RIGHT = {
            new Point(350, 118),
            new Point(292, 176)
    };
    private static final Point[] DIAGONAL_FROM_BOTTOM_LEFT = {
            new Point(118, 350),
            new Point(176, 292)
    };
    private static final Point[] DIAGONAL_FROM_BOTTOM_RIGHT = {
            new Point(350, 350),
            new Point(292, 292)
    };

    private static final int[] OUTER_ROUTE = {
            0, 19, 18, 17, 16, 15, 14, 13, 12, 11,
            10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0
    };
    private static final int[] ROUTE_BR = {
            0, BR_DIAGONAL_1, BR_DIAGONAL_2, CENTER_NODE, TL_DIAGONAL_2, TL_DIAGONAL_1,
            10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0
    };
    private static final int[] ROUTE_BL = {
            5, BL_DIAGONAL_1, BL_DIAGONAL_2, CENTER_NODE, TR_DIAGONAL_2, TR_DIAGONAL_1,
            15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0
    };
    private static final int[] ROUTE_TL = {
            10, TL_DIAGONAL_1, TL_DIAGONAL_2, CENTER_NODE, BR_DIAGONAL_2, BR_DIAGONAL_1,
            0
    };
    private static final int[] ROUTE_TR = {
            15, TR_DIAGONAL_1, TR_DIAGONAL_2, CENTER_NODE, BL_DIAGONAL_2, BL_DIAGONAL_1,
            5, 4, 3, 2, 1, 0
    };
    private static final int[][] ROUTES = {
            OUTER_ROUTE, ROUTE_BR, ROUTE_BL, ROUTE_TL, ROUTE_TR
    };

    private static final int BOARD_PADDING = 40;
    private static final int PIECE_SLOT_GAP = 80;
    private static final int BOARD_TOP_SLOT_SPACE = 112;
    private static final int BOARD_BOTTOM_SLOT_SPACE = 126;
    private static final int PIECE_SLOT_CLEARANCE = 18;
    private static final int YUT_ANIMATION_FRAMES = 10;
    private static final int YUT_ANIMATION_DELAY_MS = 90;
    private static final int MOVE_STEP_DELAY_MS = 240;
    private static final int TURN_FINISH_DELAY_MS = 700;
    private static final String DEFAULT_PLAYER_NAME = "플레이어";
    private static final String PROFILE_FILE = "player_profile.properties";
    private static final int SCREEN_MENU = 0;
    private static final int SCREEN_GAME = 1;
    private static final int SCREEN_RANKING = 2;
    private static final int SCREEN_PROFILE = 3;

    private static final Color APP_BG_TOP = new Color(255, 248, 240);
    private static final Color APP_BG_BOTTOM = new Color(241, 228, 208);
    private static final Color GAME_BG_TOP = new Color(246, 217, 167);
    private static final Color GAME_BG_BOTTOM = new Color(202, 138, 84);

    private static final Color CARD_BG = new Color(255, 252, 248);
    private static final Color CARD_BORDER = new Color(231, 214, 194);
    private static final Color CARD_SHADOW = new Color(0, 0, 0, 18);

    private static final Color PRIMARY = new Color(188, 122, 74);

    private static final Color TEXT_MAIN = new Color(59, 40, 27);
    private static final Color TEXT_SUB = new Color(126, 98, 75);

    private static final Color ACCENT_GIRL = new Color(187, 66, 66);
    private static final Color ACCENT_BOY = new Color(66, 120, 185);

    private static final int APP_RADIUS = 32;
    private static final int CARD_RADIUS = 30;
    private static final int BUTTON_RADIUS = 22;

    private final Random random = new Random();
    private final Map<String, Image> imageCache = new LinkedHashMap<>();

    private final Point[] playerPieces = createPieces();
    private final Point[] aiPieces = createPieces();

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String DEFAULT_GEMINI_MODEL = "gemini-2.0-flash-lite";
    private static final String LOCAL_AI_PROPERTIES_FILE = "local_ai.properties";

    private final HttpClient aiHttpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final JPanel root = new JPanel(null);
    private final JLabel titleLabel = new JLabel("윷놀이", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("캐릭터를 선택하세요.", SwingConstants.CENTER);
    private final JLabel throwLabel = new JLabel("최근 결과: 없음", SwingConstants.CENTER);
    private final JLabel panelTitleLabel = new JLabel("", SwingConstants.CENTER);

    private final JButton girlButton = new JButton();
    private final JButton boyButton = new JButton();
    private final JButton throwButton = new AppButton("윷 던지기", PRIMARY, Color.WHITE);
    private final JButton resetButton = new AppButton("다시 시작", new Color(236, 226, 214), TEXT_MAIN);
    private final JButton gameMenuButton = new AppMenuButton("메인", PRIMARY, Color.WHITE);
    
    private final JButton startGameButton = new AppMenuButton("게임 시작", PRIMARY, Color.WHITE);
    private final JButton rankingButton = new AppMenuButton("랭킹", Color.WHITE, TEXT_MAIN);
    private final JButton profileButton = new AppMenuButton("내 정보", Color.WHITE, TEXT_MAIN);
    
    private final JButton backButton = new AppButton("뒤로", new Color(236, 226, 214), TEXT_MAIN);
    private final JButton editNameButton = new AppButton("이름 수정", PRIMARY, Color.WHITE);

    private final JEditorPane rankingArea = new JEditorPane();
    private final JEditorPane profileArea = new JEditorPane();
    private final JScrollPane rankingScroll = new JScrollPane(rankingArea);
    private final JScrollPane profileScroll = new JScrollPane(profileArea);

    private final JComponent boardView = new JPanel(null) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            paintBoard(g2);
            g2.dispose();
        }
    };
    private final JComponent yutView = new JPanel(null) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            paintYut(g2);
            g2.dispose();
        }
    };

    private int playerCharacter = -1;
    private int aiCharacter = -1;
    private int playerMood = BASIC;
    private int aiMood = BASIC;
    private int lastResult;
    private int[] currentYutPattern = new int[4];
    private int[] resolvedYutPattern = new int[4];
    private boolean movementActive;
    private boolean movementPlayerSide;
    private int movementCharacter;
    private int movementMood;
    private List<Integer> movementGroup = new ArrayList<>();
    private int movementCount;
    private Point movementCurrentPoint;

    private boolean awaitingSelection = true;
    private boolean playerTurn = true;
    private boolean busy;
    private boolean gameOver;
    private boolean adjustingAspectRatio;
    private boolean yutAnimating;
    private Dimension lastFrameSize;
    private int pendingSelectionResult = RESULT_NONE;
    private List<Integer> pendingSelectablePieces = new ArrayList<>();
    private final Map<Integer, List<Integer>> pendingSelectableResults = new LinkedHashMap<>();
    private final List<PendingMoveChoice> pendingMoveChoices = new ArrayList<>();
    private int pendingSelectedPieceIndex = -1;
    private final List<Integer> pendingTurnResults = new ArrayList<>();
    private int throwsRemaining = 1;
    private int currentScreen = SCREEN_MENU;
    private String playerName = DEFAULT_PLAYER_NAME;
    private int playerWins;
    private int playerLosses;
    private int playerTotalScore;
    private int playerBestWinStreak;
    private int playerCurrentWinStreak;
    private String recentMatchResults = "";
    private String geminiApiKey;
    private String geminiModel = DEFAULT_GEMINI_MODEL;
    private boolean aiFallbackNoticeShown;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new Main().setVisible(true);
        });
    }

    public Main() {
        setTitle("윷놀이 대 상대");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color topColor = currentScreen == SCREEN_GAME ? GAME_BG_TOP : APP_BG_TOP;
                Color bottomColor = currentScreen == SCREEN_GAME ? GAME_BG_BOTTOM : APP_BG_BOTTOM;
                GradientPaint gradient = new GradientPaint(
                        0, 0, topColor,
                        0, getHeight(), bottomColor
                );
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), APP_RADIUS, APP_RADIUS);

                g2.setColor(new Color(255, 255, 255, 120));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, APP_RADIUS, APP_RADIUS);

                g2.setColor(new Color(255, 255, 255, 70));
                g2.fillRoundRect(16, 16, Math.max(0, getWidth() - 32), Math.max(0, getHeight() - 32), 28, 28);

                g2.dispose();
            }
        };

        setContentPane(content);
        content.setOpaque(false);

        root.setOpaque(false);
        boardView.setOpaque(false);
        yutView.setOpaque(false);
        content.add(root, BorderLayout.CENTER);

        configureFonts();
        configureTitleImage();
        configureInfoLabel(statusLabel, true);
        configureInfoLabel(throwLabel, false);
        configureChoiceButton(girlButton, GIRL);
        configureChoiceButton(boyButton, BOY);
        
        configureActionButton(throwButton);
        configureActionButton(resetButton);
        configureActionButton(backButton);
        configureActionButton(editNameButton);
        
        configurePanelArea(rankingArea);
        configurePanelArea(profileArea);

        rankingScroll.setOpaque(false);
        rankingScroll.getViewport().setOpaque(false);
        rankingScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        rankingScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rankingScroll.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder()
        ));
        profileScroll.setOpaque(false);
        profileScroll.getViewport().setOpaque(false);
        profileScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        profileScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        profileScroll.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder()
        ));

        girlButton.addActionListener(e -> chooseCharacter(GIRL));
        boyButton.addActionListener(e -> chooseCharacter(BOY));
        throwButton.addActionListener(e -> handlePlayerThrow());
        resetButton.addActionListener(e -> resetGame());
        startGameButton.addActionListener(e -> startNewGame());
        rankingButton.addActionListener(e -> showRankingScreen());
        profileButton.addActionListener(e -> showProfileScreen());
        backButton.addActionListener(e -> showMenuScreen());
        gameMenuButton.addActionListener(e -> showMenuScreen());
        editNameButton.addActionListener(e -> editPlayerName());
        boardView.addMouseListener(this);

        root.add(titleLabel);
        root.add(statusLabel);
        root.add(panelTitleLabel);
        root.add(throwLabel);
        root.add(girlButton);
        root.add(boyButton);
        root.add(startGameButton);
        root.add(rankingButton);
        root.add(profileButton);
        root.add(backButton);
        root.add(gameMenuButton);
        root.add(editNameButton);
        root.add(rankingScroll);
        root.add(profileScroll);
        root.add(boardView);
        root.add(yutView);
        root.add(throwButton);
        root.add(resetButton);
        bringTextLayersToFront();

        setPreferredSize(new Dimension(BASE_WIDTH, BASE_HEIGHT));
        pack();
        setMinimumSize(new Dimension(450, 800));
        setLocationRelativeTo(null);
        lastFrameSize = getSize();

        addComponentListener(this);

        loadProfile();
        loadLocalAiConfig();
        showMenuScreen();
        layoutScaled();
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getSource() == boardView) {
            handleBoardClick(e);
        }
    }

    @Override
    public void componentResized(java.awt.event.ComponentEvent e) {
        enforceAspectRatio();
        layoutScaled();
        lastFrameSize = getSize();
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void componentMoved(java.awt.event.ComponentEvent e) {
    }

    @Override
    public void componentShown(java.awt.event.ComponentEvent e) {
    }

    @Override
    public void componentHidden(java.awt.event.ComponentEvent e) {
    }

    private void configureFonts() {
        titleLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 30));
        titleLabel.setForeground(TEXT_MAIN);

        statusLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 16));
        statusLabel.setForeground(TEXT_MAIN);

        throwLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 14));
        throwLabel.setForeground(TEXT_SUB);

        panelTitleLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 24));
        panelTitleLabel.setForeground(TEXT_MAIN);
    }

    private void configureInfoLabel(JLabel label, boolean strong) {
        label.setOpaque(true);
        label.setBackground(strong ? new Color(255, 252, 247) : new Color(250, 244, 236));
        label.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(232, 216, 196), 1, true),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        label.setForeground(strong ? TEXT_MAIN : TEXT_SUB);
    }

    private void bringTextLayersToFront() {
        root.setComponentZOrder(panelTitleLabel, 0);
        root.setComponentZOrder(titleLabel, 1);
        root.setComponentZOrder(statusLabel, 2);
        root.setComponentZOrder(throwLabel, 3);
    }

    private void configureTitleImage() {
        titleLabel.setVerticalAlignment(SwingConstants.CENTER);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        setMainTitleImage(false);
    }

    private void setMainTitleImage(boolean compact) {
        titleLabel.setText("");
        titleLabel.setIcon(loadImageIcon("images/yutnori.png", compact ? 360 : 560, compact ? 150 : 280));
        if (titleLabel.getIcon() == null) {
            titleLabel.setText("윷놀이");
        }
    }

    private void setPanelHeaderImage(String fileName, String fallbackText) {
        panelTitleLabel.setText("");
        panelTitleLabel.setIcon(loadImageIcon("images/" + fileName, 560, 240));
        if (panelTitleLabel.getIcon() == null) {
            panelTitleLabel.setText(fallbackText);
        }
    }

    private ImageIcon loadImageIcon(String path, int maxWidth, int maxHeight) {
        try {
            BufferedImage image = ImageIO.read(new File(path));
            if (image == null) {
                return null;
            }
            return new ImageIcon(scalePreserving(image, maxWidth, maxHeight));
        } catch (IOException ignored) {
            return null;
        }
    }

    private void configureChoiceButton(JButton button, int character) {
        button.setFocusPainted(false);
        button.setFont(new Font("Malgun Gothic", Font.BOLD, 13));
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setIconTextGap(4);
        button.setText(CHARACTER_NAMES[character]);
        button.setForeground(TEXT_MAIN);
        button.setToolTipText(CHARACTER_NAMES[character]);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        updateChoiceButtonIcon(button, character, 1.0);

        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                AbstractButton b = (AbstractButton) c;

                g2.setColor(new Color(0, 0, 0, 16));
                g2.fillRoundRect(4, 8, c.getWidth() - 8, c.getHeight() - 10, 24, 24);

                g2.setColor(b.getModel().isRollover()
                        ? new Color(255, 255, 255, 240)
                        : new Color(255, 253, 250, 228));
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight() - 4, 24, 24);

                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 5, 24, 24);

                g2.dispose();
                super.paint(g, c);
            }
        });
    }

    private void updateChoiceButtonIcon(JButton button, int character, double scale) {
        Image image = loadCharacterImage(character, BASIC);
        if (image == null) {
            button.setIcon(null);
            return;
        }

        int iconSize = Math.max(56, (int) Math.round(72 * scale));
        button.setIcon(new ImageIcon(scalePreserving(image, iconSize, iconSize)));
    }

    private void configureActionButton(JButton button) {
        button.setFocusPainted(false);
        button.setFont(new Font("Malgun Gothic", Font.BOLD, 16));
        button.setMargin(new Insets(0, 0, 0, 0));
    }

    private void configurePanelArea(JEditorPane area) {
        area.setEditable(false);
        area.setFocusable(false);
        area.setContentType("text/html");
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
    }

    private Point[] createPieces() {
        Point[] pieces = new Point[PIECE_COUNT];
        for (int i = 0; i < PIECE_COUNT; i++) {
            pieces[i] = statePoint(ROUTE_HOME, -1);
        }
        return pieces;
    }

    private Point statePoint(int routeType, int stepIndex) {
        return new Point(routeType, stepIndex);
    }

    private int routeType(Point state) {
        return state.x;
    }

    private int stepIndex(Point state) {
        return state.y;
    }

    private boolean isFinishedState(Point state) {
        return state.y == FINISHED_INDEX;
    }

    private void setState(Point state, int routeType, int stepIndex) {
        state.x = routeType;
        state.y = stepIndex;
    }

    private Point stateValue(int routeType, int stepIndex, boolean finished) {
        return statePoint(routeType, finished ? FINISHED_INDEX : stepIndex);
    }

    private void loadProfile() {
        Properties properties = new Properties();
        File file = new File(PROFILE_FILE);
        if (!file.exists()) {
            return;
        }
        try (FileInputStream input = new FileInputStream(file)) {
            properties.load(input);
            playerName = properties.getProperty("name", DEFAULT_PLAYER_NAME).trim();
            if (playerName.isEmpty()) {
                playerName = DEFAULT_PLAYER_NAME;
            }
            playerWins = Integer.parseInt(properties.getProperty("wins", "0"));
            playerLosses = Integer.parseInt(properties.getProperty("losses", "0"));
            playerTotalScore = Integer.parseInt(properties.getProperty("totalScore", "0"));
            playerBestWinStreak = Integer.parseInt(properties.getProperty("bestWinStreak", "0"));
            playerCurrentWinStreak = Integer.parseInt(properties.getProperty("currentWinStreak", "0"));
            recentMatchResults = properties.getProperty("recentMatchResults", "");
        } catch (IOException | NumberFormatException ignored) {
            playerName = DEFAULT_PLAYER_NAME;
            playerWins = 0;
            playerLosses = 0;
            playerTotalScore = 0;
            playerBestWinStreak = 0;
            playerCurrentWinStreak = 0;
            recentMatchResults = "";
        }
    }

    private void saveProfile() {
        Properties properties = new Properties();
        properties.setProperty("name", playerName);
        properties.setProperty("wins", String.valueOf(playerWins));
        properties.setProperty("losses", String.valueOf(playerLosses));
        properties.setProperty("totalScore", String.valueOf(playerTotalScore));
        properties.setProperty("bestWinStreak", String.valueOf(playerBestWinStreak));
        properties.setProperty("currentWinStreak", String.valueOf(playerCurrentWinStreak));
        properties.setProperty("recentMatchResults", recentMatchResults);
        try (FileOutputStream output = new FileOutputStream(PROFILE_FILE)) {
            properties.store(output, "Yutnori profile");
        } catch (IOException ignored) {
        }
    }

    private void loadLocalAiConfig() {
        geminiApiKey = System.getenv("GEMINI_API_KEY");
        geminiModel = System.getenv().getOrDefault("GEMINI_MODEL", DEFAULT_GEMINI_MODEL);

        File file = new File(LOCAL_AI_PROPERTIES_FILE);
        if (!file.isFile()) {
            return;
        }

        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream(file)) {
            properties.load(input);
            String key = properties.getProperty("gemini.api.key", "").trim();
            String model = properties.getProperty("gemini.model", "").trim();
            if (!key.isEmpty()) {
                geminiApiKey = key;
            }
            if (!model.isEmpty()) {
                geminiModel = model;
            }
        } catch (IOException ignored) {
        }
    }

    private void editPlayerName() {
        String input = JOptionPane.showInputDialog(this, "사용할 이름을 입력하세요.", playerName);
        if (input == null) {
            return;
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            JOptionPane.showMessageDialog(this, "이름은 비워둘 수 없습니다.");
            return;
        }
        if (trimmed.length() > 12) {
            JOptionPane.showMessageDialog(this, "이름은 12자 이하로 입력하세요.");
            return;
        }
        playerName = trimmed;
        saveProfile();
        profileArea.setText(buildProfileHtmlV2());
        profileArea.setCaretPosition(0);
        rankingArea.setText(buildRankingHtmlV3());
        rankingArea.setCaretPosition(0);
    }

    private void startNewGame() {
        currentScreen = SCREEN_GAME;
        setMainTitleImage(true);
        resetGame();
        layoutScaled();
    }

    private void showMenuScreen() {
        currentScreen = SCREEN_MENU;
        setMainTitleImage(false);
        statusLabel.setText("");
        throwLabel.setText("");
        layoutScaled();
        boardView.repaint();
        yutView.repaint();
    }

    private void showRankingScreen() {
        currentScreen = SCREEN_RANKING;
        setPanelHeaderImage("ranking.png", "랭킹");
        rankingArea.setText(buildRankingHtmlV3());
        rankingArea.setCaretPosition(0);
        layoutScaled();
    }

    private void showProfileScreen() {
        currentScreen = SCREEN_PROFILE;
        setPanelHeaderImage("profile.png", "내 정보");
        profileArea.setText(buildProfileHtmlV2());
        profileArea.setCaretPosition(0);
        layoutScaled();
    }

    private String buildRankingHtml() {
        List<String[]> entries = rankingEntries();
        StringBuilder builder = new StringBuilder();
        builder.append("<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:4px;'>")
                .append("<div style='background:#f8eee1; border:1px solid #ecd9c4; border-radius:18px; padding:14px 16px; margin-bottom:12px;'>")
                .append("<div style='font-size:13px; color:#8b6c52;'>승리 수 기준 랭킹</div>")
                .append("<div style='font-size:25px; font-weight:700; color:#342318; margin-top:6px;'>이번 시즌 순위표</div>")
                .append("</div>");
        for (int i = 0; i < entries.size(); i++) {
            String[] entry = entries.get(i);
            boolean me = playerName.equals(entry[0]);
            builder.append("<div style='background:")
                    .append(me ? "#fff4e8" : "#ffffff")
                    .append("; border:1px solid ")
                    .append(me ? "#e2b98e" : "#eee1d2")
                    .append("; border-radius:16px; padding:12px 14px; margin-bottom:10px;'>")
                    .append("<div style='display:flex; justify-content:space-between; align-items:center;'>")
                    .append("<span style='font-size:19px; font-weight:700; color:#5d3518;'>#")
                    .append(i + 1)
                    .append("</span>")
                    .append("<span style='font-size:13px; color:#9a7a5d;'>")
                    .append(me ? "내 기록" : "도전자")
                    .append("</span></div>")
                    .append("<div style='font-size:19px; font-weight:700; color:#3d2412; margin-top:4px;'>")
                    .append(entry[0])
                    .append("</div>")
                    .append("<div style='margin-top:8px; font-size:14px; color:#725842;'>승 ")
                    .append(entry[1])
                    .append(" · 패 ")
                    .append(entry[2])
                    .append(" · 누적 점수 ")
                    .append(entry[3])
                    .append("</div></div>");
        }
        builder.append("</body></html>");
        return builder.toString();
    }

    private String buildProfileHtml() {
        List<String[]> entries = rankingEntries();
        int rank = 1;
        for (int i = 0; i < entries.size(); i++) {
            if (playerName.equals(entries.get(i)[0])) {
                rank = i + 1;
                break;
            }
        }
        int totalGames = playerWins + playerLosses;
        int winRate = totalGames == 0 ? 0 : (int) Math.round(playerWins * 100.0 / totalGames);
        return "<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:6px;'>"
                + "<div style='background:#f8eee1; border:1px solid #ecd9c4; border-radius:22px; padding:18px 20px; margin-bottom:16px;'>"
                + "<div style='font-size:13px; color:#8b6c52;'>플레이 기록 요약</div>"
                + "<div style='font-size:25px; font-weight:700; color:#342318; margin-top:6px;'>" + playerName + "</div>"
                + "</div>"
                + profileStatCard("현재 순위", rank + "위", "#fff4e8")
                + profileStatCard("승리", String.valueOf(playerWins), "#ffffff")
                + profileStatCard("패배", String.valueOf(playerLosses), "#ffffff")
                + profileStatCard("승률", winRate + "%", "#ffffff")
                + profileStatCard("누적 점수", String.valueOf(playerTotalScore), "#fff8f1")
                + "</body></html>";
    }

    private String profileStatCard(String label, String value, String background) {
        return "<div style='background:" + background + "; border:1px solid #eee1d2; border-radius:20px; padding:16px 18px; margin-bottom:12px;'>"
                + "<div style='font-size:13px; color:#8b6c52;'>" + label + "</div>"
                + "<div style='font-size:28px; font-weight:700; color:#342318; margin-top:6px;'>" + value + "</div>"
                + "</div>";
    }

    private List<String[]> rankingEntries() {
        List<String[]> entries = new ArrayList<>();
        entries.add(new String[]{playerName, String.valueOf(playerWins), String.valueOf(playerLosses), String.valueOf(playerTotalScore)});
        entries.add(new String[]{"민수", "12", "5", "210"});
        entries.add(new String[]{"서연", "9", "4", "170"});
        entries.add(new String[]{"지훈", "7", "6", "135"});
        entries.add(new String[]{"하린", "5", "3", "100"});
        entries.sort(Comparator
                .comparingInt((String[] entry) -> Integer.parseInt(entry[3])).reversed()
                .thenComparing(Comparator.comparingInt((String[] entry) -> Integer.parseInt(entry[1])).reversed())
                .thenComparing(entry -> entry[0]));
        return entries;
    }

    private String buildRankingHtmlV2() {
        List<String[]> entries = rankingEntries();
        int totalWins = 0;
        int totalScore = 0;
        for (String[] entry : entries) {
            totalWins += Integer.parseInt(entry[1]);
            totalScore += Integer.parseInt(entry[3]);
        }

        StringBuilder builder = new StringBuilder();
        builder.append("<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:8px 6px 4px 6px;'>")
                .append("<div style='background:#f5e3cc; border:1px solid #e0bb92; border-radius:24px; padding:18px 20px; margin-bottom:14px;'>")
                .append("<div style='font-size:12px; letter-spacing:1px; color:#8b6c52;'>SEASON RANKING</div>")
                .append("<div style='font-size:27px; font-weight:700; color:#382214; margin-top:6px;'>윷판 리더보드</div>")
                .append("<div style='font-size:13px; color:#7a5c43; margin-top:6px;'>승수 우선, 동률이면 누적 점수로 정렬</div>")
                .append("<table style='width:100%; margin-top:14px; border-collapse:separate; border-spacing:8px 0;'><tr>")
                .append(summaryCellV2("참가", entries.size() + "명"))
                .append(summaryCellV2("총 승리", totalWins + "승"))
                .append(summaryCellV2("누적 점수", totalScore + "점"))
                .append("</tr></table></div>");

        for (int i = 0; i < entries.size(); i++) {
            String[] entry = entries.get(i);
            boolean me = playerName.equals(entry[0]);
            String medalBg = i == 0 ? "#c98a2f" : i == 1 ? "#aea39d" : i == 2 ? "#b77b4b" : "#f1e3d3";
            String medalFg = i < 3 ? "#fffdf8" : "#6d4d35";

            builder.append("<div style='background:")
                    .append(me ? "#fff1dc" : "#fffdfa")
                    .append("; border:1px solid ")
                    .append(me ? "#ddb17c" : "#eadccc")
                    .append("; border-radius:20px; padding:12px 14px; margin-bottom:10px;'>")
                    .append("<table style='width:100%; border-collapse:collapse;'><tr>")
                    .append("<td style='width:48px; vertical-align:top;'>")
                    .append("<table style='width:38px; height:38px; border-collapse:collapse; background:")
                    .append(medalBg)
                    .append("; color:")
                    .append(medalFg)
                    .append("; border-radius:50%;'><tr><td align='center' valign='middle' style='font-size:16px; font-weight:700;'>")
                    .append(i + 1)
                    .append("</td></tr></table></td>")
                    .append("<td style='vertical-align:top;'>")
                    .append("<div style='font-size:19px; font-weight:700; color:#3d2412;'>")
                    .append(entry[0])
                    .append("</div>")
                    .append("<div style='font-size:12px; color:#9a7a5d; margin-top:2px;'>")
                    .append(me ? "내 전적" : "도전자")
                    .append("</div>")
                    .append("<div style='margin-top:10px;'>")
                    .append(statChipV2("승 ", entry[1], "#fff8ef"))
                    .append(statChipV2("패 ", entry[2], "#f8f0e9"))
                    .append(statChipV2("점", entry[3], "#f4ebe3"))
                    .append("</div></td>")
                    .append("</tr></table></div>");
        }

        builder.append("</body></html>");
        return builder.toString();
    }

    private String buildRankingHtmlV3() {
        List<String[]> entries = rankingEntries();
        int totalWins = 0;
        int totalScore = 0;
        for (String[] entry : entries) {
            totalWins += Integer.parseInt(entry[1]);
            totalScore += Integer.parseInt(entry[3]);
        }

        StringBuilder builder = new StringBuilder();
        builder.append("<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:8px 6px 4px 6px;'>")
                .append("<div style='background:#f5e3cc; border:1px solid #e0bb92; border-radius:24px; padding:18px 20px; margin-bottom:14px;'>")
                .append("<div style='font-size:12px; letter-spacing:1px; color:#8b6c52;'>SEASON RANKING</div>")
                .append("<div style='font-size:27px; font-weight:700; color:#382214; margin-top:6px;'>윷판 리더보드</div>")
                .append("<div style='font-size:13px; color:#7a5c43; margin-top:6px;'>누적 점수 순으로 정렬한 현재 순위입니다.</div>")
                .append("<table style='width:100%; margin-top:14px; border-collapse:separate; border-spacing:8px 0;'><tr>")
                .append(summaryCellV2("참가", entries.size() + "명"))
                .append(summaryCellV2("총 승리", totalWins + "승"))
                .append(summaryCellV2("누적 점수", totalScore + "점"))
                .append("</tr></table></div>");

        for (int i = 0; i < entries.size(); i++) {
            String[] entry = entries.get(i);
            boolean me = playerName.equals(entry[0]);
            String badgeColor = i == 0 ? "#c98a2f" : i == 1 ? "#8f857f" : i == 2 ? "#b77b4b" : "#8a6a4f";

            builder.append("<div style='background:")
                    .append(me ? "#fff1dc" : "#fffdfa")
                    .append("; border:1px solid ")
                    .append(me ? "#ddb17c" : "#eadccc")
                    .append("; border-radius:20px; padding:12px 14px; margin-bottom:10px;'>")
                    .append("<table style='width:100%; border-collapse:collapse;'><tr>")
                    .append("<td style='width:48px; vertical-align:top; text-align:center;'>")
                    .append("<div style='font-size:28px; font-weight:700; color:")
                    .append(badgeColor)
                    .append("; line-height:34px;'>")
                    .append(rankBadgeText(i + 1))
                    .append("</div></td>")
                    .append("<td style='vertical-align:top;'>")
                    .append("<div style='font-size:19px; font-weight:700; color:#3d2412;'>")
                    .append(entry[0])
                    .append("</div>")
                    .append("<div style='margin-top:10px;'>")
                    .append(statChipV2("승 ", entry[1], "#fff8ef"))
                    .append(statChipV2("패 ", entry[2], "#f8f0e9"))
                    .append(statChipV2("점", entry[3], "#f4ebe3"))
                    .append("</div></td>")
                    .append("</tr></table></div>");
        }

        builder.append("</body></html>");
        return builder.toString();
    }

    private String rankBadgeText(int rank) {
        return switch (rank) {
            case 1 -> "①";
            case 2 -> "②";
            case 3 -> "③";
            case 4 -> "④";
            case 5 -> "⑤";
            case 6 -> "⑥";
            case 7 -> "⑦";
            case 8 -> "⑧";
            case 9 -> "⑨";
            case 10 -> "⑩";
            default -> String.valueOf(rank);
        };
    }

    private String buildProfileHtmlV2() {
        List<String[]> entries = rankingEntries();
        int rank = 1;
        for (int i = 0; i < entries.size(); i++) {
            if (playerName.equals(entries.get(i)[0])) {
                rank = i + 1;
                break;
            }
        }
        int totalGames = playerWins + playerLosses;
        int winRate = totalGames == 0 ? 0 : (int) Math.round(playerWins * 100.0 / totalGames);
        int averageScore = totalGames == 0 ? 0 : (int) Math.round(playerTotalScore / (double) totalGames);

        return "<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:8px 6px 4px 6px;'>"
                + "<div style='background:#f4e2cb; border:1px solid #e0bc93; border-radius:24px; padding:20px 22px; margin-bottom:14px;'>"
                + "<div style='font-size:12px; letter-spacing:1px; color:#8b6c52;'>PLAYER PROFILE</div>"
                + "<div style='font-size:28px; font-weight:700; color:#342318; margin-top:6px;'>" + playerName + "</div>"
                + "<div style='font-size:13px; color:#7e6147; margin-top:6px;'>지금까지 쌓아온 윷판 기록 요약</div>"
                + "<table style='width:100%; margin-top:14px; border-collapse:separate; border-spacing:8px 0;'><tr>"
                + summaryCellV2("현재 순위", rank + "위")
                + summaryCellV2("총 경기", totalGames + "판")
                + summaryCellV2("승률", winRate + "%")
                + "</tr></table>"
                + "</div>"
                + "<table style='width:100%; border-collapse:separate; border-spacing:0 10px;'>"
                + "<tr><td style='width:50%; padding-right:6px;'>" + profileStatCardV2("승리", String.valueOf(playerWins), "#fff8ef", "#bb6a34") + "</td>"
                + "<td style='width:50%; padding-left:6px;'>" + profileStatCardV2("패배", String.valueOf(playerLosses), "#f8f1ea", "#8c725e") + "</td></tr>"
                + "<tr><td style='width:50%; padding-right:6px;'>" + profileStatCardV2("평균 점수", averageScore + "점", "#fff3e4", "#9e5b22") + "</td>"
                + "<td style='width:50%; padding-left:6px;'>" + profileStatCardV2("최고 연승", playerBestWinStreak + "연승", "#f4ece4", "#6f4a2a") + "</td></tr>"
                + "</table>"
                + "<div style='background:#fff9f3; border:1px solid #eedfce; border-radius:20px; padding:14px 16px; margin-top:8px;'>"
                + "<div style='font-size:12px; color:#8b6c52;'>최근 5경기</div>"
                + "<div style='margin-top:10px;'>"
                + formatRecentResultsHtml()
                + "</div>"
                + "<div style='font-size:13px; color:#7a5c43; margin-top:10px;'>" + playerWins + "승 " + playerLosses + "패 " + playerTotalScore + "점</div>"
                + "</div>"
                + "</body></html>";
    }

    private String profileStatCardV2(String label, String value, String background, String accent) {
        return "<div style='background:" + background + "; border:1px solid #ead9c6; border-radius:20px; padding:14px 16px;'>"
                + "<div style='font-size:12px; color:#8b6c52;'>" + label + "</div>"
                + "<div style='font-size:29px; font-weight:700; color:#342318; margin-top:6px;'>" + value + "</div>"
                + "<div style='height:4px; background:" + accent + "; border-radius:4px; margin-top:10px;'></div>"
                + "</div>";
    }

    private String summaryCellV2(String label, String value) {
        return "<td style='background:#fff9f2; border:1px solid #ead8c4; border-radius:16px; padding:10px 8px; text-align:center;'>"
                + "<div style='font-size:11px; color:#8b6c52;'>" + label + "</div>"
                + "<div style='font-size:16px; font-weight:700; color:#3f2918; margin-top:4px;'>" + value + "</div>"
                + "</td>";
    }

    private String statChipV2(String label, String value, String background) {
        return "<span style='display:inline-block; margin-right:6px; margin-bottom:4px; background:" + background
                + "; border:1px solid #ead8c6; border-radius:999px; padding:4px 9px; font-size:12px; color:#6f533d;'>"
                + "<b style='color:#3d2412;'>" + value + "</b>" + label + "</span>";
    }

    private String formatRecentResultsHtml() {
        if (recentMatchResults == null || recentMatchResults.isEmpty()) {
            return "<span style='font-size:13px; color:#8b6c52;'>기록 없음</span>";
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < recentMatchResults.length(); i++) {
            char result = recentMatchResults.charAt(i);
            boolean win = result == 'W';
            builder.append("<span style='display:inline-block; min-width:30px; text-align:center; margin-right:6px; ")
                    .append("background:")
                    .append(win ? "#ffe7cb" : "#f1e7df")
                    .append("; color:")
                    .append(win ? "#9b541f" : "#7b6555")
                    .append("; border:1px solid ")
                    .append(win ? "#e3b27e" : "#ddcec1")
                    .append("; border-radius:999px; padding:5px 0; font-size:12px; font-weight:700;'>")
                    .append(win ? "승" : "패")
                    .append("</span>");
        }
        return builder.toString();
    }

    private void recordMatchResult(boolean playerWon) {
        playerCurrentWinStreak = playerWon ? playerCurrentWinStreak + 1 : 0;
        playerBestWinStreak = Math.max(playerBestWinStreak, playerCurrentWinStreak);
        recentMatchResults = (recentMatchResults == null ? "" : recentMatchResults) + (playerWon ? "W" : "L");
        if (recentMatchResults.length() > 5) {
            recentMatchResults = recentMatchResults.substring(recentMatchResults.length() - 5);
        }
    }

    private void resetGame() {
        for (Point piece : playerPieces) {
            setState(piece, ROUTE_HOME, -1);
        }
        for (Point piece : aiPieces) {
            setState(piece, ROUTE_HOME, -1);
        }

        playerCharacter = -1;
        aiCharacter = -1;
        playerMood = BASIC;
        aiMood = BASIC;
        lastResult = 0;
        currentYutPattern = new int[4];
        resolvedYutPattern = new int[4];
        movementActive = false;
        movementGroup.clear();
        movementCurrentPoint = null;
        pendingSelectionResult = RESULT_NONE;
        pendingSelectablePieces.clear();
        pendingTurnResults.clear();
        awaitingSelection = true;
        playerTurn = true;
        throwsRemaining = 1;
        busy = false;
        gameOver = false;
        yutAnimating = false;

        statusLabel.setText("캐릭터를 선택하세요.");
        girlButton.setVisible(true);
        boyButton.setVisible(true);
        throwButton.setEnabled(false);
        throwLabel.setText("최근 결과: 없음");
        layoutScaled();
        boardView.repaint();
        yutView.repaint();
    }

    private void chooseCharacter(int character) {
        if (!awaitingSelection || busy) {
            return;
        }

        playerCharacter = character;
        aiCharacter = character == GIRL ? BOY : GIRL;
        awaitingSelection = false;

        statusLabel.setText("윷을 던지세요.");
        girlButton.setVisible(false);
        boyButton.setVisible(false);
        throwButton.setEnabled(true);
        pendingTurnResults.clear();
        throwsRemaining = 1;
        layoutScaled();
        boardView.repaint();
    }

    private void handlePlayerThrow() {
        if (busy || awaitingSelection || gameOver || !playerTurn || throwsRemaining <= 0) {
            return;
        }
        executeTurn(true);
    }

    private void executeTurn(boolean isPlayer) {
        busy = true;
        throwButton.setEnabled(false);
        playerMood = BASIC;
        aiMood = BASIC;
        throwsRemaining = Math.max(0, throwsRemaining - 1);

        int[] throwPattern = new int[4];
        int result = sampleThrow(throwPattern);
        resolvedYutPattern = throwPattern.clone();
        statusLabel.setText(isPlayer ? "윷을 던지고 있습니다..." : "상대가 윷을 던지고 있습니다...");
        startYutAnimation(isPlayer, result);
    }

    private void startAiTurn() {
        if (busy || awaitingSelection || gameOver || playerTurn) {
            return;
        }
        busy = true;
        statusLabel.setText("상대가 생각 중입니다...");
        Timer timer = new Timer(900, e -> {
            ((Timer) e.getSource()).stop();
            busy = false;
            executeTurn(false);
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void clearPendingSelection() {
        pendingSelectionResult = RESULT_NONE;
        pendingSelectablePieces.clear();
        pendingSelectableResults.clear();
        pendingMoveChoices.clear();
        pendingSelectedPieceIndex = -1;
    }

    private void handleBoardClick(MouseEvent e) {
        if (pendingSelectablePieces.isEmpty() || awaitingSelection || gameOver || !playerTurn) {
            return;
        }

        PendingMoveChoice moveChoice = findClickedPendingMoveChoice(e.getPoint());
        if (moveChoice != null) {
            executePlayerPendingMove(moveChoice);
            return;
        }

        int pieceIndex = findClickedSelectablePiece(e.getPoint());
        if (pieceIndex < 0) {
            return;
        }

        List<PendingMoveChoice> moveChoices = buildPendingMoveChoices(pieceIndex);
        if (moveChoices.isEmpty()) {
            return;
        }
        if (moveChoices.size() == 1) {
            executePlayerPendingMove(moveChoices.getFirst());
            return;
        }
        pendingSelectedPieceIndex = pieceIndex;
        pendingMoveChoices.clear();
        pendingMoveChoices.addAll(moveChoices);
        statusLabel.setText("보드 위에서 이동할 위치를 선택하세요.");
        boardView.repaint();
    }

    private PendingMoveChoice findClickedPendingMoveChoice(Point clickPoint) {
        for (PendingMoveChoice moveChoice : pendingMoveChoices) {
            if (moveChoice.hitArea.contains(clickPoint) || clickPoint.distance(moveChoice.anchorPoint) <= 26.0) {
                return moveChoice;
            }
        }
        return null;
    }

    private void executePlayerPendingMove(PendingMoveChoice moveChoice) {
        busy = true;
        clearPendingSelection();
        pendingTurnResults.remove(Integer.valueOf(moveChoice.result));
        updateThrowLabel("플레이어");
        Object[] plannedMove = planMove(true, moveChoice.pieceIndex, moveChoice.result, moveChoice.forcedTargetState);
        startPieceMovementAnimation(true, moveChoice.pieceIndex, plannedMove, moveChoice.result);
    }

    private int findClickedSelectablePiece(Point clickPoint) {
        int bestIndex = -1;
        double bestDistance = Double.MAX_VALUE;
        for (int pieceIndex : pendingSelectablePieces) {
            Point target = clickablePointForPiece(playerPieces, pieceIndex);
            double distance = clickPoint.distance(target);
            if (distance <= 34.0 && distance < bestDistance) {
                bestDistance = distance;
                bestIndex = pieceIndex;
            }
        }
        return bestIndex;
    }

    private Point clickablePointForPiece(Point[] pieces, int pieceIndex) {
        Point piece = pieces[pieceIndex];
        if (!isFinishedState(piece) && routeType(piece) != ROUTE_HOME) {
            int nodeId = currentNodeId(routeType(piece), stepIndex(piece), false);
            if (nodeId >= 0) {
                return boardScreenPoint(pointForNode(nodeId));
            }
        }
        return rackSlotPoint(true, pieceIndex);
    }

    private List<PendingMoveChoice> buildPendingMoveChoices(int pieceIndex) {
        List<PendingMoveChoice> choices = new ArrayList<>();
        List<Integer> results = pendingSelectableResults.get(pieceIndex);
        if (results == null || results.isEmpty()) {
            return choices;
        }

        Point piece = playerPieces[pieceIndex];
        for (int result : results) {
            List<Point> branchTargets = branchTargetsForPiece(piece, result);
            if (!branchTargets.isEmpty()) {
                for (Point targetState : branchTargets) {
                    choices.add(new PendingMoveChoice(
                            pieceIndex,
                            result,
                            anchorPointForState(targetState, pieceIndex),
                            targetState,
                            resultChoiceLabelV2(result, targetState)
                    ));
                }
                continue;
            }

            Point previewState = advancePiece(routeType(piece), stepIndex(piece), result);
            choices.add(new PendingMoveChoice(
                    pieceIndex,
                    result,
                    anchorPointForState(previewState, pieceIndex),
                    null,
                    RESULT_NAMES[result]
            ));
        }
        return choices;
    }

    private List<Point> branchTargetsForPiece(Point piece, int result) {
        List<Point> targets = new ArrayList<>();
        if (result != RESULT_BACK_DO || isFinishedState(piece) || routeType(piece) == ROUTE_HOME) {
            return targets;
        }
        targets.addAll(backDoChoiceTargets(piece));
        if (targets.size() <= 1) {
            targets.clear();
        }
        return targets;
    }

    private Point anchorPointForState(Point state, int pieceIndex) {
        if (isFinishedState(state) || routeType(state) == ROUTE_HOME) {
            return rackSlotPoint(true, pieceIndex);
        }
        int nodeId = currentNodeId(routeType(state), stepIndex(state), false);
        return nodeId >= 0 ? boardScreenPoint(pointForNode(nodeId)) : rackSlotPoint(true, pieceIndex);
    }

    private String resultChoiceLabel(int result, Point targetState) {
        if (result != RESULT_BACK_DO) {
            return RESULT_NAMES[result];
        }
        return routeType(targetState) == ROUTE_FROM_BL ? "빽도 안쪽" : "빽도 바깥";
    }

    private List<Point> backDoChoiceTargets(Point piece) {
        List<Point> targets = new ArrayList<>();
        int currentNode = currentNodeId(routeType(piece), stepIndex(piece), false);
        if (currentNode < 0) {
            return targets;
        }

        for (int route = 0; route < ROUTES.length; route++) {
            for (int index = 1; index < ROUTES[route].length; index++) {
                if (ROUTES[route][index] != currentNode) {
                    continue;
                }
                Point candidate = normalizeBackDoLandingState(stateValue(route, index - 1, false));
                if (!containsState(targets, candidate)) {
                    targets.add(candidate);
                }
            }
        }
        return targets;
    }

    private boolean containsState(List<Point> states, Point candidate) {
        for (Point state : states) {
            if (routeType(state) == routeType(candidate)
                    && stepIndex(state) == stepIndex(candidate)
                    && isFinishedState(state) == isFinishedState(candidate)) {
                return true;
            }
        }
        return false;
    }

    private String backDoChoiceLabel(Point targetState) {
        return switch (routeType(targetState)) {
            case ROUTE_OUTER -> "빽도 바깥";
            case ROUTE_FROM_BL -> "빽도 좌하 안쪽";
            case ROUTE_FROM_TL -> "빽도 좌상 안쪽";
            case ROUTE_FROM_TR -> "빽도 우상 안쪽";
            case 1 -> "빽도 우하 안쪽";
            default -> RESULT_NAMES[RESULT_BACK_DO];
        };
    }

    private String resultChoiceLabelV2(int result, Point targetState) {
        if (result != RESULT_BACK_DO) {
            return RESULT_NAMES[result];
        }
        return backDoChoiceLabel(targetState);
    }

    private Point normalizeBackDoLandingState(Point state) {
        int nodeId = currentNodeId(routeType(state), stepIndex(state), isFinishedState(state));
        if (nodeId == 0) {
            return stateValue(ROUTE_OUTER, ROUTES[ROUTE_OUTER].length - 1, false);
        }
        return state;
    }

    private Point rackSlotPoint(boolean playerSide, int pieceIndex) {
        int visibleIndex = homeSlotIndex(playerSide ? playerPieces : aiPieces, pieceIndex);
        int totalWidth = (PIECE_COUNT - 1) * PIECE_SLOT_GAP;
        int clearance = (int) Math.round(PIECE_SLOT_CLEARANCE * currentLayoutScale());
        int startX = (boardView.getWidth() - totalWidth) / 2;
        int x = startX + visibleIndex * PIECE_SLOT_GAP;
        int y = playerSide
                ? boardView.getHeight() - scaledBoardBottomSlotSpace() / 2 + clearance
                : scaledBoardTopSlotSpace() / 2 - clearance;
        return new Point(x, y);
    }

    private int homeSlotIndex(Point[] pieces, int pieceIndex) {
        int visibleIndex = 0;
        for (int i = 0; i < pieceIndex; i++) {
            if (!isFinishedState(pieces[i]) && routeType(pieces[i]) == ROUTE_HOME) {
                visibleIndex++;
            }
        }
        return visibleIndex;
    }

    private int scaledBoardTopSlotSpace() {
        return (int) Math.round(BOARD_TOP_SLOT_SPACE * currentLayoutScale());
    }

    private int scaledBoardBottomSlotSpace() {
        return (int) Math.round(BOARD_BOTTOM_SLOT_SPACE * currentLayoutScale());
    }

    private double[] boardTransform() {
        Rectangle bounds = boardBounds();
        int topSlotSpace = scaledBoardTopSlotSpace();
        int bottomSlotSpace = scaledBoardBottomSlotSpace();
        int boardPaintHeight = Math.max(1, boardView.getHeight() - topSlotSpace - bottomSlotSpace);
        double scaleX = boardView.getWidth() / (double) bounds.width;
        double scaleY = boardPaintHeight / (double) bounds.height;
        double scaleValue = Math.min(scaleX, scaleY);
        double translatedX = (boardView.getWidth() - bounds.width * scaleValue) / 2.0;
        double translatedY = topSlotSpace + (boardPaintHeight - bounds.height * scaleValue) / 2.0;
        return new double[]{bounds.x, bounds.y, bounds.width, bounds.height, scaleValue, translatedX, translatedY};
    }

    private Point boardScreenPoint(Point boardPoint) {
        double[] transform = boardTransform();
        int x = (int) Math.round(transform[5] + (boardPoint.x - transform[0]) * transform[4]);
        int y = (int) Math.round(transform[6] + (boardPoint.y - transform[1]) * transform[4]);
        return new Point(x, y);
    }

    private Point boardPointFromScreen(Point screenPoint) {
        double[] transform = boardTransform();
        int x = (int) Math.round(transform[0] + (screenPoint.x - transform[5]) / transform[4]);
        int y = (int) Math.round(transform[1] + (screenPoint.y - transform[6]) / transform[4]);
        return new Point(x, y);
    }

    private double currentLayoutScale() {
        if (boardView.getWidth() > 0) {
            return boardView.getWidth() / (double) BOARD_BASE_SIZE;
        }
        int width = Math.max(1, getContentPane().getWidth());
        int height = Math.max(1, getContentPane().getHeight());
        return Math.min(width / (double) BASE_WIDTH, height / (double) BASE_HEIGHT);
    }

    private int chooseAiPiece(int steps) {
        List<Integer> options = movablePieces(aiPieces, steps);
        if (options.isEmpty()) {
            return -1;
        }

        int bestPiece = options.getFirst();
        int bestScore = Integer.MIN_VALUE;
        for (int pieceIndex : options) {
            int score = evaluateAiMove(pieceIndex, steps);
            if (score > bestScore) {
                bestScore = score;
                bestPiece = pieceIndex;
            }
        }
        return bestPiece;
    }

    private int evaluateAiMove(int pieceIndex, int steps) {
        Point piece = aiPieces[pieceIndex];
        List<Integer> movingGroup = stackedGroup(aiPieces, pieceIndex);
        int currentDistance = distanceToFinish(routeType(piece), stepIndex(piece));
        Point simulation = simulateAdvance(routeType(piece), stepIndex(piece), steps);
        if (routeType(simulation) == routeType(piece) && stepIndex(simulation) == stepIndex(piece) && isFinishedState(simulation) == isFinishedState(piece)) {
            return Integer.MIN_VALUE / 4;
        }
        int nextDistance = isFinishedState(simulation) ? 0 : distanceToFinish(routeType(simulation), stepIndex(simulation));
        int targetNode = isFinishedState(simulation) ? FINISHED_INDEX : currentNodeId(routeType(simulation), stepIndex(simulation), false);
        int capturedEnemies = targetNode >= 0 ? enemyCountOnNode(playerPieces, targetNode) : 0;
        int stackedFriends = targetNode >= 0 ? friendlyCountOnNode(aiPieces, targetNode) : 0;
        int danger = isFinishedState(simulation) || targetNode < 0 ? 0 : threatCountOnNode(playerPieces, targetNode);

        int score = (currentDistance - nextDistance) * 14;
        if (isFinishedState(simulation)) {
            score += 700;
        }
        if (capturedEnemies > 0) {
            score += 360 + capturedEnemies * 180 + (movingGroup.size() - 1) * 80;
        }
        if (stackedFriends > 0) {
            score += 70 + stackedFriends * 35;
        }
        if (routeType(piece) == ROUTE_HOME) {
            score += 25;
        }
        if (isNearFinish(routeType(simulation), stepIndex(simulation), isFinishedState(simulation))) {
            score += 90;
        }
        if (danger > 0) {
            score -= danger * 120 * movingGroup.size();
        }
        if (targetNode >= 0 && isCornerNode(targetNode)) {
            score += 18;
        }
        if (movingGroup.size() > 1 && capturedEnemies == 0 && danger > 0) {
            score -= 90;
        }
        return score;
    }

    private List<AiMoveCandidate> buildAiMoveCandidates() {
        List<AiMoveCandidate> candidates = new ArrayList<>();
        int nextId = 1;
        for (int result : pendingTurnResults) {
            for (int pieceIndex : movablePieces(aiPieces, result)) {
                Point piece = aiPieces[pieceIndex];
                List<Point> branchTargets = branchTargetsForPiece(piece, result);
                if (!branchTargets.isEmpty()) {
                    for (Point targetState : branchTargets) {
                        candidates.add(createAiMoveCandidate(nextId++, pieceIndex, result, targetState));
                    }
                    continue;
                }
                candidates.add(createAiMoveCandidate(nextId++, pieceIndex, result, null));
            }
        }
        return candidates;
    }

    private AiMoveCandidate createAiMoveCandidate(int id, int pieceIndex, int result, Point forcedTargetState) {
        Point piece = aiPieces[pieceIndex];
        Point previewState = forcedTargetState == null
                ? advancePiece(routeType(piece), stepIndex(piece), result)
                : forcedTargetState;
        int targetNode = isFinishedState(previewState) ? FINISHED_INDEX : currentNodeId(routeType(previewState), stepIndex(previewState), false);
        int captureCount = targetNode >= 0 ? enemyCountOnNode(playerPieces, targetNode) : 0;
        int dangerCount = isFinishedState(previewState) || targetNode < 0 ? 0 : threatCountOnNode(playerPieces, targetNode);
        int stackCount = stackedGroup(aiPieces, pieceIndex).size();
        int heuristicScore = evaluateAiMove(pieceIndex, result);
        StringBuilder summary = new StringBuilder();
        summary.append("id=").append(id)
                .append(", result=").append(RESULT_NAMES[result])
                .append(", piece=").append(pieceIndex + 1)
                .append(", from=").append(describeAiState(piece))
                .append(", to=").append(describeAiState(previewState))
                .append(", stack=").append(stackCount)
                .append(", capture=").append(captureCount)
                .append(", danger=").append(dangerCount)
                .append(", heuristic=").append(heuristicScore);
        return new AiMoveCandidate(id, pieceIndex, result, forcedTargetState, summary.toString());
    }

    private String describeAiState(Point state) {
        if (isFinishedState(state)) {
            return "finish";
        }
        if (routeType(state) == ROUTE_HOME) {
            return "home";
        }
        int nodeId = currentNodeId(routeType(state), stepIndex(state), false);
        return "node-" + nodeId + "-route-" + routeType(state) + "-step-" + stepIndex(state);
    }

    private AiMoveCandidate chooseHeuristicAiMove(List<AiMoveCandidate> candidates) {
        AiMoveCandidate best = candidates.getFirst();
        int bestScore = Integer.MIN_VALUE;
        for (AiMoveCandidate candidate : candidates) {
            int score = evaluateAiMove(candidate.pieceIndex, candidate.result);
            if (candidate.forcedTargetState != null && candidate.result == RESULT_BACK_DO) {
                Point previewState = candidate.forcedTargetState;
                int targetNode = isFinishedState(previewState) ? FINISHED_INDEX : currentNodeId(routeType(previewState), stepIndex(previewState), false);
                if (targetNode >= 0) {
                    score += enemyCountOnNode(playerPieces, targetNode) * 220;
                    score -= threatCountOnNode(playerPieces, targetNode) * 80;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    private void executeAiMoveChoice(AiMoveCandidate choice, boolean fromGemini) {
        if (choice == null) {
            logAiConsole("선택 가능한 AI 수가 없어 턴을 종료합니다.");
            pendingTurnResults.clear();
            endTurnIfPossible(false);
            return;
        }

        logAiConsole((fromGemini ? "Gemini 선택 적용: " : "기본 봇 fallback 적용: ") + choice.summary);
        pendingTurnResults.remove(Integer.valueOf(choice.result));
        updateThrowLabel("상대");
        busy = true;
        if (fromGemini) {
            statusLabel.setText("상대 AI가 수를 선택했습니다.");
        } else if (!aiFallbackNoticeShown) {
            statusLabel.setText("AI 응답을 받지 못해 기본 봇으로 진행합니다.");
            aiFallbackNoticeShown = true;
        }
        Object[] plannedMove = planMove(false, choice.pieceIndex, choice.result, choice.forcedTargetState);
        startPieceMovementAnimation(false, choice.pieceIndex, plannedMove, choice.result);
    }

    private void requestGeminiMoveChoice(String apiKey, List<AiMoveCandidate> candidates) {
        new Thread(() -> {
            AiMoveCandidate choice = null;
            try {
                choice = fetchGeminiMoveChoice(apiKey, candidates);
            } catch (Exception exception) {
                logAiConsole("Gemini 호출 실패: " + exception.getClass().getSimpleName() + " - " + exception.getMessage());
            }

            AiMoveCandidate finalChoice = choice != null ? choice : chooseHeuristicAiMove(candidates);
            boolean usedGemini = choice != null;
            SwingUtilities.invokeLater(() -> executeAiMoveChoice(finalChoice, usedGemini));
        }, "gemini-yut-ai").start();
    }

    private AiMoveCandidate fetchGeminiMoveChoice(String apiKey, List<AiMoveCandidate> candidates) throws IOException, InterruptedException {
        String prompt = buildAiDecisionPrompt(candidates);
        logAiConsole("Gemini 요청 시작");
        logAiConsole("후보 수: " + candidates.size());
        logAiConsole("프롬프트:\n" + prompt);
        HttpRequest request = HttpRequest.newBuilder(URI.create(GEMINI_API_URL + geminiModel + ":generateContent?key=" + apiKey))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(buildGeminiRequestBody(prompt)))
                .build();

        HttpResponse<String> response = aiHttpClient.send(request, HttpResponse.BodyHandlers.ofString());
        logAiConsole("Gemini 응답 코드: " + response.statusCode());
        logAiConsole("Gemini 응답 본문:\n" + response.body());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            return null;
        }

        Integer choiceId = extractChoiceId(response.body());
        logAiConsole("파싱한 choice_id: " + choiceId);
        if (choiceId == null) {
            return null;
        }

        for (AiMoveCandidate candidate : candidates) {
            if (candidate.id == choiceId) {
                return candidate;
            }
        }
        return null;
    }

    private String buildAiDecisionPrompt(List<AiMoveCandidate> candidates) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are choosing the opponent move in a Korean Yutnori game.\n");
        prompt.append("Pick exactly one legal move id from the list.\n");
        prompt.append("Prefer winning, capturing, finishing, and avoiding danger.\n");
        prompt.append("Return JSON only: {\"choice_id\": number}\n\n");
        prompt.append("Pending throw results: ");
        for (int i = 0; i < pendingTurnResults.size(); i++) {
            if (i > 0) {
                prompt.append(", ");
            }
            prompt.append(RESULT_NAMES[pendingTurnResults.get(i)]);
        }
        prompt.append("\n");
        prompt.append("Opponent pieces: ");
        appendPieceStates(prompt, aiPieces);
        prompt.append("\n");
        prompt.append("Player pieces: ");
        appendPieceStates(prompt, playerPieces);
        prompt.append("\n");
        prompt.append("Legal moves:\n");
        for (AiMoveCandidate candidate : candidates) {
            prompt.append(candidate.summary).append("\n");
        }
        return prompt.toString();
    }

    private void appendPieceStates(StringBuilder builder, Point[] pieces) {
        for (int i = 0; i < pieces.length; i++) {
            if (i > 0) {
                builder.append(" | ");
            }
            builder.append(i + 1).append(":").append(describeAiState(pieces[i]));
        }
    }

    private String buildGeminiRequestBody(String prompt) {
        return "{"
                + "\"systemInstruction\":{"
                + "\"parts\":[{\"text\":\"You are a game-playing AI. Choose one move id from the provided legal moves and answer with JSON only.\"}]"
                + "},"
                + "\"contents\":["
                + "{"
                + "\"role\":\"user\","
                + "\"parts\":[{\"text\":\"" + jsonEscape(prompt) + "\"}]"
                + "}"
                + "],"
                + "\"generationConfig\":{"
                + "\"temperature\":0.2,"
                + "\"maxOutputTokens\":80,"
                + "\"responseMimeType\":\"application/json\""
                + "}"
                + "}";
    }

    private Integer extractChoiceId(String responseBody) {
        String normalized = responseBody.replace("\\\"", "\"");
        Matcher matcher = Pattern.compile("\"choice_id\"\\s*:\\s*(\\d+)").matcher(normalized);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }

    private String jsonEscape(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    private String ensureGeminiApiKey() {
        if (geminiApiKey != null && !geminiApiKey.isBlank()) {
            return geminiApiKey;
        }
        return null;
    }

    private void logAiConsole(String message) {
        System.out.println("[Yutnori AI] " + message);
    }

    private boolean moveSelectedPiece(boolean isPlayer, int pieceIndex, Point nextState) {
        Point[] ownPieces = isPlayer ? playerPieces : aiPieces;
        Point[] enemyPieces = isPlayer ? aiPieces : playerPieces;

        List<Integer> movingGroup = stackedGroup(ownPieces, pieceIndex);
        for (int index : movingGroup) {
            setState(ownPieces[index], routeType(nextState), stepIndex(nextState));
        }

        boolean captured = false;
        int targetNode = isFinishedState(nextState) ? FINISHED_INDEX : currentNodeId(routeType(nextState), stepIndex(nextState), false);
        if (!isFinishedState(nextState) && targetNode >= 0) {
            for (Point enemy : enemyPieces) {
                if (!isFinishedState(enemy) && currentNodeId(routeType(enemy), stepIndex(enemy), false) == targetNode) {
                    setState(enemy, ROUTE_HOME, -1);
                    captured = true;
                }
            }
        }

        return captured;
    }

    private void startYutAnimation(boolean isPlayer, int result) {
        yutAnimating = true;
        Timer timer = new Timer(YUT_ANIMATION_DELAY_MS, null);
        timer.addActionListener(e -> {
            for (int i = 0; i < 4; i++) {
                currentYutPattern[i] = random.nextBoolean() ? 1 : 0;
            }
            yutView.repaint();
        });
        timer.setInitialDelay(0);
        timer.start();

        Timer finishTimer = new Timer(YUT_ANIMATION_DELAY_MS * YUT_ANIMATION_FRAMES, e -> {
            timer.stop();
            ((Timer) e.getSource()).stop();
            yutAnimating = false;
            lastResult = result;
            currentYutPattern = resolvedYutPattern.clone();
            yutView.repaint();
            continueTurnAfterThrow(isPlayer, result);
        });
        finishTimer.setRepeats(false);
        finishTimer.start();
    }

    private void continueTurnAfterThrow(boolean isPlayer, int result) {
        String actor = isPlayer ? "플레이어" : "상대";
        if (result == RESULT_NAK) {
            throwLabel.setText("최근 결과: " + actor + " - 낙");
            statusLabel.setText(actor + "가 낙이 나왔습니다.");
            busy = false;
            endTurnIfPossible(isPlayer);
            return;
        }

        pendingTurnResults.add(result);
        if (hasExtraTurn(result)) {
            throwsRemaining++;
        }
        updateThrowLabel(actor);

        if (isPlayer) {
            busy = false;
            armPlayerPendingSelection();
            throwButton.setEnabled(throwsRemaining > 0);
            if (throwsRemaining > 0) {
                statusLabel.setText("더 던지거나 말을 선택하세요.");
            }
            return;
        } else {
            if (throwsRemaining > 0) {
                Timer timer = new Timer(700, e -> {
                    ((Timer) e.getSource()).stop();
                    busy = false;
                    executeTurn(false);
                });
                timer.setRepeats(false);
                timer.start();
                return;
            }
            processAiPendingMoves();
        }
    }

    private void updateThrowLabel(String actor) {
        if (pendingTurnResults.isEmpty()) {
            if (lastResult == RESULT_NAK) {
                throwLabel.setText("최근 결과: " + actor + " - 낙");
            } else {
                throwLabel.setText("최근 결과: " + actor + " - " + RESULT_NAMES[lastResult] + " (" + formatStepText(resultSteps(lastResult)) + ")");
            }
            return;
        }

        StringBuilder builder = new StringBuilder("대기 결과: ");
        for (int i = 0; i < pendingTurnResults.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(RESULT_NAMES[pendingTurnResults.get(i)]);
        }
        throwLabel.setText(builder.toString());
    }

    private void armPlayerPendingSelection() {
        if (pendingTurnResults.isEmpty()) {
            clearPendingSelection();
            boardView.repaint();
            return;
        }

        boolean removedUnusable = pendingTurnResults.removeIf(result -> movablePieces(playerPieces, result).isEmpty());
        if (removedUnusable) {
            updateThrowLabel("플레이어");
        }
        if (pendingTurnResults.isEmpty()) {
            clearPendingSelection();
            boardView.repaint();
            endTurnIfPossible(true);
            return;
        }

        LinkedHashMap<Integer, List<Integer>> selectableByPiece = new LinkedHashMap<>();
        for (int result : pendingTurnResults) {
            for (int pieceIndex : movablePieces(playerPieces, result)) {
                selectableByPiece.computeIfAbsent(pieceIndex, ignored -> new ArrayList<>()).add(result);
            }
        }

        pendingSelectableResults.clear();
        pendingSelectableResults.putAll(selectableByPiece);
        pendingSelectablePieces = new ArrayList<>(selectableByPiece.keySet());
        pendingMoveChoices.clear();
        pendingSelectedPieceIndex = -1;

        if (pendingSelectablePieces.size() == 1) {
            int onlyPieceIndex = pendingSelectablePieces.getFirst();
            List<Integer> results = pendingSelectableResults.get(onlyPieceIndex);
            if (results != null && results.size() == 1) {
                busy = true;
                int result = results.getFirst();
                clearPendingSelection();
                pendingTurnResults.remove(Integer.valueOf(result));
                updateThrowLabel("플레이어");
                Object[] plannedMove = planMove(true, onlyPieceIndex, result, null);
                startPieceMovementAnimation(true, onlyPieceIndex, plannedMove, result);
                return;
            }
        }

        pendingSelectionResult = pendingTurnResults.size() == 1 ? pendingTurnResults.getFirst() : RESULT_NONE;
        busy = false;
        statusLabel.setText("이동할 말을 클릭하세요.");
        boardView.repaint();
    }

    private void processAiPendingMoves() {
        boolean removedUnusable = pendingTurnResults.removeIf(result -> movablePieces(aiPieces, result).isEmpty());
        if (removedUnusable) {
            updateThrowLabel("상대");
        }
        if (pendingTurnResults.isEmpty()) {
            endTurnIfPossible(false);
            return;
        }

        List<AiMoveCandidate> candidates = buildAiMoveCandidates();
        if (candidates.isEmpty()) {
            pendingTurnResults.clear();
            endTurnIfPossible(false);
            return;
        }

        String apiKey = ensureGeminiApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            executeAiMoveChoice(chooseHeuristicAiMove(candidates), false);
            return;
        }

        busy = true;
        statusLabel.setText("상대가 AI로 수를 고르는 중입니다...");
        requestGeminiMoveChoice(apiKey, candidates);
    }

    private Object[] planMove(boolean isPlayer, int pieceIndex, int steps, Point forcedFinalState) {
        Point[] ownPieces = isPlayer ? playerPieces : aiPieces;
        Point leader = ownPieces[pieceIndex];
        List<Integer> movingGroup = stackedGroup(ownPieces, pieceIndex);
        List<Point> path = forcedFinalState == null
                ? createMovePath(routeType(leader), stepIndex(leader), steps)
                : createStepByStepPath(routeType(leader), stepIndex(leader), forcedFinalState, steps);
        Point finalState = forcedFinalState == null
                ? (path.isEmpty() ? stateValue(routeType(leader), stepIndex(leader), isFinishedState(leader)) : path.getLast())
                : forcedFinalState;
        return new Object[]{movingGroup, path, finalState};
    }

    private List<Point> createStepByStepPath(int routeType, int stepIndex, Point targetState, int result) {
        List<Point> path = new ArrayList<>();
        Point current = stateValue(routeType, stepIndex, stepIndex == FINISHED_INDEX);
        if (isFinishedState(current)) {
            return path;
        }

        // 강제 목적지를 쓰는 경우에도 보드 위 인접 칸을 하나씩 거치는 경로를 만든다.
        if (result >= RESULT_DO && result <= RESULT_MO) {
            int remaining = resultSteps(result);
            while (remaining > 0 && !isFinishedState(current)) {
                remaining--;
                current = advanceForwardState(current);
                path.add(current);
            }
            return path;
        }

        if (result == RESULT_BACK_DO) {
            Point previous = moveBackward(current);
            if (targetState != null
                    && !(routeType(previous) == routeType(targetState)
                    && stepIndex(previous) == stepIndex(targetState)
                    && isFinishedState(previous) == isFinishedState(targetState))) {
                path.add(targetState);
                return path;
            }
            if (!(routeType(previous) == routeType(current)
                    && stepIndex(previous) == stepIndex(current)
                    && isFinishedState(previous) == isFinishedState(current))) {
                path.add(previous);
            }
        }
        return path;
    }

    private List<Point> createMovePath(int routeType, int stepIndex, int steps) {
        List<Point> path = new ArrayList<>();
        Point state = stateValue(routeType, stepIndex, stepIndex == FINISHED_INDEX);
        int remaining = resultSteps(steps);
        boolean allowShortcutAtStart = canUseShortcutAtMoveStart(state);

        if (remaining > 0) {
            if (routeType(state) == ROUTE_HOME) {
                state = stateValue(ROUTE_OUTER, 0, false);
                path.add(state);
            }

            if (allowShortcutAtStart) {
                state = applyStartingShortcut(state);
            }

            while (remaining > 0 && !isFinishedState(state)) {
                remaining--;
                state = advanceForwardState(state);
                path.add(state);
            }
        } else if (remaining < 0) {
            int backward = -remaining;
            while (backward > 0 && !isFinishedState(state)) {
                Point previous = moveBackward(state);
                if (routeType(previous) == routeType(state) && stepIndex(previous) == stepIndex(state) && isFinishedState(previous) == isFinishedState(state)) {
                    break;
                }
                state = previous;
                path.add(state);
                backward--;
            }
        }

        return path;
    }

    @SuppressWarnings("unchecked")
    private void startPieceMovementAnimation(boolean isPlayer, int pieceIndex, Object[] plannedMove, int result) {
        List<Integer> movingGroup = (List<Integer>) plannedMove[0];
        List<Point> path = (List<Point>) plannedMove[1];
        Point finalState = (Point) plannedMove[2];

        if (path.isEmpty()) {
            finishTurn(isPlayer, result, moveSelectedPiece(isPlayer, pieceIndex, finalState));
            return;
        }

        int character = isPlayer ? playerCharacter : aiCharacter;
        int mood = isPlayer ? playerMood : aiMood;
        Point[] ownPieces = isPlayer ? playerPieces : aiPieces;
        Point currentState = ownPieces[pieceIndex];
        Point firstState = path.getFirst();
        Point firstPoint = isFinishedState(firstState) ? null : pointForNode(currentNodeId(routeType(firstState), stepIndex(firstState), false));
        // 말이 현재 보이는 위치에서 출발하도록 해서
        // 집에서 나올 때도 첫 칸부터 한 칸씩 이동 모션이 보이게 한다.
        Point startPoint = routeType(currentState) == ROUTE_HOME
                ? boardPointFromScreen(rackSlotPoint(isPlayer, pieceIndex))
                : (!isFinishedState(currentState)
                ? pointForNode(currentNodeId(routeType(currentState), stepIndex(currentState), false))
                : firstPoint);

        movementActive = true;
        movementPlayerSide = isPlayer;
        movementCharacter = character;
        movementMood = mood;
        movementGroup = new ArrayList<>(movingGroup);
        movementCount = movingGroup.size();
        movementCurrentPoint = startPoint;
        boardView.repaint();

        final int[] step = {0};
        Timer timer = new Timer(MOVE_STEP_DELAY_MS, null);
        timer.addActionListener(e -> {
            // 타이머 한 번마다 path의 다음 칸 하나만 보여 주고,
            // 마지막 칸까지 모두 그린 뒤에만 이동을 확정한다.
            if (step[0] >= path.size()) {
                ((Timer) e.getSource()).stop();
                movementActive = false;
                movementGroup.clear();
                movementCurrentPoint = null;
                boolean captured = moveSelectedPiece(isPlayer, pieceIndex, finalState);
                finishTurn(isPlayer, result, captured);
                return;
            }

            Point state = path.get(step[0]);
            Point previousPoint = movementCurrentPoint == null ? startPoint : movementCurrentPoint;
            movementActive = true;
            movementPlayerSide = isPlayer;
            movementCharacter = character;
            movementMood = mood;
            movementGroup = new ArrayList<>(movingGroup);
            movementCount = movingGroup.size();
            movementCurrentPoint = isFinishedState(state) ? previousPoint : pointForNode(currentNodeId(routeType(state), stepIndex(state), false));
            boardView.repaint();
            step[0]++;
        });
        timer.setInitialDelay(MOVE_STEP_DELAY_MS);
        timer.start();
    }

    private void finishTurn(boolean isPlayer, int result, boolean captured) {
        String actor = isPlayer ? "플레이어" : "상대";
        int steps = resultSteps(result);

        if (captured) {
            if (!hasExtraTurn(result)) {
                throwsRemaining++;
            }
            if (isPlayer) {
                playerMood = HAPPY;
                aiMood = SAD;
                statusLabel.setText("플레이어가 상대 말을 잡았습니다.");
            } else {
                playerMood = SAD;
                aiMood = HAPPY;
                statusLabel.setText("상대가 플레이어 말을 잡았습니다.");
            }
        } else if (hasExtraTurn(result)) {
            if (isPlayer) {
                playerMood = HAPPY;
            } else {
                aiMood = HAPPY;
            }
            statusLabel.setText(actor + "가 " + RESULT_NAMES[result] + "가 나와 한 번 더 진행합니다.");
        } else if (steps < 0) {
            statusLabel.setText(actor + "가 빽도로 한 칸 뒤로 이동했습니다.");
        } else {
            statusLabel.setText(actor + "가 " + steps + "칸 이동했습니다.");
        }

        boardView.repaint();
        yutView.repaint();

        if (allFinished(isPlayer ? playerPieces : aiPieces)) {
            gameOver = true;
            busy = false;
            if (isPlayer) {
                playerMood = HAPPY;
                aiMood = SAD;
                showWinner("플레이어 승리");
            } else {
                playerMood = SAD;
                aiMood = HAPPY;
                showWinner("상대 승리");
            }
            boardView.repaint();
            return;
        }

        Timer timer = new Timer(isPlayer ? TURN_FINISH_DELAY_MS : 900, e -> {
            ((Timer) e.getSource()).stop();
            busy = false;
            if (!gameOver) {
                endTurnIfPossible(isPlayer);
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void endTurnIfPossible(boolean actedByPlayer) {
        if (actedByPlayer) {
            if (!pendingTurnResults.isEmpty()) {
                armPlayerPendingSelection();
                throwButton.setEnabled(throwsRemaining > 0);
                statusLabel.setText(throwsRemaining > 0 ? "더 던지거나 말을 선택하세요." : "이동할 말을 클릭하세요.");
                return;
            }
            if (throwsRemaining > 0) {
                throwButton.setEnabled(true);
                statusLabel.setText("윷을 더 던지거나 이동을 마저 진행하세요.");
                return;
            }

            playerTurn = false;
            pendingTurnResults.clear();
            clearPendingSelection();
            throwsRemaining = 1;
            startAiTurn();
            return;
        }

        if (throwsRemaining > 0) {
            executeTurn(false);
            return;
        }
        if (!pendingTurnResults.isEmpty()) {
            processAiPendingMoves();
            return;
        }

        playerTurn = true;
        throwsRemaining = 1;
        throwButton.setEnabled(true);
        statusLabel.setText("윷을 던지세요.");
        updateThrowLabel("플레이어");
    }

    private Point advancePiece(int routeType, int stepIndex, int steps) {
        List<Point> path = createMovePath(routeType, stepIndex, steps);
        if (path.isEmpty()) {
            return stateValue(routeType, stepIndex, false);
        }
        return path.getLast();
    }

    private Point simulateAdvance(int routeType, int stepIndex, int steps) {
        return advancePiece(routeType, stepIndex, steps);
    }

    private int distanceToFinish(int routeType, int stepIndex) {
        if (routeType == ROUTE_HOME || stepIndex == FINISHED_INDEX) {
            return 24;
        }

        Point shortcutState = canUseShortcutAtMoveStart(stateValue(routeType, stepIndex, false))
                ? applyStartingShortcut(stateValue(routeType, stepIndex, false))
                : stateValue(routeType, stepIndex, false);
        return ROUTES[routeType(shortcutState)].length - stepIndex(shortcutState);
    }

    private List<Integer> movablePieces(Point[] pieces, int result) {
        List<Integer> indices = new ArrayList<>();
        int steps = resultSteps(result);
        for (int i = 0; i < pieces.length; i++) {
            if (!isFinishedState(pieces[i]) && canMovePiece(pieces[i], steps)) {
                indices.add(i);
            }
        }
        return indices;
    }

    private int resultSteps(int result) {
        return switch (result) {
            case RESULT_DO -> 1;
            case RESULT_GAE -> 2;
            case RESULT_GEOL -> 3;
            case RESULT_YUT -> 4;
            case RESULT_MO -> 5;
            case RESULT_BACK_DO -> -1;
            default -> 0;
        };
    }

    private boolean hasExtraTurn(int result) {
        return result == RESULT_YUT || result == RESULT_MO;
    }

    private String formatStepText(int steps) {
        return steps < 0 ? "뒤로 " + (-steps) + "칸" : steps + "칸";
    }

    private boolean canMovePiece(Point piece, int steps) {
        if (steps >= 0) {
            return true;
        }
        return routeType(piece) != ROUTE_HOME;
    }

    private boolean canUseShortcutAtMoveStart(Point state) {
        return stepIndex(state) >= 0
                && !isFinishedState(state)
                && (routeType(state) == ROUTE_OUTER || ROUTES[routeType(state)][stepIndex(state)] == CENTER_NODE);
    }

    private Point applyStartingShortcut(Point state) {
        if (stepIndex(state) < 0 || isFinishedState(state)) {
            return state;
        }

        if (ROUTES[routeType(state)][stepIndex(state)] == CENTER_NODE) {
            return stateValue(ROUTE_FROM_TL, 3, false);
        }

        if (routeType(state) != ROUTE_OUTER) {
            return state;
        }

        return switch (ROUTES[routeType(state)][stepIndex(state)]) {
            case 5 -> stateValue(ROUTE_FROM_BL, 0, false);
            case 10 -> stateValue(ROUTE_FROM_TL, 0, false);
            case 15 -> stateValue(ROUTE_FROM_TR, 0, false);
            default -> state;
        };
    }

    private Point advanceForwardState(Point state) {
        int nextIndex = stepIndex(state) + 1;
        if (nextIndex >= ROUTES[routeType(state)].length) {
            return stateValue(ROUTE_HOME, FINISHED_INDEX, true);
        }
        return stateValue(routeType(state), nextIndex, false);
    }

    private Point moveBackward(Point state) {
        if (isFinishedState(state)) {
            return state;
        }
        if (routeType(state) == ROUTE_HOME) {
            return state;
        }
        if (stepIndex(state) <= 0) {
            return stateValue(ROUTE_HOME, -1, false);
        }
        return normalizeBackDoLandingState(stateValue(routeType(state), stepIndex(state) - 1, false));
    }

    private List<Integer> stackedGroup(Point[] pieces, int pieceIndex) {
        List<Integer> group = new ArrayList<>();
        Point leader = pieces[pieceIndex];
        int leaderNode = currentNodeId(routeType(leader), stepIndex(leader), isFinishedState(leader));

        group.add(pieceIndex);
        if (leaderNode < 0) {
            return group;
        }

        for (int i = 0; i < pieces.length; i++) {
            if (i == pieceIndex || isFinishedState(pieces[i])) {
                continue;
            }
            if (currentNodeId(routeType(pieces[i]), stepIndex(pieces[i]), isFinishedState(pieces[i])) == leaderNode) {
                group.add(i);
            }
        }

        return group;
    }

    private int currentNodeId(int routeType, int stepIndex, boolean finished) {
        if (finished || routeType == ROUTE_HOME || stepIndex < 0) {
            return -1;
        }
        return ROUTES[routeType][stepIndex];
    }

    private int finishedCount(Point[] pieces) {
        int count = 0;
        for (Point piece : pieces) {
            if (isFinishedState(piece)) {
                count++;
            }
        }
        return count;
    }

    private int finalScore(Point[] pieces, boolean winner) {
        return finishedCount(pieces) * 10 + (winner ? 20 : 0);
    }

    private boolean allFinished(Point[] pieces) {
        return finishedCount(pieces) == PIECE_COUNT;
    }

    private int enemyCountOnNode(Point[] pieces, int nodeId) {
        int count = 0;
        for (Point piece : pieces) {
            if (!isFinishedState(piece) && currentNodeId(routeType(piece), stepIndex(piece), false) == nodeId) {
                count++;
            }
        }
        return count;
    }

    private int friendlyCountOnNode(Point[] pieces, int nodeId) {
        int count = 0;
        for (Point piece : pieces) {
            if (!isFinishedState(piece) && currentNodeId(routeType(piece), stepIndex(piece), false) == nodeId) {
                count++;
            }
        }
        return Math.max(0, count - 1);
    }

    private int threatCountOnNode(Point[] enemyPieces, int nodeId) {
        int threats = 0;
        for (Point enemy : enemyPieces) {
            if (isFinishedState(enemy) || routeType(enemy) == ROUTE_HOME) {
                continue;
            }
            for (int steps = -1; steps <= 5; steps++) {
                if (steps == 0 || !canMovePiece(enemy, steps)) {
                    continue;
                }
                Point next = simulateAdvance(routeType(enemy), stepIndex(enemy), stepResultValue(steps));
                if (!isFinishedState(next) && currentNodeId(routeType(next), stepIndex(next), false) == nodeId) {
                    threats++;
                    break;
                }
            }
        }
        return threats;
    }

    private boolean isNearFinish(int routeType, int stepIndex, boolean finished) {
        if (finished || routeType == ROUTE_HOME || stepIndex < 0) {
            return false;
        }
        return distanceToFinish(routeType, stepIndex) <= 3;
    }

    private boolean isCornerNode(int nodeId) {
        return nodeId == 0 || nodeId == 5 || nodeId == 10 || nodeId == 15 || nodeId == CENTER_NODE;
    }

    private int stepResultValue(int steps) {
        return switch (steps) {
            case -1 -> RESULT_BACK_DO;
            case 1 -> RESULT_DO;
            case 2 -> RESULT_GAE;
            case 3 -> RESULT_GEOL;
            case 4 -> RESULT_YUT;
            case 5 -> RESULT_MO;
            default -> RESULT_NONE;
        };
    }

    private void showWinner(String winner) {
        boolean playerWon = winner.contains("플레이어");
        if (playerWon) {
            playerWins++;
        } else {
            playerLosses++;
        }
        recordMatchResult(playerWon);
        int playerScore = finalScore(playerPieces, playerWon);
        int opponentScore = finalScore(aiPieces, !playerWon);
        playerTotalScore += playerScore;
        saveProfile();

        String scoreText = "점수  플레이어 " + playerScore + " : 상대 " + opponentScore;
        String message = winner + "\n" + scoreText + "\n완주한 말 1개당 10점, 승리 보너스 20점";
        throwButton.setEnabled(false);
        statusLabel.setText(winner + "  " + scoreText);
        throwLabel.setText(scoreText);

        JOptionPane.showMessageDialog(this, message, "게임 종료", JOptionPane.INFORMATION_MESSAGE);
    }

    private void enforceAspectRatio() {
        if (adjustingAspectRatio) {
            return;
        }

        Insets insets = getInsets();
        int frameWidth = getWidth();
        int frameHeight = getHeight();
        int contentWidth = Math.max(1, frameWidth - insets.left - insets.right);
        int contentHeight = Math.max(1, frameHeight - insets.top - insets.bottom);

        int deltaWidth = lastFrameSize == null ? 0 : Math.abs(frameWidth - lastFrameSize.width);
        int deltaHeight = lastFrameSize == null ? 0 : Math.abs(frameHeight - lastFrameSize.height);

        int targetContentWidth = contentWidth;
        int targetContentHeight = contentHeight;
        if (deltaWidth >= deltaHeight) {
            targetContentHeight = (int) Math.round(contentWidth / WINDOW_ASPECT_RATIO);
        } else {
            targetContentWidth = (int) Math.round(contentHeight * WINDOW_ASPECT_RATIO);
        }

        int targetFrameWidth = targetContentWidth + insets.left + insets.right;
        int targetFrameHeight = targetContentHeight + insets.top + insets.bottom;
        if (targetFrameWidth == frameWidth && targetFrameHeight == frameHeight) {
            return;
        }

        adjustingAspectRatio = true;
        setSize(targetFrameWidth, targetFrameHeight);
        adjustingAspectRatio = false;
    }

    private void layoutScaled() {
        int width = getContentPane().getWidth();
        int height = getContentPane().getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        double scale = Math.min(width / (double) BASE_WIDTH, height / (double) BASE_HEIGHT);
        int contentWidth = (int) Math.round(BASE_WIDTH * scale);
        int contentHeight = (int) Math.round(BASE_HEIGHT * scale);
        int offsetX = (width - contentWidth) / 2;
        int offsetY = (height - contentHeight) / 2;

        root.setBounds(offsetX, offsetY, contentWidth, contentHeight);

        int centerX = contentWidth / 2;
        int titleWidth = (int) Math.round(560 * scale);
        int compactTitleWidth = (int) Math.round(420 * scale);
        int textWidth = (int) Math.round(468 * scale);

        boolean menuScreen = currentScreen == SCREEN_MENU;
        boolean gameScreen = currentScreen == SCREEN_GAME;
        boolean rankingScreen = currentScreen == SCREEN_RANKING;
        boolean profileScreen = currentScreen == SCREEN_PROFILE;

        if (menuScreen) {
            titleLabel.setBounds((contentWidth - titleWidth) / 2, (int) Math.round(76 * scale), titleWidth, (int) Math.round(220 * scale));
        } else if (gameScreen) {
            titleLabel.setBounds((contentWidth - compactTitleWidth) / 2, (int) Math.round(16 * scale), compactTitleWidth, (int) Math.round(110 * scale));
        }

        statusLabel.setBounds((contentWidth - textWidth) / 2, (int) Math.round(128 * scale), textWidth, (int) Math.round(42 * scale));
        panelTitleLabel.setBounds((contentWidth - titleWidth) / 2, (int) Math.round(72 * scale), titleWidth, (int) Math.round(210 * scale));

        titleLabel.setVisible(menuScreen || gameScreen);
        statusLabel.setVisible(gameScreen);
        panelTitleLabel.setVisible(rankingScreen || profileScreen);

        startGameButton.setVisible(menuScreen);
        rankingButton.setVisible(menuScreen);
        profileButton.setVisible(menuScreen);

        rankingScroll.setVisible(rankingScreen);
        profileScroll.setVisible(profileScreen);
        backButton.setVisible(rankingScreen || profileScreen);
        gameMenuButton.setVisible(gameScreen);
        editNameButton.setVisible(profileScreen);

        girlButton.setVisible(gameScreen && awaitingSelection);
        boyButton.setVisible(gameScreen && awaitingSelection);
        boardView.setVisible(gameScreen);
        yutView.setVisible(gameScreen);
        throwLabel.setVisible(gameScreen);
        throwButton.setVisible(gameScreen);
        resetButton.setVisible(gameScreen);

        if (menuScreen) {
            int mainBtnWidth = (int) Math.round(320 * scale);
            int mainBtnHeight = (int) Math.round(72 * scale);
            int subBtnWidth = (int) Math.round(152 * scale);
            int subBtnHeight = (int) Math.round(60 * scale);
            int btnGap = (int) Math.round(16 * scale);
            int menuTop = (int) Math.round(520 * scale);

            startGameButton.setBounds((contentWidth - mainBtnWidth) / 2, menuTop, mainBtnWidth, mainBtnHeight);
            
            int subBtnY = menuTop + mainBtnHeight + (int) Math.round(24 * scale);
            rankingButton.setBounds(centerX - subBtnWidth - btnGap / 2, subBtnY, subBtnWidth, subBtnHeight);
            profileButton.setBounds(centerX + btnGap / 2, subBtnY, subBtnWidth, subBtnHeight);
            
        } else if (rankingScreen || profileScreen) {
            int panelWidth = (int) Math.round(456 * scale);
            int panelHeight = (int) Math.round(500 * scale);
            int panelX = (contentWidth - panelWidth) / 2;
            int panelY = (int) Math.round(258 * scale);

            rankingScroll.setBounds(panelX, panelY, panelWidth, panelHeight);
            profileScroll.setBounds(panelX, panelY, panelWidth, panelHeight);

            int buttonWidth = (int) Math.round(180 * scale);
            int buttonHeight = (int) Math.round(46 * scale);
            int buttonGap = (int) Math.round(14 * scale);
            int buttonY = panelY + panelHeight + (int) Math.round(18 * scale);

            if (profileScreen) {
                editNameButton.setBounds(centerX - buttonGap / 2 - buttonWidth, buttonY, buttonWidth, buttonHeight);
                backButton.setBounds(centerX + buttonGap / 2, buttonY, buttonWidth, buttonHeight);
            } else {
                backButton.setBounds((contentWidth - buttonWidth) / 2, buttonY, buttonWidth, buttonHeight);
            }
        } else {
            int choiceWidth = (int) Math.round(132 * scale);
            int choiceHeight = (int) Math.round(108 * scale);
            int choiceGap = (int) Math.round(20 * scale);
            int choiceY = (int) Math.round(176 * scale);
            updateChoiceButtonIcon(girlButton, GIRL, scale);
            updateChoiceButtonIcon(boyButton, BOY, scale);
            boyButton.setBounds(centerX - choiceGap / 2 - choiceWidth, choiceY, choiceWidth, choiceHeight);
            girlButton.setBounds(centerX + choiceGap / 2, choiceY, choiceWidth, choiceHeight);

            int fullWidth = (int) Math.round(470 * scale);
            int fullX = (contentWidth - fullWidth) / 2;
            int labelHeight = (int) Math.round(36 * scale);
            int yutHeight = (int) Math.round(92 * scale);
            int menuButtonWidth = (int) Math.round(112 * scale);
            int menuButtonHeight = (int) Math.round(44 * scale);
            int actionWidth = (int) Math.round(186 * scale);
            int actionHeight = (int) Math.round(48 * scale);
            int actionY = contentHeight - actionHeight - (int) Math.round(26 * scale);
            int yutY = actionY - yutHeight - (int) Math.round(16 * scale);
            int sectionGap = (int) Math.round(12 * scale);
            int infoY = yutY - labelHeight - sectionGap;

            int boardTopMinY = statusLabel.getY() + statusLabel.getHeight() + (int) Math.round(24 * scale);
            int boardBottomMaxY = infoY - sectionGap;
            double boardScale = Math.min(
                    scale,
                    Math.max(
                            0.0,
                            (boardBottomMaxY - boardTopMinY) / (double) (BOARD_BASE_SIZE + BOARD_TOP_SLOT_SPACE + BOARD_BOTTOM_SLOT_SPACE)
                    )
            );
            int boardSize = Math.max(1, (int) Math.round(BOARD_BASE_SIZE * boardScale));
            int boardX = (contentWidth - boardSize) / 2;
            int topSlotSpace = Math.max(0, (int) Math.round(BOARD_TOP_SLOT_SPACE * boardScale));
            int bottomSlotSpace = Math.max(0, (int) Math.round(BOARD_BOTTOM_SLOT_SPACE * boardScale));
            int boardViewHeight = boardSize + topSlotSpace + bottomSlotSpace;
            int preferredBoardViewY = (int) Math.round((324 - BOARD_TOP_SLOT_SPACE) * scale);
            int boardViewY = Math.max(boardTopMinY, Math.min(preferredBoardViewY, boardBottomMaxY - boardViewHeight));
            boardView.setBounds(boardX, boardViewY, boardSize, boardViewHeight);

            gameMenuButton.setBounds((int) Math.round(18 * scale), (int) Math.round(18 * scale), menuButtonWidth, menuButtonHeight);
            throwLabel.setBounds(fullX, infoY, fullWidth, labelHeight);
            yutView.setBounds((contentWidth - (int) Math.round(372 * scale)) / 2, yutY, (int) Math.round(372 * scale), yutHeight);
            throwButton.setBounds(centerX - actionWidth - (int) Math.round(16 * scale), actionY, actionWidth, actionHeight);
            resetButton.setBounds(centerX + (int) Math.round(16 * scale), actionY, actionWidth, actionHeight);
        }

        bringTextLayersToFront();
        revalidate();
        repaint();
    }

    private void paintBoard(Graphics2D g) {
        double[] transform = boardTransform();
        Rectangle bounds = new Rectangle((int) transform[0], (int) transform[1], (int) transform[2], (int) transform[3]);
        double scaleValue = transform[4];
        double translatedX = transform[5];
        double translatedY = transform[6];

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.translate(translatedX, translatedY);
        g2.scale(scaleValue, scaleValue);
        g2.translate(-bounds.x, -bounds.y);

        g2.setColor(new Color(255, 252, 247));
        g2.fill(new RoundRectangle2D.Double(bounds.x, bounds.y, bounds.width, bounds.height, 34, 34));
        g2.setColor(new Color(120, 94, 72));
        g2.setStroke(new BasicStroke(2.2f));
        g2.draw(new RoundRectangle2D.Double(bounds.x, bounds.y, bounds.width, bounds.height, 34, 34));

        g2.setColor(new Color(145, 117, 92));
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (int i = 0; i < OUTER_NODES.length - 1; i++) {
            g2.drawLine(OUTER_NODES[i].x, OUTER_NODES[i].y, OUTER_NODES[i + 1].x, OUTER_NODES[i + 1].y);
        }
        g2.drawLine(OUTER_NODES[OUTER_NODES.length - 1].x, OUTER_NODES[OUTER_NODES.length - 1].y, OUTER_NODES[0].x, OUTER_NODES[0].y);

        drawPolyline(g2, OUTER_NODES[10], DIAGONAL_FROM_TOP_LEFT[0], DIAGONAL_FROM_TOP_LEFT[1], CENTER);
        drawPolyline(g2, OUTER_NODES[15], DIAGONAL_FROM_TOP_RIGHT[0], DIAGONAL_FROM_TOP_RIGHT[1], CENTER);
        drawPolyline(g2, OUTER_NODES[5], DIAGONAL_FROM_BOTTOM_LEFT[0], DIAGONAL_FROM_BOTTOM_LEFT[1], CENTER);
        drawPolyline(g2, OUTER_NODES[0], DIAGONAL_FROM_BOTTOM_RIGHT[0], DIAGONAL_FROM_BOTTOM_RIGHT[1], CENTER);

        for (int i = 0; i < OUTER_NODES.length; i++) {
            boolean corner = i == 0 || i == 5 || i == 10 || i == 15;
            drawNode(g2, OUTER_NODES[i], corner ? 29 : 17, corner);
        }
        drawNode(g2, CENTER, 24, true);
        for (Point point : DIAGONAL_FROM_TOP_LEFT) {
            drawNode(g2, point, 17, false);
        }
        for (Point point : DIAGONAL_FROM_TOP_RIGHT) {
            drawNode(g2, point, 17, false);
        }
        for (Point point : DIAGONAL_FROM_BOTTOM_LEFT) {
            drawNode(g2, point, 17, false);
        }
        for (Point point : DIAGONAL_FROM_BOTTOM_RIGHT) {
            drawNode(g2, point, 17, false);
        }

        drawBoardPieces(g2, playerPieces, playerCharacter, playerMood, true, scaleValue);
        drawBoardPieces(g2, aiPieces, aiCharacter, aiMood, false, scaleValue);
        g2.setColor(TEXT_MAIN);
        g2.setFont(new Font("Malgun Gothic", Font.BOLD, 14));
        g2.drawString("출발", OUTER_NODES[0].x - 16, OUTER_NODES[0].y + 6);
        g2.dispose();

        Graphics2D overlay = (Graphics2D) g.create();
        overlay.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawMovementAnimation(overlay, translatedX, translatedY, scaleValue, bounds);
        drawSelectableHints(overlay);
        drawPendingMoveChoices(overlay);
        drawTeamPieces(overlay, playerPieces, playerCharacter, playerMood, true);
        drawTeamPieces(overlay, aiPieces, aiCharacter, aiMood, false);
        overlay.dispose();
    }

    private void drawBoardPieces(Graphics2D g2, Point[] pieces, int character, int mood, boolean playerSide, double boardScaleValue) {
        if (character < 0) {
            return;
        }

        Image image = loadCharacterImage(character, mood);
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < pieces.length; i++) {
            Point piece = pieces[i];
            if (isFinishedState(piece) || routeType(piece) == ROUTE_HOME || isAnimatingPiece(playerSide, i)) {
                continue;
            }
            int nodeId = currentNodeId(routeType(piece), stepIndex(piece), false);
            if (nodeId >= 0) {
                counts.put(nodeId, counts.getOrDefault(nodeId, 0) + 1);
            }
        }

        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            drawBoardPieceToken(g2, image, pointForNode(entry.getKey()), character, entry.getValue(), boardScaleValue);
        }
    }

    private void drawBoardPieceToken(Graphics2D g2, Image image, Point point, int character, int count, double boardScaleValue) {
        if (image == null) {
            return;
        }
        int tokenSize = Math.max(58, (int) Math.round(58 / Math.max(0.01, boardScaleValue)));
        drawPieceToken(g2, image, point.x, point.y, character, count, tokenSize);
    }

    private void drawSelectableHints(Graphics2D g2) {
        if (pendingSelectablePieces.isEmpty() || playerCharacter < 0) {
            return;
        }

        Color hintColor = characterColor(playerCharacter);
        for (int pieceIndex : pendingSelectablePieces) {
            Point point = clickablePointForPiece(playerPieces, pieceIndex);

            g2.setColor(new Color(hintColor.getRed(), hintColor.getGreen(), hintColor.getBlue(), 35));
            g2.fillOval(point.x - 36, point.y - 36, 72, 72);

            g2.setColor(new Color(hintColor.getRed(), hintColor.getGreen(), hintColor.getBlue(), 70));
            g2.fillOval(point.x - 28, point.y - 28, 56, 56);

            g2.setColor(hintColor);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(point.x - 28, point.y - 28, 56, 56);
        }
    }

    private void drawPendingMoveChoices(Graphics2D g2) {
        if (pendingMoveChoices.isEmpty()) {
            return;
        }

        g2.setFont(new Font("Malgun Gothic", Font.BOLD, 12));
        for (PendingMoveChoice moveChoice : pendingMoveChoices) {
            Point point = moveChoice.anchorPoint;
            g2.setColor(new Color(255, 236, 205, 90));
            g2.fillOval(point.x - 24, point.y - 24, 48, 48);
            g2.setColor(characterColor(playerCharacter));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(point.x - 22, point.y - 22, 44, 44);

            int badgeWidth = Math.max(72, g2.getFontMetrics().stringWidth(moveChoice.label) + 18);
            int badgeHeight = 28;
            int badgeX = point.x - badgeWidth / 2;
            int badgeY = Math.max(8, point.y - 48);
            moveChoice.hitArea = new Rectangle(badgeX, badgeY, badgeWidth, badgeHeight);

            g2.setColor(new Color(0, 0, 0, 24));
            g2.fillRoundRect(badgeX + 2, badgeY + 3, badgeWidth, badgeHeight, 18, 18);
            g2.setColor(new Color(255, 248, 240));
            g2.fillRoundRect(badgeX, badgeY, badgeWidth, badgeHeight, 18, 18);
            g2.setColor(characterColor(playerCharacter));
            g2.drawRoundRect(badgeX, badgeY, badgeWidth, badgeHeight, 18, 18);
            g2.setColor(TEXT_MAIN);
            g2.drawString(moveChoice.label, badgeX + (badgeWidth - g2.getFontMetrics().stringWidth(moveChoice.label)) / 2, badgeY + 18);
        }
    }

    private void drawMovementAnimation(Graphics2D g2, double translatedX, double translatedY, double scaleValue, Rectangle bounds) {
        if (!movementActive || movementCurrentPoint == null) {
            return;
        }

        Point boardPoint = movementCurrentPoint;
        int centerX = (int) Math.round(translatedX + (boardPoint.x - bounds.x) * scaleValue);
        int centerY = (int) Math.round(translatedY + (boardPoint.y - bounds.y) * scaleValue);
        Image image = loadCharacterImage(movementCharacter, movementMood);
        drawPieceToken(g2, image, centerX, centerY, movementCharacter, movementCount);
    }

    private void drawTeamPieces(Graphics2D g2, Point[] pieces, int character, int mood, boolean playerSide) {
        if (character < 0) {
            return;
        }

        Image image = loadCharacterImage(character, mood);
        for (int i = 0; i < pieces.length; i++) {
            Point piece = pieces[i];
            if (isFinishedState(piece) || routeType(piece) != ROUTE_HOME || isAnimatingPiece(playerSide, i)) {
                continue;
            }
            Point slot = rackSlotPoint(playerSide, i);
            Composite oldComposite = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER,
                    playerSide && pendingSelectablePieces.contains(i) ? 1f : 0.92f
            ));
            drawPieceToken(g2, image, slot.x, slot.y, character, 1, 58);
            g2.setComposite(oldComposite);
        }
    }

    private boolean isAnimatingPiece(boolean playerSide, int pieceIndex) {
        return movementActive
                && movementPlayerSide == playerSide
                && movementGroup.contains(pieceIndex);
    }

    private void drawPieceToken(Graphics2D g2, Image image, int centerX, int centerY, int character, int count) {
        drawPieceToken(g2, image, centerX, centerY, character, count, 58);
    }

    private void drawPieceToken(Graphics2D g2, Image image, int centerX, int centerY, int character, int count, int tokenSize) {
        if (image == null) {
            return;
        }

        Image scaled = scalePreserving(image, tokenSize, tokenSize);
        int width = scaled.getWidth(null);
        int height = scaled.getHeight(null);

        g2.setColor(new Color(0, 0, 0, 28));
        int shadowWidth = Math.max(24, (int) Math.round(tokenSize * 0.62));
        int shadowHeight = Math.max(8, (int) Math.round(tokenSize * 0.17));
        g2.fillOval(centerX - shadowWidth / 2, centerY + height / 2 - shadowHeight / 3, shadowWidth, shadowHeight);
        g2.drawImage(scaled, centerX - width / 2, centerY - height / 2, null);

        if (count > 1) {
            drawCounterBadge(g2, centerX + 20, centerY - 18, count, characterColor(character));
        }
    }

    private Color characterColor(int character) {
        return character == GIRL ? ACCENT_GIRL : ACCENT_BOY;
    }

    private void drawCounterBadge(Graphics2D g2, int centerX, int centerY, int value, Color color) {
        g2.setColor(new Color(255, 255, 255, 120));
        g2.fillOval(centerX - 13, centerY - 11, 26, 26);
        g2.setColor(color);
        g2.fillOval(centerX - 12, centerY - 12, 24, 24);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Malgun Gothic", Font.BOLD, 12));
        String text = String.valueOf(value);
        g2.drawString(text, centerX - (text.length() == 1 ? 4 : 7), centerY + 4);
    }

    private void paintYut(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int trayX = 8;
        int trayY = 14;
        int trayWidth = Math.max(1, yutView.getWidth() - 16);
        int trayHeight = Math.max(1, yutView.getHeight() - 20);

        g2.setColor(CARD_SHADOW);
        g2.fillRoundRect(trayX + 3, trayY + 5, trayWidth, trayHeight, 26, 26);

        g2.setColor(CARD_BG);
        g2.fillRoundRect(trayX, trayY, trayWidth, trayHeight, 26, 26);

        g2.setColor(CARD_BORDER);
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawRoundRect(trayX, trayY, trayWidth, trayHeight, 26, 26);

        int[] pattern = currentYutPattern;
        for (int i = 0; i < 4; i++) {
            int x = trayX + 20 + i * 82;
            int y = trayY + trayHeight / 2 - 13;
            if (!yutAnimating && lastResult == RESULT_NAK && i == 0) {
                y = trayY - 8;
                x = trayX + trayWidth - 62;
            }
            boolean front = (yutAnimating || lastResult != 0) && pattern[i] == 1;

            g2.setColor(new Color(0, 0, 0, 18));
            g2.fillRoundRect(x + 2, y + 4, 56, 26, 18, 18);

            if (front) {
                g2.setColor(new Color(232, 205, 166));
                g2.fillRoundRect(x, y, 56, 26, 18, 18);
                g2.setColor(new Color(148, 108, 70));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(x, y, 56, 26, 18, 18);
                g2.drawLine(x + 14, y + 6, x + 14, y + 20);
                g2.drawLine(x + 28, y + 6, x + 28, y + 20);
                g2.drawLine(x + 42, y + 6, x + 42, y + 20);
                if (i == SPECIAL_BACK_DO_YUT_INDEX) {
                    g2.fillOval(x + 24, y + 9, 8, 8);
                }
            } else {
                g2.setColor(new Color(188, 142, 99));
                g2.fillRoundRect(x, y, 56, 26, 18, 18);
                g2.setColor(new Color(124, 86, 56));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(x, y, 56, 26, 18, 18);
                g2.drawArc(x + 9, y + 7, 38, 11, 0, 180);
                g2.drawArc(x + 9, y + 12, 38, 7, 0, 180);
            }
        }

        g2.dispose();
    }

    private int sampleThrow(int[] patternOut) {
        int ticket = random.nextInt(17);
        int result;
        int[] pattern;

        if (ticket == 0) {
            result = RESULT_NAK;
            pattern = new int[]{1, 0, 0, 0};
        } else if (ticket == 1) {
            result = RESULT_BACK_DO;
            pattern = new int[]{1, 0, 0, 0};
        } else if (ticket <= 4) {
            result = RESULT_DO;
            pattern = new int[]{0, 0, 0, 1};
        } else if (ticket <= 10) {
            result = RESULT_GAE;
            pattern = new int[]{1, 1, 0, 0};
        } else if (ticket <= 14) {
            result = RESULT_GEOL;
            pattern = new int[]{1, 1, 1, 0};
        } else if (ticket == 15) {
            result = RESULT_YUT;
            pattern = new int[]{1, 1, 1, 1};
        } else {
            result = RESULT_MO;
            pattern = new int[]{0, 0, 0, 0};
        }

        System.arraycopy(pattern, 0, patternOut, 0, 4);
        return result;
    }

    private void drawPolyline(Graphics2D g2, Point... points) {
        for (int i = 0; i < points.length - 1; i++) {
            g2.drawLine(points[i].x, points[i].y, points[i + 1].x, points[i + 1].y);
        }
    }

    private void drawNode(Graphics2D g2, Point point, int radius, boolean doubleRing) {
        g2.setColor(Color.WHITE);
        g2.fillOval(point.x - radius, point.y - radius, radius * 2, radius * 2);
        g2.setColor(new Color(95, 73, 56));
        g2.setStroke(new BasicStroke(2.0f));
        g2.drawOval(point.x - radius, point.y - radius, radius * 2, radius * 2);
        if (doubleRing) {
            int inner = radius - 8;
            g2.drawOval(point.x - inner, point.y - inner, inner * 2, inner * 2);
        }
    }

    private Rectangle boardBounds() {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (Point point : OUTER_NODES) {
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
        }
        minX = Math.min(minX, CENTER.x);
        minY = Math.min(minY, CENTER.y);
        maxX = Math.max(maxX, CENTER.x);
        maxY = Math.max(maxY, CENTER.y);

        for (Point point : DIAGONAL_FROM_TOP_LEFT) {
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
        }
        for (Point point : DIAGONAL_FROM_TOP_RIGHT) {
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
        }
        for (Point point : DIAGONAL_FROM_BOTTOM_LEFT) {
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
        }
        for (Point point : DIAGONAL_FROM_BOTTOM_RIGHT) {
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
        }

        return new Rectangle(
                minX - BOARD_PADDING,
                minY - BOARD_PADDING,
                (maxX - minX) + BOARD_PADDING * 2,
                (maxY - minY) + BOARD_PADDING * 2
        );
    }

    private Point pointForNode(int nodeId) {
        if (nodeId >= 0 && nodeId < OUTER_NODES.length) {
            return OUTER_NODES[nodeId];
        }
        return switch (nodeId) {
            case CENTER_NODE -> CENTER;
            case TL_DIAGONAL_1 -> DIAGONAL_FROM_TOP_LEFT[0];
            case TL_DIAGONAL_2 -> DIAGONAL_FROM_TOP_LEFT[1];
            case TR_DIAGONAL_1 -> DIAGONAL_FROM_TOP_RIGHT[0];
            case TR_DIAGONAL_2 -> DIAGONAL_FROM_TOP_RIGHT[1];
            case BL_DIAGONAL_1 -> DIAGONAL_FROM_BOTTOM_LEFT[0];
            case BL_DIAGONAL_2 -> DIAGONAL_FROM_BOTTOM_LEFT[1];
            case BR_DIAGONAL_1 -> DIAGONAL_FROM_BOTTOM_RIGHT[0];
            case BR_DIAGONAL_2 -> DIAGONAL_FROM_BOTTOM_RIGHT[1];
            default -> CENTER;
        };
    }

    private Image loadCharacterImage(int character, int mood) {
        if (character < 0) {
            return null;
        }
        String key = character + ":" + mood;
        if (imageCache.containsKey(key)) {
            return imageCache.get(key);
        }
        String fileName = "images/" + CHARACTER_KEYS[character] + "_" + MOOD_SUFFIXES[mood] + ".png";
        try {
            BufferedImage image = ImageIO.read(new File(fileName));
            imageCache.put(key, image);
            return image;
        } catch (IOException ignored) {
            imageCache.put(key, null);
            return null;
        }
    }

    private Image scalePreserving(Image image, int maxWidth, int maxHeight) {
        int width = image.getWidth(null);
        int height = image.getHeight(null);
        if (width <= 0 || height <= 0) {
            return image;
        }
        double ratio = Math.min(maxWidth / (double) width, maxHeight / (double) height);
        int scaledWidth = Math.max(1, (int) Math.round(width * ratio));
        int scaledHeight = Math.max(1, (int) Math.round(height * ratio));
        return image.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
    }

    private static class AppMenuButton extends JButton {
        private final Color fillColor;
        private final Color textColor;

        public AppMenuButton(String text, Color fillColor, Color textColor) {
            super(text);
            this.fillColor = fillColor;
            this.textColor = textColor;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setForeground(textColor);
            setFont(new Font("Malgun Gothic", Font.BOLD, 20));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color drawColor;
            if (!isEnabled()) {
                drawColor = new Color(fillColor.getRed(), fillColor.getGreen(), fillColor.getBlue(), 130);
            } else if (getModel().isPressed()) {
                drawColor = fillColor.darker();
            } else if (getModel().isRollover()) {
                drawColor = brighten(fillColor, 15);
            } else {
                drawColor = fillColor;
            }

            g2.setColor(new Color(0, 0, 0, 25));
            g2.fillRoundRect(2, 6, getWidth() - 4, getHeight() - 6, BUTTON_RADIUS + 4, BUTTON_RADIUS + 4);

            g2.setColor(drawColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight() - 4, BUTTON_RADIUS + 4, BUTTON_RADIUS + 4);

            g2.setColor(new Color(255, 255, 255, 90));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 6, BUTTON_RADIUS + 4, BUTTON_RADIUS + 4);

            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        public void updateUI() {
            super.updateUI();
            setForeground(textColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
        }

        private static Color brighten(Color color, int amount) {
            return new Color(
                    Math.min(255, color.getRed() + amount),
                    Math.min(255, color.getGreen() + amount),
                    Math.min(255, color.getBlue() + amount),
                    color.getAlpha()
            );
        }
    }

    private static class AppButton extends JButton {
        private final Color fillColor;
        private final Color textColor;

        public AppButton(String text, Color fillColor, Color textColor) {
            super(text);
            this.fillColor = fillColor;
            this.textColor = textColor;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setForeground(textColor);
            setFont(new Font("Malgun Gothic", Font.BOLD, 16));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color drawColor;
            if (!isEnabled()) {
                drawColor = new Color(fillColor.getRed(), fillColor.getGreen(), fillColor.getBlue(), 130);
            } else if (getModel().isPressed()) {
                drawColor = fillColor.darker();
            } else if (getModel().isRollover()) {
                drawColor = brighten(fillColor, 10);
            } else {
                drawColor = fillColor;
            }

            g2.setColor(new Color(0, 0, 0, 18));
            g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 4, BUTTON_RADIUS, BUTTON_RADIUS);

            g2.setColor(drawColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight() - 2, BUTTON_RADIUS, BUTTON_RADIUS);

            g2.setColor(new Color(255, 255, 255, 84));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 5, BUTTON_RADIUS, BUTTON_RADIUS);

            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        public void updateUI() {
            super.updateUI();
            setForeground(textColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
        }

        private static Color brighten(Color color, int amount) {
            return new Color(
                    Math.min(255, color.getRed() + amount),
                    Math.min(255, color.getGreen() + amount),
                    Math.min(255, color.getBlue() + amount),
                    color.getAlpha()
            );
        }
    }

    private static final class AiMoveCandidate {
        private final int id;
        private final int pieceIndex;
        private final int result;
        private final Point forcedTargetState;
        private final String summary;

        private AiMoveCandidate(int id, int pieceIndex, int result, Point forcedTargetState, String summary) {
            this.id = id;
            this.pieceIndex = pieceIndex;
            this.result = result;
            this.forcedTargetState = forcedTargetState;
            this.summary = summary;
        }
    }

    private static final class PendingMoveChoice {
        private final int pieceIndex;
        private final int result;
        private final Point anchorPoint;
        private final Point forcedTargetState;
        private final String label;
        private Rectangle hitArea = new Rectangle();

        private PendingMoveChoice(int pieceIndex, int result, Point anchorPoint, Point forcedTargetState, String label) {
            this.pieceIndex = pieceIndex;
            this.result = result;
            this.anchorPoint = anchorPoint;
            this.forcedTargetState = forcedTargetState;
            this.label = label;
        }
    }
}
