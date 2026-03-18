/*
 * Decompiled with CFR 0.152.
 */
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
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
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;

public class Main
extends JFrame
implements MouseListener,
ComponentListener {
    private static final double WINDOW_ASPECT_RATIO = 0.5625;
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
    private static final String[] CHARACTER_KEYS = new String[]{"girl", "boy"};
    private static final String[] CHARACTER_NAMES = new String[]{"\uc18c\ub140", "\uc18c\ub144"};
    private static final String[] MOOD_SUFFIXES = new String[]{"basics", "happy", "sad"};
    private static final int RESULT_NONE = 0;
    private static final int RESULT_DO = 1;
    private static final int RESULT_GAE = 2;
    private static final int RESULT_GEOL = 3;
    private static final int RESULT_YUT = 4;
    private static final int RESULT_MO = 5;
    private static final int RESULT_BACK_DO = 6;
    private static final int RESULT_NAK = 7;
    private static final String[] RESULT_NAMES = new String[]{"", "\ub3c4", "\uac1c", "\uac78", "\uc737", "\ubaa8", "\ube7d\ub3c4", "\ub099"};
    private static final Point[] OUTER_NODES = new Point[]{new Point(408, 408), new Point(338, 408), new Point(269, 408), new Point(199, 408), new Point(130, 408), new Point(60, 408), new Point(60, 338), new Point(60, 269), new Point(60, 199), new Point(60, 130), new Point(60, 60), new Point(130, 60), new Point(199, 60), new Point(269, 60), new Point(338, 60), new Point(408, 60), new Point(408, 130), new Point(408, 199), new Point(408, 269), new Point(408, 338)};
    private static final Point CENTER = new Point(234, 234);
    private static final Point[] DIAGONAL_FROM_TOP_LEFT = new Point[]{new Point(118, 118), new Point(176, 176)};
    private static final Point[] DIAGONAL_FROM_TOP_RIGHT = new Point[]{new Point(350, 118), new Point(292, 176)};
    private static final Point[] DIAGONAL_FROM_BOTTOM_LEFT = new Point[]{new Point(118, 350), new Point(176, 292)};
    private static final Point[] DIAGONAL_FROM_BOTTOM_RIGHT = new Point[]{new Point(350, 350), new Point(292, 292)};
    private static final int[] OUTER_ROUTE = new int[]{0, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0};
    private static final int[] ROUTE_BR = new int[]{0, 31, 32, 24, 26, 25, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0};
    private static final int[] ROUTE_BL = new int[]{5, 29, 30, 24, 28, 27, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0};
    private static final int[] ROUTE_TL = new int[]{10, 25, 26, 24, 32, 31, 0};
    private static final int[] ROUTE_TR = new int[]{15, 27, 28, 24, 30, 29, 5, 4, 3, 2, 1, 0};
    private static final int[][] ROUTES = new int[][]{OUTER_ROUTE, ROUTE_BR, ROUTE_BL, ROUTE_TL, ROUTE_TR};
    private static final int BOARD_PADDING = 40;
    private static final int PIECE_SLOT_GAP = 80;
    private static final int BOARD_TOP_SLOT_SPACE = 112;
    private static final int BOARD_BOTTOM_SLOT_SPACE = 126;
    private static final int PIECE_SLOT_CLEARANCE = 18;
    private static final int YUT_ANIMATION_FRAMES = 10;
    private static final int YUT_ANIMATION_DELAY_MS = 90;
    private static final int MOVE_STEP_DELAY_MS = 240;
    private static final int TURN_FINISH_DELAY_MS = 700;
    private static final String DEFAULT_PLAYER_NAME = "\ud50c\ub808\uc774\uc5b4";
    private static final String PROFILE_FILE = "player_profile.properties";
    private static final String APP_LOG_FILE = "yutnori.log";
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
    private final Map<String, Image> imageCache = new LinkedHashMap<String, Image>();
    private final Point[] playerPieces = this.createPieces();
    private final Point[] aiPieces = this.createPieces();
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/responses";
    private static final String DEFAULT_OPENAI_MODEL = "gpt-4.1-mini";
    private static final String LOCAL_AI_PROPERTIES_FILE = "local_ai.properties";
    private final HttpClient aiHttpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
    private final JPanel root = new JPanel(null);
    private final JLabel titleLabel = new JLabel("\uc737\ub180\uc774", 0);
    private final JLabel statusLabel = new JLabel("\uce90\ub9ad\ud130\ub97c \uc120\ud0dd\ud558\uc138\uc694.", 0);
    private final JLabel throwLabel = new JLabel("\ucd5c\uadfc \uacb0\uacfc: \uc5c6\uc74c", 0);
    private final JLabel aiReasonLabel = new JLabel("", 0);
    private final JLabel panelTitleLabel = new JLabel("", 0);
    private final JButton girlButton = new JButton();
    private final JButton boyButton = new JButton();
    private final JButton throwButton = new AppButton("\uc737 \ub358\uc9c0\uae30", PRIMARY, Color.WHITE);
    private final JButton resetButton = new AppButton("\ub2e4\uc2dc \uc2dc\uc791", PRIMARY, Color.WHITE);
    private final JButton gameMenuButton = new AppMenuButton("\uba54\uc778", PRIMARY, Color.WHITE);
    private final JButton startGameButton = new AppMenuButton("\uac8c\uc784 \uc2dc\uc791", PRIMARY, Color.WHITE);
    private final JButton rankingButton = new AppMenuButton("\ub7ad\ud0b9", PRIMARY, Color.WHITE);
    private final JButton profileButton = new AppMenuButton("\ub0b4 \uc815\ubcf4", PRIMARY, Color.WHITE);
    private final JButton backButton = new AppButton("\ub4a4\ub85c", PRIMARY, Color.WHITE);
    private final JButton editNameButton = new AppButton("\uc774\ub984 \uc218\uc815", PRIMARY, Color.WHITE);
    private final JEditorPane rankingArea = new JEditorPane();
    private final JEditorPane profileArea = new JEditorPane();
    private final JScrollPane rankingScroll = new JScrollPane(this.rankingArea);
    private final JScrollPane profileScroll = new JScrollPane(this.profileArea);
    private final JComponent boardView = new JPanel(null){

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D graphics2D = (Graphics2D)graphics.create();
            Main.this.paintBoard(graphics2D);
            graphics2D.dispose();
        }
    };
    private final JComponent yutView = new JPanel(null){

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D graphics2D = (Graphics2D)graphics.create();
            Main.this.paintYut(graphics2D);
            graphics2D.dispose();
        }
    };
    private int playerCharacter = -1;
    private int aiCharacter = -1;
    private int playerMood = 0;
    private int aiMood = 0;
    private int lastResult;
    private int[] currentYutPattern = new int[4];
    private int[] resolvedYutPattern = new int[4];
    private boolean movementActive;
    private boolean movementPlayerSide;
    private int movementCharacter;
    private int movementMood;
    private List<Integer> movementGroup = new ArrayList<Integer>();
    private int movementCount;
    private Point movementCurrentPoint;
    private boolean awaitingSelection = true;
    private boolean playerTurn = true;
    private boolean busy;
    private boolean gameOver;
    private boolean adjustingAspectRatio;
    private boolean yutAnimating;
    private Dimension lastFrameSize;
    private int pendingSelectionResult = 0;
    private List<Integer> pendingSelectablePieces = new ArrayList<Integer>();
    private final Map<Integer, List<Integer>> pendingSelectableResults = new LinkedHashMap<Integer, List<Integer>>();
    private final List<PendingMoveChoice> pendingMoveChoices = new ArrayList<PendingMoveChoice>();
    private int pendingSelectedPieceIndex = -1;
    private final List<Integer> pendingTurnResults = new ArrayList<Integer>();
    private int throwsRemaining = 1;
    private int currentScreen = 0;
    private String playerName = "\ud50c\ub808\uc774\uc5b4";
    private int playerWins;
    private int playerLosses;
    private int playerTotalScore;
    private int playerBestWinStreak;
    private int playerCurrentWinStreak;
    private String recentMatchResults = "";
    private String openAiApiKey;
    private String openAiModel = "gpt-4.1-mini";
    private boolean aiFallbackNoticeShown;

    public static void main(String[] stringArray) {
        if (stringArray.length > 0) {
            if ("--self-test".equalsIgnoreCase(stringArray[0])) {
                Main.runSelfTests();
                return;
            }
            if ("--diag".equalsIgnoreCase(stringArray[0])) {
                Main.printDiagnostics();
                return;
            }
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            }
            catch (Exception exception) {
                // empty catch block
            }
            new Main().setVisible(true);
        });
    }

    public Main() {
        this.setTitle("\uc737\ub180\uc774 \ub300 \uc0c1\ub300");
        this.setDefaultCloseOperation(3);
        this.setResizable(true);
        JPanel jPanel = new JPanel(new BorderLayout()){

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D graphics2D = (Graphics2D)graphics.create();
                graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color color = Main.this.currentScreen == 1 ? GAME_BG_TOP : APP_BG_TOP;
                Color color2 = Main.this.currentScreen == 1 ? GAME_BG_BOTTOM : APP_BG_BOTTOM;
                GradientPaint gradientPaint = new GradientPaint(0.0f, 0.0f, color, 0.0f, this.getHeight(), color2);
                graphics2D.setPaint(gradientPaint);
                graphics2D.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 32, 32);
                graphics2D.setColor(new Color(255, 255, 255, 120));
                graphics2D.setStroke(new BasicStroke(1.5f));
                graphics2D.drawRoundRect(1, 1, this.getWidth() - 3, this.getHeight() - 3, 32, 32);
                graphics2D.setColor(new Color(255, 255, 255, 70));
                graphics2D.fillRoundRect(16, 16, Math.max(0, this.getWidth() - 32), Math.max(0, this.getHeight() - 32), 28, 28);
                graphics2D.dispose();
            }
        };
        this.setContentPane(jPanel);
        jPanel.setOpaque(false);
        this.root.setOpaque(false);
        this.boardView.setOpaque(false);
        this.yutView.setOpaque(false);
        jPanel.add((Component)this.root, "Center");
        this.configureFonts();
        this.configureTitleImage();
        this.configureInfoLabel(this.statusLabel, true);
        this.configureInfoLabel(this.throwLabel, false);
        this.configureInfoLabel(this.aiReasonLabel, false);
        this.configureChoiceButton(this.girlButton, 0);
        this.configureChoiceButton(this.boyButton, 1);
        this.configureActionButton(this.throwButton);
        this.configureActionButton(this.resetButton);
        this.configureActionButton(this.backButton);
        this.configureActionButton(this.editNameButton);
        this.configurePanelArea(this.rankingArea);
        this.configurePanelArea(this.profileArea);
        this.rankingScroll.setOpaque(false);
        this.rankingScroll.getViewport().setOpaque(false);
        this.rankingScroll.setVerticalScrollBarPolicy(21);
        this.rankingScroll.setHorizontalScrollBarPolicy(31);
        this.rankingScroll.setBorder(BorderFactory.createCompoundBorder(new LineBorder(CARD_BORDER, 1, true), BorderFactory.createEmptyBorder()));
        this.profileScroll.setOpaque(false);
        this.profileScroll.getViewport().setOpaque(false);
        this.profileScroll.setVerticalScrollBarPolicy(21);
        this.profileScroll.setHorizontalScrollBarPolicy(31);
        this.profileScroll.setBorder(BorderFactory.createCompoundBorder(new LineBorder(CARD_BORDER, 1, true), BorderFactory.createEmptyBorder()));
        this.girlButton.addActionListener(actionEvent -> this.chooseCharacter(0));
        this.boyButton.addActionListener(actionEvent -> this.chooseCharacter(1));
        this.throwButton.addActionListener(actionEvent -> this.handlePlayerThrow());
        this.resetButton.addActionListener(actionEvent -> this.resetGame());
        this.startGameButton.addActionListener(actionEvent -> this.startNewGame());
        this.rankingButton.addActionListener(actionEvent -> this.showRankingScreen());
        this.profileButton.addActionListener(actionEvent -> this.showProfileScreen());
        this.backButton.addActionListener(actionEvent -> this.showMenuScreen());
        this.gameMenuButton.addActionListener(actionEvent -> this.showMenuScreen());
        this.editNameButton.addActionListener(actionEvent -> this.editPlayerName());
        this.boardView.addMouseListener(this);
        this.root.add(this.titleLabel);
        this.root.add(this.statusLabel);
        this.root.add(this.panelTitleLabel);
        this.root.add(this.throwLabel);
        this.root.add(this.aiReasonLabel);
        this.root.add(this.girlButton);
        this.root.add(this.boyButton);
        this.root.add(this.startGameButton);
        this.root.add(this.rankingButton);
        this.root.add(this.profileButton);
        this.root.add(this.backButton);
        this.root.add(this.gameMenuButton);
        this.root.add(this.editNameButton);
        this.root.add(this.rankingScroll);
        this.root.add(this.profileScroll);
        this.root.add(this.boardView);
        this.root.add(this.yutView);
        this.root.add(this.throwButton);
        this.root.add(this.resetButton);
        this.bringTextLayersToFront();
        this.setPreferredSize(new Dimension(576, 1024));
        this.pack();
        this.setMinimumSize(new Dimension(450, 800));
        this.setLocationRelativeTo(null);
        this.lastFrameSize = this.getSize();
        this.addComponentListener(this);
        this.loadProfile();
        this.loadLocalAiConfig();
        this.showMenuScreen();
        this.layoutScaled();
    }

    private static void runSelfTests() {
        try {
            Main.assertCondition(OUTER_ROUTE[0] == 0 && OUTER_ROUTE[OUTER_ROUTE.length - 1] == 0, "outer route should start and end at node 0");
            Main.assertCondition(ROUTE_BR[3] == 24 && ROUTE_BL[3] == 24 && ROUTE_TL[3] == 24 && ROUTE_TR[3] == 24, "diagonal routes should meet at center");
            Main.assertCondition(RESULT_NAMES.length == 8, "result names length should be 8");
            Main.assertCondition(new File("images").isDirectory(), "images directory should exist");
            for (String string : CHARACTER_KEYS) {
                for (String string2 : MOOD_SUFFIXES) {
                    Main.assertCondition(new File("images/" + string + "_" + string2 + ".png").isFile(), "missing image: " + string + "_" + string2 + ".png");
                }
            }
            System.out.println("[SELF-TEST] PASS");
        }
        catch (IllegalStateException illegalStateException) {
            System.out.println("[SELF-TEST] FAIL: " + illegalStateException.getMessage());
            System.exit(1);
        }
    }

    private static void printDiagnostics() {
        System.out.println("cwd=" + new File(".").getAbsolutePath());
        System.out.println("profile=" + new File(PROFILE_FILE).getAbsolutePath());
        System.out.println("log=" + new File(APP_LOG_FILE).getAbsolutePath());
        System.out.println("images_dir=" + new File("images").isDirectory());
        System.out.println("openai_key_env=" + !System.getenv().getOrDefault("OPENAI_API_KEY", "").isBlank());
    }

    private static void assertCondition(boolean bl, String string) {
        if (!bl) {
            throw new IllegalStateException(string);
        }
    }

    @Override
    public void mouseClicked(MouseEvent mouseEvent) {
        if (mouseEvent.getSource() == this.boardView) {
            this.handleBoardClick(mouseEvent);
        }
    }

    @Override
    public void componentResized(ComponentEvent componentEvent) {
        this.enforceAspectRatio();
        this.layoutScaled();
        this.lastFrameSize = this.getSize();
    }

    @Override
    public void mousePressed(MouseEvent mouseEvent) {
    }

    @Override
    public void mouseReleased(MouseEvent mouseEvent) {
    }

    @Override
    public void mouseEntered(MouseEvent mouseEvent) {
    }

    @Override
    public void mouseExited(MouseEvent mouseEvent) {
    }

    @Override
    public void componentMoved(ComponentEvent componentEvent) {
    }

    @Override
    public void componentShown(ComponentEvent componentEvent) {
    }

    @Override
    public void componentHidden(ComponentEvent componentEvent) {
    }

    private void configureFonts() {
        this.titleLabel.setFont(new Font("Malgun Gothic", 1, 30));
        this.titleLabel.setForeground(TEXT_MAIN);
        this.statusLabel.setFont(new Font("Malgun Gothic", 1, 16));
        this.statusLabel.setForeground(TEXT_MAIN);
        this.throwLabel.setFont(new Font("Malgun Gothic", 0, 14));
        this.throwLabel.setForeground(TEXT_SUB);
        this.aiReasonLabel.setFont(new Font("Malgun Gothic", 0, 13));
        this.aiReasonLabel.setForeground(TEXT_SUB);
        this.panelTitleLabel.setFont(new Font("Malgun Gothic", 1, 24));
        this.panelTitleLabel.setForeground(TEXT_MAIN);
    }

    private void configureInfoLabel(JLabel jLabel, boolean bl) {
        jLabel.setOpaque(true);
        jLabel.setBackground(bl ? new Color(255, 246, 234) : new Color(255, 250, 244));
        jLabel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(bl ? new Color(217, 165, 119) : new Color(229, 214, 196), 1, true), BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        jLabel.setForeground(bl ? TEXT_MAIN : new Color(101, 73, 51));
    }

    private void bringTextLayersToFront() {
        this.root.setComponentZOrder(this.panelTitleLabel, 0);
        this.root.setComponentZOrder(this.titleLabel, 1);
        this.root.setComponentZOrder(this.statusLabel, 2);
        this.root.setComponentZOrder(this.throwLabel, 3);
        this.root.setComponentZOrder(this.aiReasonLabel, 4);
    }

    private void configureTitleImage() {
        this.titleLabel.setVerticalAlignment(0);
        this.titleLabel.setHorizontalAlignment(0);
        this.setMainTitleImage(false);
    }

    private void setMainTitleImage(boolean bl) {
        this.titleLabel.setText("");
        this.titleLabel.setIcon(this.loadImageIcon("images/yutnori.png", bl ? 360 : 560, bl ? 150 : 280));
        if (this.titleLabel.getIcon() == null) {
            this.titleLabel.setText("\uc737\ub180\uc774");
        }
    }

    private void setPanelHeaderImage(String string, String string2) {
        this.panelTitleLabel.setText("");
        this.panelTitleLabel.setIcon(this.loadImageIcon("images/" + string, 560, 240));
        if (this.panelTitleLabel.getIcon() == null) {
            this.panelTitleLabel.setText(string2);
        }
    }

    private ImageIcon loadImageIcon(String string, int n, int n2) {
        try {
            BufferedImage bufferedImage = ImageIO.read(new File(string));
            if (bufferedImage == null) {
                return null;
            }
            return new ImageIcon(this.scalePreserving(bufferedImage, n, n2));
        }
        catch (IOException iOException) {
            return null;
        }
    }

    private void configureChoiceButton(JButton jButton, int n) {
        jButton.setFocusPainted(false);
        jButton.setFont(new Font("Malgun Gothic", 1, 13));
        jButton.setHorizontalTextPosition(0);
        jButton.setVerticalTextPosition(3);
        jButton.setBorder(BorderFactory.createEmptyBorder());
        jButton.setContentAreaFilled(false);
        jButton.setOpaque(false);
        jButton.setMargin(new Insets(0, 0, 0, 0));
        jButton.setIconTextGap(4);
        jButton.setText(CHARACTER_NAMES[n]);
        jButton.setForeground(TEXT_MAIN);
        jButton.setToolTipText(CHARACTER_NAMES[n]);
        jButton.setCursor(new Cursor(12));
        this.updateChoiceButtonIcon(jButton, n, 1.0);
        jButton.setUI(new BasicButtonUI(this){

            @Override
            public void paint(Graphics graphics, JComponent jComponent) {
                Graphics2D graphics2D = (Graphics2D)graphics.create();
                graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                AbstractButton abstractButton = (AbstractButton)jComponent;
                graphics2D.setColor(new Color(0, 0, 0, 16));
                graphics2D.fillRoundRect(4, 8, jComponent.getWidth() - 8, jComponent.getHeight() - 10, 24, 24);
                graphics2D.setColor(abstractButton.getModel().isRollover() ? new Color(255, 255, 255, 240) : new Color(255, 253, 250, 228));
                graphics2D.fillRoundRect(0, 0, jComponent.getWidth(), jComponent.getHeight() - 4, 24, 24);
                graphics2D.setColor(CARD_BORDER);
                graphics2D.drawRoundRect(0, 0, jComponent.getWidth() - 1, jComponent.getHeight() - 5, 24, 24);
                graphics2D.dispose();
                super.paint(graphics, jComponent);
            }
        });
    }

    private void updateChoiceButtonIcon(JButton jButton, int n, double d) {
        Image image = this.loadCharacterImage(n, 0);
        if (image == null) {
            jButton.setIcon(null);
            return;
        }
        int n2 = Math.max(56, (int)Math.round(72.0 * d));
        jButton.setIcon(new ImageIcon(this.scalePreserving(image, n2, n2)));
    }

    private void configureActionButton(JButton jButton) {
        jButton.setFocusPainted(false);
        jButton.setFont(new Font("Malgun Gothic", 1, 16));
        jButton.setMargin(new Insets(0, 0, 0, 0));
    }

    private void configurePanelArea(JEditorPane jEditorPane) {
        jEditorPane.setEditable(false);
        jEditorPane.setFocusable(false);
        jEditorPane.setContentType("text/html");
        jEditorPane.setOpaque(false);
        jEditorPane.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
    }

    private Point[] createPieces() {
        Point[] pointArray = new Point[4];
        for (int i = 0; i < 4; ++i) {
            pointArray[i] = this.statePoint(-1, -1);
        }
        return pointArray;
    }

    private Point statePoint(int n, int n2) {
        return new Point(n, n2);
    }

    private int routeType(Point point) {
        return point.x;
    }

    private int stepIndex(Point point) {
        return point.y;
    }

    private boolean isFinishedState(Point point) {
        return point.y == -2;
    }

    private void setState(Point point, int n, int n2) {
        point.x = n;
        point.y = n2;
    }

    private Point stateValue(int n, int n2, boolean bl) {
        return this.statePoint(n, bl ? -2 : n2);
    }

    private void loadProfile() {
        Properties properties = new Properties();
        File file = new File(PROFILE_FILE);
        if (!file.exists()) {
            return;
        }
        try (InputStreamReader inputStreamReader = new InputStreamReader((InputStream)new FileInputStream(file), StandardCharsets.UTF_8);){
            properties.load(inputStreamReader);
            this.playerName = properties.getProperty("name", DEFAULT_PLAYER_NAME).trim();
            if (this.playerName.isEmpty()) {
                this.playerName = DEFAULT_PLAYER_NAME;
            }
            this.playerWins = Integer.parseInt(properties.getProperty("wins", "0"));
            this.playerLosses = Integer.parseInt(properties.getProperty("losses", "0"));
            this.playerTotalScore = Integer.parseInt(properties.getProperty("totalScore", "0"));
            this.playerBestWinStreak = Integer.parseInt(properties.getProperty("bestWinStreak", "0"));
            this.playerCurrentWinStreak = Integer.parseInt(properties.getProperty("currentWinStreak", "0"));
            this.recentMatchResults = properties.getProperty("recentMatchResults", "");
        }
        catch (IOException | NumberFormatException exception) {
            this.logSystem("\ud504\ub85c\ud544 \ub85c\ub4dc \uc2e4\ud328", exception);
            this.playerName = DEFAULT_PLAYER_NAME;
            this.playerWins = 0;
            this.playerLosses = 0;
            this.playerTotalScore = 0;
            this.playerBestWinStreak = 0;
            this.playerCurrentWinStreak = 0;
            this.recentMatchResults = "";
        }
    }

    private void saveProfile() {
        Properties properties = new Properties();
        properties.setProperty("name", this.playerName);
        properties.setProperty("wins", String.valueOf(this.playerWins));
        properties.setProperty("losses", String.valueOf(this.playerLosses));
        properties.setProperty("totalScore", String.valueOf(this.playerTotalScore));
        properties.setProperty("bestWinStreak", String.valueOf(this.playerBestWinStreak));
        properties.setProperty("currentWinStreak", String.valueOf(this.playerCurrentWinStreak));
        properties.setProperty("recentMatchResults", this.recentMatchResults);
        try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter((OutputStream)new FileOutputStream(PROFILE_FILE), StandardCharsets.UTF_8);){
            properties.store(outputStreamWriter, "Yutnori profile");
        }
        catch (IOException iOException) {
            this.logSystem("\ud504\ub85c\ud544 \uc800\uc7a5 \uc2e4\ud328", iOException);
        }
    }

    private void loadLocalAiConfig() {
        this.openAiApiKey = System.getenv("OPENAI_API_KEY");
        this.openAiModel = System.getenv().getOrDefault("OPENAI_MODEL", DEFAULT_OPENAI_MODEL);
        File file = new File(LOCAL_AI_PROPERTIES_FILE);
        if (!file.isFile()) {
            return;
        }
        Properties properties = new Properties();
        try (InputStreamReader inputStreamReader = new InputStreamReader((InputStream)new FileInputStream(file), StandardCharsets.UTF_8);){
            properties.load(inputStreamReader);
            String string = properties.getProperty("openai.api.key", "").trim();
            String string2 = properties.getProperty("openai.model", "").trim();
            if (!string.isEmpty()) {
                this.openAiApiKey = string;
            }
            if (!string2.isEmpty()) {
                this.openAiModel = string2;
            }
        }
        catch (IOException iOException) {
            this.logSystem("\ub85c\uceec AI \uc124\uc815 \ub85c\ub4dc \uc2e4\ud328", iOException);
        }
    }

    private void editPlayerName() {
        String string = JOptionPane.showInputDialog(this, "\uc0ac\uc6a9\ud560 \uc774\ub984\uc744 \uc785\ub825\ud558\uc138\uc694.", this.playerName);
        if (string == null) {
            return;
        }
        String string2 = string.trim();
        if (string2.isEmpty()) {
            JOptionPane.showMessageDialog(this, "\uc774\ub984\uc740 \ube44\uc6cc\ub458 \uc218 \uc5c6\uc2b5\ub2c8\ub2e4.");
            return;
        }
        if (string2.length() > 12) {
            JOptionPane.showMessageDialog(this, "\uc774\ub984\uc740 12\uc790 \uc774\ud558\ub85c \uc785\ub825\ud558\uc138\uc694.");
            return;
        }
        this.playerName = string2;
        this.saveProfile();
        this.profileArea.setText(this.buildProfileHtmlV2());
        this.profileArea.setCaretPosition(0);
        this.rankingArea.setText(this.buildRankingHtmlV3());
        this.rankingArea.setCaretPosition(0);
    }

    private void startNewGame() {
        this.currentScreen = 1;
        this.setMainTitleImage(true);
        this.resetGame();
        this.layoutScaled();
    }

    private void showMenuScreen() {
        this.currentScreen = 0;
        this.setMainTitleImage(false);
        this.statusLabel.setText("");
        this.throwLabel.setText("");
        this.setAiReasonText("");
        this.layoutScaled();
        this.boardView.repaint();
        this.yutView.repaint();
    }

    private void showRankingScreen() {
        this.currentScreen = 2;
        this.setPanelHeaderImage("ranking.png", "\ub7ad\ud0b9");
        this.rankingArea.setText(this.buildRankingHtmlV3());
        this.rankingArea.setCaretPosition(0);
        this.layoutScaled();
    }

    private void showProfileScreen() {
        this.currentScreen = 3;
        this.setPanelHeaderImage("profile.png", "\ub0b4 \uc815\ubcf4");
        this.profileArea.setText(this.buildProfileHtmlV2());
        this.profileArea.setCaretPosition(0);
        this.layoutScaled();
    }

    private String buildRankingHtml() {
        List<String[]> list = this.rankingEntries();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:4px;'>").append("<div style='background:#f8eee1; border:1px solid #ecd9c4; border-radius:18px; padding:14px 16px; margin-bottom:12px;'>").append("<div style='font-size:13px; color:#8b6c52;'>\uc2b9\ub9ac \uc218 \uae30\uc900 \ub7ad\ud0b9</div>").append("<div style='font-size:25px; font-weight:700; color:#342318; margin-top:6px;'>\uc774\ubc88 \uc2dc\uc98c \uc21c\uc704\ud45c</div>").append("</div>");
        for (int i = 0; i < list.size(); ++i) {
            String[] stringArray = list.get(i);
            boolean bl = this.playerName.equals(stringArray[0]);
            stringBuilder.append("<div style='background:").append(bl ? "#fff4e8" : "#ffffff").append("; border:1px solid ").append(bl ? "#e2b98e" : "#eee1d2").append("; border-radius:16px; padding:12px 14px; margin-bottom:10px;'>").append("<div style='display:flex; justify-content:space-between; align-items:center;'>").append("<span style='font-size:19px; font-weight:700; color:#5d3518;'>#").append(i + 1).append("</span>").append("<span style='font-size:13px; color:#9a7a5d;'>").append(bl ? "\ub0b4 \uae30\ub85d" : "\ub3c4\uc804\uc790").append("</span></div>").append("<div style='font-size:19px; font-weight:700; color:#3d2412; margin-top:4px;'>").append(stringArray[0]).append("</div>").append("<div style='margin-top:8px; font-size:14px; color:#725842;'>\uc2b9 ").append(stringArray[1]).append(" \u00b7 \ud328 ").append(stringArray[2]).append(" \u00b7 \ub204\uc801 \uc810\uc218 ").append(stringArray[3]).append("</div></div>");
        }
        stringBuilder.append("</body></html>");
        return stringBuilder.toString();
    }

    private String buildProfileHtml() {
        int n;
        List<String[]> list = this.rankingEntries();
        int n2 = 1;
        for (n = 0; n < list.size(); ++n) {
            if (!this.playerName.equals(list.get(n)[0])) continue;
            n2 = n + 1;
            break;
        }
        int n3 = (n = this.playerWins + this.playerLosses) == 0 ? 0 : (int)Math.round((double)this.playerWins * 100.0 / (double)n);
        return "<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:6px;'><div style='background:#f8eee1; border:1px solid #ecd9c4; border-radius:22px; padding:18px 20px; margin-bottom:16px;'><div style='font-size:13px; color:#8b6c52;'>\ud50c\ub808\uc774 \uae30\ub85d \uc694\uc57d</div><div style='font-size:25px; font-weight:700; color:#342318; margin-top:6px;'>" + this.playerName + "</div></div>" + this.profileStatCard("\ud604\uc7ac \uc21c\uc704", n2 + "\uc704", "#fff4e8") + this.profileStatCard("\uc2b9\ub9ac", String.valueOf(this.playerWins), "#ffffff") + this.profileStatCard("\ud328\ubc30", String.valueOf(this.playerLosses), "#ffffff") + this.profileStatCard("\uc2b9\ub960", n3 + "%", "#ffffff") + this.profileStatCard("\ub204\uc801 \uc810\uc218", String.valueOf(this.playerTotalScore), "#fff8f1") + "</body></html>";
    }

    private String profileStatCard(String string, String string2, String string3) {
        return "<div style='background:" + string3 + "; border:1px solid #eee1d2; border-radius:20px; padding:16px 18px; margin-bottom:12px;'><div style='font-size:13px; color:#8b6c52;'>" + string + "</div><div style='font-size:28px; font-weight:700; color:#342318; margin-top:6px;'>" + string2 + "</div></div>";
    }

    private List<String[]> rankingEntries() {
        ArrayList<String[]> arrayList = new ArrayList<String[]>();
        arrayList.add(new String[]{this.playerName, String.valueOf(this.playerWins), String.valueOf(this.playerLosses), String.valueOf(this.playerTotalScore)});
        arrayList.add(new String[]{"\ubbfc\uc218", "12", "5", "210"});
        arrayList.add(new String[]{"\uc11c\uc5f0", "9", "4", "170"});
        arrayList.add(new String[]{"\uc9c0\ud6c8", "7", "6", "135"});
        arrayList.add(new String[]{"\ud558\ub9b0", "5", "3", "100"});
        arrayList.sort(Comparator.comparingInt(stringArray -> Integer.parseInt(stringArray[3])).reversed().thenComparing(Comparator.comparingInt(stringArray -> Integer.parseInt(stringArray[1])).reversed()).thenComparing(stringArray -> stringArray[0]));
        return arrayList;
    }

    private String buildRankingHtmlV2() {
        List<String[]> list = this.rankingEntries();
        int n = 0;
        int n2 = 0;
        for (String[] stringArray : list) {
            n += Integer.parseInt(stringArray[1]);
            n2 += Integer.parseInt(stringArray[3]);
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:8px 6px 4px 6px;'>").append("<div style='background:#f5e3cc; border:1px solid #e0bb92; border-radius:24px; padding:18px 20px; margin-bottom:14px;'>").append("<div style='font-size:12px; letter-spacing:1px; color:#8b6c52;'>SEASON RANKING</div>").append("<div style='font-size:27px; font-weight:700; color:#382214; margin-top:6px;'>\uc737\ud310 \ub9ac\ub354\ubcf4\ub4dc</div>").append("<div style='font-size:13px; color:#7a5c43; margin-top:6px;'>\uc2b9\uc218 \uc6b0\uc120, \ub3d9\ub960\uc774\uba74 \ub204\uc801 \uc810\uc218\ub85c \uc815\ub82c</div>").append("<table style='width:100%; margin-top:14px; border-collapse:separate; border-spacing:8px 0;'><tr>").append(this.summaryCellV2("\ucc38\uac00", list.size() + "\uba85")).append(this.summaryCellV2("\ucd1d \uc2b9\ub9ac", n + "\uc2b9")).append(this.summaryCellV2("\ub204\uc801 \uc810\uc218", n2 + "\uc810")).append("</tr></table></div>");
        for (int i = 0; i < list.size(); ++i) {
            String[] stringArray = list.get(i);
            boolean bl = this.playerName.equals(stringArray[0]);
            String string = i == 0 ? "#c98a2f" : (i == 1 ? "#aea39d" : (i == 2 ? "#b77b4b" : "#f1e3d3"));
            String string2 = i < 3 ? "#fffdf8" : "#6d4d35";
            stringBuilder.append("<div style='background:").append(bl ? "#fff1dc" : "#fffdfa").append("; border:1px solid ").append(bl ? "#ddb17c" : "#eadccc").append("; border-radius:20px; padding:12px 14px; margin-bottom:10px;'>").append("<table style='width:100%; border-collapse:collapse;'><tr>").append("<td style='width:48px; vertical-align:top;'>").append("<table style='width:38px; height:38px; border-collapse:collapse; background:").append(string).append("; color:").append(string2).append("; border-radius:50%;'><tr><td align='center' valign='middle' style='font-size:16px; font-weight:700;'>").append(i + 1).append("</td></tr></table></td>").append("<td style='vertical-align:top;'>").append("<div style='font-size:19px; font-weight:700; color:#3d2412;'>").append(stringArray[0]).append("</div>").append("<div style='font-size:12px; color:#9a7a5d; margin-top:2px;'>").append(bl ? "\ub0b4 \uc804\uc801" : "\ub3c4\uc804\uc790").append("</div>").append("<div style='margin-top:10px;'>").append(this.statChipV2("\uc2b9 ", stringArray[1], "#fff8ef")).append(this.statChipV2("\ud328 ", stringArray[2], "#f8f0e9")).append(this.statChipV2("\uc810", stringArray[3], "#f4ebe3")).append("</div></td>").append("</tr></table></div>");
        }
        stringBuilder.append("</body></html>");
        return stringBuilder.toString();
    }

    private String buildRankingHtmlV3() {
        List<String[]> list = this.rankingEntries();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:8px 6px 4px 6px;'>");
        for (int i = 0; i < list.size(); ++i) {
            String[] stringArray = list.get(i);
            boolean bl = this.playerName.equals(stringArray[0]);
            String string = i == 0 ? "#c98a2f" : (i == 1 ? "#8f857f" : (i == 2 ? "#b77b4b" : "#8a6a4f"));
            stringBuilder.append("<div style='background:").append(bl ? "#fff1dc" : "#fffdfa").append("; border:1px solid ").append(bl ? "#ddb17c" : "#eadccc").append("; border-radius:20px; padding:12px 14px; margin-bottom:10px;'>").append("<table style='width:100%; border-collapse:collapse;'><tr>").append("<td style='width:48px; vertical-align:top; text-align:center;'>").append("<div style='font-size:28px; font-weight:700; color:").append(string).append("; line-height:34px;'>").append(this.rankBadgeText(i + 1)).append("</div></td>").append("<td style='vertical-align:top;'>").append("<div style='font-size:19px; font-weight:700; color:#3d2412;'>").append(stringArray[0]).append("</div>").append("<div style='margin-top:10px;'>").append(this.statChipV2("\uc2b9 ", stringArray[1], "#fff8ef")).append(this.statChipV2("\ud328 ", stringArray[2], "#f8f0e9")).append(this.statChipV2("\uc810", stringArray[3], "#f4ebe3")).append("</div></td>").append("</tr></table></div>");
        }
        stringBuilder.append("</body></html>");
        return stringBuilder.toString();
    }

    private String rankBadgeText(int n) {
        return switch (n) {
            case 1 -> "\u2460";
            case 2 -> "\u2461";
            case 3 -> "\u2462";
            case 4 -> "\u2463";
            case 5 -> "\u2464";
            case 6 -> "\u2465";
            case 7 -> "\u2466";
            case 8 -> "\u2467";
            case 9 -> "\u2468";
            case 10 -> "\u2469";
            default -> String.valueOf(n);
        };
    }

    private String buildProfileHtmlV2() {
        int n;
        List<String[]> list = this.rankingEntries();
        int n2 = 1;
        for (n = 0; n < list.size(); ++n) {
            if (!this.playerName.equals(list.get(n)[0])) continue;
            n2 = n + 1;
            break;
        }
        int n3 = (n = this.playerWins + this.playerLosses) == 0 ? 0 : (int)Math.round((double)this.playerWins * 100.0 / (double)n);
        int n4 = n == 0 ? 0 : (int)Math.round((double)this.playerTotalScore / (double)n);
        return "<html><body style='font-family:Malgun Gothic; background:#fffdfa; color:#342318; padding:8px 6px 4px 6px;'><div style='background:#f4e2cb; border:1px solid #e0bc93; border-radius:24px; padding:20px 22px; margin-bottom:14px;'><div style='font-size:12px; letter-spacing:1px; color:#8b6c52;'>PLAYER PROFILE</div><div style='font-size:28px; font-weight:700; color:#342318; margin-top:6px;'>" + this.playerName + "</div><div style='font-size:13px; color:#7e6147; margin-top:6px;'>\uc9c0\uae08\uae4c\uc9c0 \uc313\uc544\uc628 \uc737\ud310 \uae30\ub85d \uc694\uc57d</div><table style='width:100%; margin-top:14px; border-collapse:separate; border-spacing:8px 0;'><tr>" + this.summaryCellV2("\ud604\uc7ac \uc21c\uc704", n2 + "\uc704") + this.summaryCellV2("\ucd1d \uacbd\uae30", n + "\ud310") + this.summaryCellV2("\uc2b9\ub960", n3 + "%") + "</tr></table></div><table style='width:100%; border-collapse:separate; border-spacing:0 10px;'><tr><td style='width:50%; padding-right:6px;'>" + this.profileStatCardV2("\uc2b9\ub9ac", String.valueOf(this.playerWins), "#fff8ef", "#bb6a34") + "</td><td style='width:50%; padding-left:6px;'>" + this.profileStatCardV2("\ud328\ubc30", String.valueOf(this.playerLosses), "#f8f1ea", "#8c725e") + "</td></tr><tr><td style='width:50%; padding-right:6px;'>" + this.profileStatCardV2("\ud3c9\uade0 \uc810\uc218", n4 + "\uc810", "#fff3e4", "#9e5b22") + "</td><td style='width:50%; padding-left:6px;'>" + this.profileStatCardV2("\ucd5c\uace0 \uc5f0\uc2b9", this.playerBestWinStreak + "\uc5f0\uc2b9", "#f4ece4", "#6f4a2a") + "</td></tr></table><div style='background:#fff9f3; border:1px solid #eedfce; border-radius:20px; padding:14px 16px; margin-top:8px;'><div style='font-size:12px; color:#8b6c52;'>\ucd5c\uadfc 5\uacbd\uae30</div><div style='margin-top:10px;'>" + this.formatRecentResultsHtml() + "</div><div style='font-size:13px; color:#7a5c43; margin-top:10px;'>" + this.playerWins + "\uc2b9 " + this.playerLosses + "\ud328 " + this.playerTotalScore + "\uc810</div></div></body></html>";
    }

    private String profileStatCardV2(String string, String string2, String string3, String string4) {
        return "<div style='background:" + string3 + "; border:1px solid #ead9c6; border-radius:20px; padding:14px 16px;'><div style='font-size:12px; color:#8b6c52;'>" + string + "</div><div style='font-size:29px; font-weight:700; color:#342318; margin-top:6px;'>" + string2 + "</div><div style='height:4px; background:" + string4 + "; border-radius:4px; margin-top:10px;'></div></div>";
    }

    private String summaryCellV2(String string, String string2) {
        return "<td style='background:#fff9f2; border:1px solid #ead8c4; border-radius:16px; padding:10px 8px; text-align:center;'><div style='font-size:11px; color:#8b6c52;'>" + string + "</div><div style='font-size:16px; font-weight:700; color:#3f2918; margin-top:4px;'>" + string2 + "</div></td>";
    }

    private String statChipV2(String string, String string2, String string3) {
        return "<span style='display:inline-block; margin-right:6px; margin-bottom:4px; background:" + string3 + "; border:1px solid #ead8c6; border-radius:999px; padding:4px 9px; font-size:12px; color:#6f533d;'><b style='color:#3d2412;'>" + string2 + "</b>" + string + "</span>";
    }

    private String formatRecentResultsHtml() {
        if (this.recentMatchResults == null || this.recentMatchResults.isEmpty()) {
            return "<span style='font-size:13px; color:#8b6c52;'>\uae30\ub85d \uc5c6\uc74c</span>";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < this.recentMatchResults.length(); ++i) {
            char c = this.recentMatchResults.charAt(i);
            boolean bl = c == 'W';
            stringBuilder.append("<span style='display:inline-block; min-width:30px; text-align:center; margin-right:6px; ").append("background:").append(bl ? "#ffe7cb" : "#f1e7df").append("; color:").append(bl ? "#9b541f" : "#7b6555").append("; border:1px solid ").append(bl ? "#e3b27e" : "#ddcec1").append("; border-radius:999px; padding:5px 0; font-size:12px; font-weight:700;'>").append(bl ? "\uc2b9" : "\ud328").append("</span>");
        }
        return stringBuilder.toString();
    }

    private void recordMatchResult(boolean bl) {
        this.playerCurrentWinStreak = bl ? this.playerCurrentWinStreak + 1 : 0;
        this.playerBestWinStreak = Math.max(this.playerBestWinStreak, this.playerCurrentWinStreak);
        this.recentMatchResults = (this.recentMatchResults == null ? "" : this.recentMatchResults) + (bl ? "W" : "L");
        if (this.recentMatchResults.length() > 5) {
            this.recentMatchResults = this.recentMatchResults.substring(this.recentMatchResults.length() - 5);
        }
    }

    private void resetGame() {
        for (Point point : this.playerPieces) {
            this.setState(point, -1, -1);
        }
        for (Point point : this.aiPieces) {
            this.setState(point, -1, -1);
        }
        this.playerCharacter = -1;
        this.aiCharacter = -1;
        this.playerMood = 0;
        this.aiMood = 0;
        this.lastResult = 0;
        this.currentYutPattern = new int[4];
        this.resolvedYutPattern = new int[4];
        this.movementActive = false;
        this.movementGroup.clear();
        this.movementCurrentPoint = null;
        this.pendingSelectionResult = 0;
        this.pendingSelectablePieces.clear();
        this.pendingTurnResults.clear();
        this.awaitingSelection = true;
        this.playerTurn = true;
        this.throwsRemaining = 1;
        this.busy = false;
        this.gameOver = false;
        this.yutAnimating = false;
        this.statusLabel.setText("\uce90\ub9ad\ud130\ub97c \uc120\ud0dd\ud558\uc138\uc694.");
        this.girlButton.setVisible(true);
        this.boyButton.setVisible(true);
        this.throwButton.setEnabled(false);
        this.throwLabel.setText("\ucd5c\uadfc \uacb0\uacfc: \uc5c6\uc74c");
        this.setAiReasonText("");
        this.layoutScaled();
        this.boardView.repaint();
        this.yutView.repaint();
    }

    private void chooseCharacter(int n) {
        if (!this.awaitingSelection || this.busy) {
            return;
        }
        this.playerCharacter = n;
        this.aiCharacter = n == 0 ? 1 : 0;
        this.awaitingSelection = false;
        this.statusLabel.setText("\uc737\uc744 \ub358\uc9c0\uc138\uc694.");
        this.girlButton.setVisible(false);
        this.boyButton.setVisible(false);
        this.throwButton.setEnabled(true);
        this.pendingTurnResults.clear();
        this.throwsRemaining = 1;
        this.layoutScaled();
        this.boardView.repaint();
    }

    private void handlePlayerThrow() {
        if (this.busy || this.awaitingSelection || this.gameOver || !this.playerTurn || this.throwsRemaining <= 0) {
            return;
        }
        this.setAiReasonText("");
        this.executeTurn(true);
    }

    private void executeTurn(boolean bl) {
        this.busy = true;
        this.throwButton.setEnabled(false);
        this.playerMood = 0;
        this.aiMood = 0;
        this.throwsRemaining = Math.max(0, this.throwsRemaining - 1);
        int[] nArray = new int[4];
        int n = this.sampleThrow(nArray);
        this.resolvedYutPattern = (int[])nArray.clone();
        this.statusLabel.setText(bl ? "\uc737\uc744 \ub358\uc9c0\uace0 \uc788\uc2b5\ub2c8\ub2e4..." : "\uc0c1\ub300\uac00 \uc737\uc744 \ub358\uc9c0\uace0 \uc788\uc2b5\ub2c8\ub2e4...");
        this.startYutAnimation(bl, n);
    }

    private void startAiTurn() {
        if (this.busy || this.awaitingSelection || this.gameOver || this.playerTurn) {
            return;
        }
        this.busy = true;
        this.statusLabel.setText("\uc0c1\ub300\uac00 \uc0dd\uac01 \uc911\uc785\ub2c8\ub2e4...");
        Timer timer = new Timer(900, actionEvent -> {
            ((Timer)actionEvent.getSource()).stop();
            this.busy = false;
            this.executeTurn(false);
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void clearPendingSelection() {
        this.pendingSelectionResult = 0;
        this.pendingSelectablePieces.clear();
        this.pendingSelectableResults.clear();
        this.pendingMoveChoices.clear();
        this.pendingSelectedPieceIndex = -1;
    }

    private void handleBoardClick(MouseEvent mouseEvent) {
        if (this.pendingSelectablePieces.isEmpty() || this.awaitingSelection || this.gameOver || !this.playerTurn) {
            return;
        }
        PendingMoveChoice pendingMoveChoice = this.findClickedPendingMoveChoice(mouseEvent.getPoint());
        if (pendingMoveChoice != null) {
            this.executePlayerPendingMove(pendingMoveChoice);
            return;
        }
        int n = this.findClickedSelectablePiece(mouseEvent.getPoint());
        if (n < 0) {
            return;
        }
        List<PendingMoveChoice> list = this.buildPendingMoveChoices(n);
        if (list.isEmpty()) {
            return;
        }
        if (list.size() == 1) {
            this.executePlayerPendingMove(list.getFirst());
            return;
        }
        this.pendingSelectedPieceIndex = n;
        this.pendingMoveChoices.clear();
        this.pendingMoveChoices.addAll(list);
        this.statusLabel.setText("\ubcf4\ub4dc \uc704\uc5d0\uc11c \uc774\ub3d9\ud560 \uc704\uce58\ub97c \uc120\ud0dd\ud558\uc138\uc694.");
        this.boardView.repaint();
    }

    private PendingMoveChoice findClickedPendingMoveChoice(Point point) {
        for (PendingMoveChoice pendingMoveChoice : this.pendingMoveChoices) {
            if (!pendingMoveChoice.hitArea.contains(point) && !(point.distance(pendingMoveChoice.anchorPoint) <= 26.0)) continue;
            return pendingMoveChoice;
        }
        return null;
    }

    private void executePlayerPendingMove(PendingMoveChoice pendingMoveChoice) {
        this.busy = true;
        this.clearPendingSelection();
        this.pendingTurnResults.remove((Object)pendingMoveChoice.result);
        this.updateThrowLabel(DEFAULT_PLAYER_NAME);
        MovePlan movePlan = this.planMove(true, pendingMoveChoice.pieceIndex, pendingMoveChoice.result, pendingMoveChoice.forcedTargetState);
        this.startPieceMovementAnimation(true, pendingMoveChoice.pieceIndex, movePlan, pendingMoveChoice.result);
    }

    private int findClickedSelectablePiece(Point point) {
        int n = -1;
        double d = Double.MAX_VALUE;
        for (int n2 : this.pendingSelectablePieces) {
            Point point2 = this.clickablePointForPiece(this.playerPieces, n2);
            double d2 = point.distance(point2);
            if (!(d2 <= 34.0) || !(d2 < d)) continue;
            d = d2;
            n = n2;
        }
        return n;
    }

    private Point clickablePointForPiece(Point[] pointArray, int n) {
        int n2;
        Point point = pointArray[n];
        if (!this.isFinishedState(point) && this.routeType(point) != -1 && (n2 = this.currentNodeId(this.routeType(point), this.stepIndex(point), false)) >= 0) {
            return this.boardScreenPoint(this.pointForNode(n2));
        }
        return this.rackSlotPoint(true, n);
    }

    private List<PendingMoveChoice> buildPendingMoveChoices(int n) {
        ArrayList<PendingMoveChoice> arrayList = new ArrayList<PendingMoveChoice>();
        List<Integer> list = this.pendingSelectableResults.get(n);
        if (list == null || list.isEmpty()) {
            return arrayList;
        }
        Point point = this.playerPieces[n];
        for (int n2 : list) {
            List<Point> list2 = this.branchTargetsForPiece(point, n2);
            if (!list2.isEmpty()) {
                for (Point point2 : list2) {
                    arrayList.add(new PendingMoveChoice(n, n2, this.anchorPointForState(point2, n), point2));
                }
                continue;
            }
            Point point3 = this.advancePiece(this.routeType(point), this.stepIndex(point), n2);
            arrayList.add(new PendingMoveChoice(n, n2, this.anchorPointForState(point3, n), null));
        }
        return arrayList;
    }

    private List<Point> branchTargetsForPiece(Point point, int n) {
        ArrayList<Point> arrayList = new ArrayList<Point>();
        if (n != 6 || this.isFinishedState(point) || this.routeType(point) == -1) {
            return arrayList;
        }
        arrayList.addAll(this.backDoChoiceTargets(point));
        if (arrayList.size() <= 1) {
            arrayList.clear();
        }
        return arrayList;
    }

    private Point anchorPointForState(Point point, int n) {
        if (this.isFinishedState(point) || this.routeType(point) == -1) {
            return this.rackSlotPoint(true, n);
        }
        int n2 = this.currentNodeId(this.routeType(point), this.stepIndex(point), false);
        return n2 >= 0 ? this.boardScreenPoint(this.pointForNode(n2)) : this.rackSlotPoint(true, n);
    }

    private List<Point> backDoChoiceTargets(Point point) {
        ArrayList<Point> arrayList = new ArrayList<Point>();
        if (this.routeType(point) == -1 || this.isFinishedState(point)) {
            return arrayList;
        }
        int n = this.currentNodeId(this.routeType(point), this.stepIndex(point), false);
        if (n < 0 || !this.isOuterBranchNode(n)) {
            return arrayList;
        }
        for (int i = 0; i < ROUTES.length; ++i) {
            for (int j = 0; j < ROUTES[i].length; ++j) {
                Point point2;
                int n2;
                if (ROUTES[i][j] != n) continue;
                int n3 = j > 0 ? j - 1 : (n2 = ROUTES[i].length > 1 ? 1 : -1);
                if (n2 < 0 || this.containsState(arrayList, point2 = this.normalizeBackDoLandingState(this.stateValue(i, n2, false)))) continue;
                arrayList.add(point2);
            }
        }
        return arrayList;
    }

    private boolean isOuterBranchNode(int n) {
        return n == 0 || n == 5 || n == 10 || n == 15;
    }

    private boolean containsState(List<Point> list, Point point) {
        for (Point point2 : list) {
            if (this.routeType(point2) != this.routeType(point) || this.stepIndex(point2) != this.stepIndex(point) || this.isFinishedState(point2) != this.isFinishedState(point)) continue;
            return true;
        }
        return false;
    }

    private Point normalizeBackDoLandingState(Point point) {
        int n = this.currentNodeId(this.routeType(point), this.stepIndex(point), this.isFinishedState(point));
        if (n == 0) {
            return this.stateValue(0, ROUTES[0].length - 1, false);
        }
        return point;
    }

    private Point rackSlotPoint(boolean bl, int n) {
        int n2 = this.homeSlotIndex(bl ? this.playerPieces : this.aiPieces, n);
        int n3 = 240;
        int n4 = (int)Math.round(18.0 * this.currentLayoutScale());
        int n5 = (this.boardView.getWidth() - n3) / 2;
        int n6 = n5 + n2 * 80;
        int n7 = bl ? this.boardView.getHeight() - this.scaledBoardBottomSlotSpace() / 2 + n4 : this.scaledBoardTopSlotSpace() / 2 - n4;
        return new Point(n6, n7);
    }

    private int homeSlotIndex(Point[] pointArray, int n) {
        int n2 = 0;
        for (int i = 0; i < n; ++i) {
            if (this.isFinishedState(pointArray[i]) || this.routeType(pointArray[i]) != -1) continue;
            ++n2;
        }
        return n2;
    }

    private int scaledBoardTopSlotSpace() {
        return (int)Math.round(112.0 * this.currentLayoutScale());
    }

    private int scaledBoardBottomSlotSpace() {
        return (int)Math.round(126.0 * this.currentLayoutScale());
    }

    private double[] boardTransform() {
        Rectangle rectangle = this.boardBounds();
        int n = this.scaledBoardTopSlotSpace();
        int n2 = this.scaledBoardBottomSlotSpace();
        int n3 = Math.max(1, this.boardView.getHeight() - n - n2);
        double d = (double)this.boardView.getWidth() / (double)rectangle.width;
        double d2 = (double)n3 / (double)rectangle.height;
        double d3 = Math.min(d, d2);
        double d4 = ((double)this.boardView.getWidth() - (double)rectangle.width * d3) / 2.0;
        double d5 = (double)n + ((double)n3 - (double)rectangle.height * d3) / 2.0;
        return new double[]{rectangle.x, rectangle.y, rectangle.width, rectangle.height, d3, d4, d5};
    }

    private Point boardScreenPoint(Point point) {
        double[] dArray = this.boardTransform();
        int n = (int)Math.round(dArray[5] + ((double)point.x - dArray[0]) * dArray[4]);
        int n2 = (int)Math.round(dArray[6] + ((double)point.y - dArray[1]) * dArray[4]);
        return new Point(n, n2);
    }

    private Point boardPointFromScreen(Point point) {
        double[] dArray = this.boardTransform();
        int n = (int)Math.round(dArray[0] + ((double)point.x - dArray[5]) / dArray[4]);
        int n2 = (int)Math.round(dArray[1] + ((double)point.y - dArray[6]) / dArray[4]);
        return new Point(n, n2);
    }

    private double currentLayoutScale() {
        if (this.boardView.getWidth() > 0) {
            return (double)this.boardView.getWidth() / 410.0;
        }
        int n = Math.max(1, this.getContentPane().getWidth());
        int n2 = Math.max(1, this.getContentPane().getHeight());
        return Math.min((double)n / 576.0, (double)n2 / 1024.0);
    }

    private int chooseAiPiece(int n) {
        List<Integer> list = this.movablePieces(this.aiPieces, n);
        if (list.isEmpty()) {
            return -1;
        }
        int n2 = list.getFirst();
        int n3 = Integer.MIN_VALUE;
        for (int n4 : list) {
            int n5 = this.evaluateAiMove(n4, n);
            if (n5 <= n3) continue;
            n3 = n5;
            n2 = n4;
        }
        return n2;
    }

    private int evaluateAiMove(int n, int n2) {
        Point point = this.aiPieces[n];
        List<Integer> list = this.stackedGroup(this.aiPieces, n);
        int n3 = this.distanceToFinish(this.routeType(point), this.stepIndex(point));
        Point point2 = this.simulateAdvance(this.routeType(point), this.stepIndex(point), n2);
        if (this.routeType(point2) == this.routeType(point) && this.stepIndex(point2) == this.stepIndex(point) && this.isFinishedState(point2) == this.isFinishedState(point)) {
            return -536870912;
        }
        int n4 = this.isFinishedState(point2) ? 0 : this.distanceToFinish(this.routeType(point2), this.stepIndex(point2));
        int n5 = this.isFinishedState(point2) ? -2 : this.currentNodeId(this.routeType(point2), this.stepIndex(point2), false);
        int n6 = n5 >= 0 ? this.enemyCountOnNode(this.playerPieces, n5) : 0;
        int n7 = n5 >= 0 ? this.friendlyCountOnNode(this.aiPieces, n5) : 0;
        int n8 = this.isFinishedState(point2) || n5 < 0 ? 0 : this.threatCountOnNode(this.playerPieces, n5);
        int n9 = (n3 - n4) * 14;
        if (this.isFinishedState(point2)) {
            n9 += 700;
        }
        if (n6 > 0) {
            n9 += 360 + n6 * 180 + (list.size() - 1) * 80;
        }
        if (n7 > 0) {
            n9 += 70 + n7 * 35;
        }
        if (this.routeType(point) == -1) {
            n9 += 25;
        }
        if (this.isNearFinish(this.routeType(point2), this.stepIndex(point2), this.isFinishedState(point2))) {
            n9 += 90;
        }
        if (n8 > 0) {
            n9 -= n8 * 120 * list.size();
        }
        if (n5 >= 0 && this.isCornerNode(n5)) {
            n9 += 18;
        }
        if (list.size() > 1 && n6 == 0 && n8 > 0) {
            n9 -= 90;
        }
        return n9;
    }

    private List<AiMoveCandidate> buildAiMoveCandidates() {
        ArrayList<AiMoveCandidate> arrayList = new ArrayList<AiMoveCandidate>();
        int n = 1;
        for (int n2 : this.pendingTurnResults) {
            for (int n3 : this.movablePieces(this.aiPieces, n2)) {
                Point point = this.aiPieces[n3];
                List<Point> list = this.branchTargetsForPiece(point, n2);
                if (!list.isEmpty()) {
                    for (Point point2 : list) {
                        arrayList.add(this.createAiMoveCandidate(n++, n3, n2, point2));
                    }
                    continue;
                }
                arrayList.add(this.createAiMoveCandidate(n++, n3, n2, null));
            }
        }
        return arrayList;
    }

    private AiMoveCandidate createAiMoveCandidate(int n, int n2, int n3, Point point) {
        Point point2 = this.aiPieces[n2];
        Point point3 = point == null ? this.advancePiece(this.routeType(point2), this.stepIndex(point2), n3) : point;
        int n4 = this.isFinishedState(point3) ? -2 : this.currentNodeId(this.routeType(point3), this.stepIndex(point3), false);
        int n5 = n4 >= 0 ? this.enemyCountOnNode(this.playerPieces, n4) : 0;
        int n6 = this.isFinishedState(point3) || n4 < 0 ? 0 : this.threatCountOnNode(this.playerPieces, n4);
        int n7 = this.stackedGroup(this.aiPieces, n2).size();
        int n8 = n4 >= 0 ? this.friendlyCountOnNode(this.aiPieces, n4) + n7 : n7;
        int n9 = this.evaluateAiMove(n2, n3);
        boolean bl = n5 > 0 && !this.hasExtraTurn(n3);
        boolean bl2 = this.hasExtraTurn(n3);
        boolean bl3 = this.isFinishedState(point3);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("id=").append(n).append(", result=").append(RESULT_NAMES[n3]).append(", piece=").append(n2 + 1).append(", from=").append(this.describeAiState(point2)).append(", to=").append(this.describeAiState(point3)).append(", current_stack=").append(n7).append(", landing_stack=").append(n8).append(", finishes=").append(bl3).append(", capture=").append(n5).append(", capture_bonus_throw=").append(bl).append(", result_bonus_throw=").append(bl2).append(", danger=").append(n6).append(", heuristic=").append(n9);
        return new AiMoveCandidate(n, n2, n3, point, stringBuilder.toString());
    }

    private String describeAiState(Point point) {
        if (this.isFinishedState(point)) {
            return "finish";
        }
        if (this.routeType(point) == -1) {
            return "home";
        }
        int n = this.currentNodeId(this.routeType(point), this.stepIndex(point), false);
        return "node-" + n + "-route-" + this.routeType(point) + "-step-" + this.stepIndex(point);
    }

    private AiMoveCandidate chooseHeuristicAiMove(List<AiMoveCandidate> list) {
        AiMoveCandidate aiMoveCandidate = list.getFirst();
        int n = Integer.MIN_VALUE;
        for (AiMoveCandidate aiMoveCandidate2 : list) {
            int n2 = this.evaluateAiMove(aiMoveCandidate2.pieceIndex, aiMoveCandidate2.result);
            if (aiMoveCandidate2.forcedTargetState != null && aiMoveCandidate2.result == 6) {
                Point point = aiMoveCandidate2.forcedTargetState;
                int n3 = this.isFinishedState(point) ? -2 : this.currentNodeId(this.routeType(point), this.stepIndex(point), false);
                int n4 = n3;
                if (n3 >= 0) {
                    n2 += this.enemyCountOnNode(this.playerPieces, n3) * 220;
                    n2 -= this.threatCountOnNode(this.playerPieces, n3) * 80;
                }
            }
            if (n2 <= n) continue;
            n = n2;
            aiMoveCandidate = aiMoveCandidate2;
        }
        return aiMoveCandidate;
    }

    private void executeAiMoveChoice(AiMoveCandidate aiMoveCandidate, boolean bl) {
        if (aiMoveCandidate == null) {
            this.logAiConsole("\uc120\ud0dd \uac00\ub2a5\ud55c AI \uc218\uac00 \uc5c6\uc5b4 \ud134\uc744 \uc885\ub8cc\ud569\ub2c8\ub2e4.");
            this.pendingTurnResults.clear();
            this.endTurnIfPossible(false);
            return;
        }
        this.logAiConsole((bl ? "OpenAI \uc120\ud0dd \uc801\uc6a9: " : "\uae30\ubcf8 \ubd07 fallback \uc801\uc6a9: ") + aiMoveCandidate.summary + (String)(aiMoveCandidate.reason == null || aiMoveCandidate.reason.isBlank() ? "" : ", reason=" + aiMoveCandidate.reason));
        this.pendingTurnResults.remove((Object)aiMoveCandidate.result);
        this.updateThrowLabel("\uc0c1\ub300");
        this.setAiReasonText(bl ? aiMoveCandidate.reason : "AI \uc751\ub2f5\uc744 \ubc1b\uc9c0 \ubabb\ud574 \uae30\ubcf8 \ubd07 \ud310\ub2e8\uc73c\ub85c \uc9c4\ud589\ud588\uc2b5\ub2c8\ub2e4.");
        this.busy = true;
        if (bl) {
            this.statusLabel.setText("\uc0c1\ub300 AI\uac00 \uc218\ub97c \uc120\ud0dd\ud588\uc2b5\ub2c8\ub2e4.");
        } else if (!this.aiFallbackNoticeShown) {
            this.statusLabel.setText("AI \uc751\ub2f5\uc744 \ubc1b\uc9c0 \ubabb\ud574 \uae30\ubcf8 \ubd07\uc73c\ub85c \uc9c4\ud589\ud569\ub2c8\ub2e4.");
            this.aiFallbackNoticeShown = true;
        }
        MovePlan movePlan = this.planMove(false, aiMoveCandidate.pieceIndex, aiMoveCandidate.result, aiMoveCandidate.forcedTargetState);
        this.startPieceMovementAnimation(false, aiMoveCandidate.pieceIndex, movePlan, aiMoveCandidate.result);
    }

    private void requestOpenAiMoveChoice(String string, List<AiMoveCandidate> list) {
        new Thread(() -> {
            AiMoveCandidate aiMoveCandidate = null;
            for (int i = 0; i < 2 && aiMoveCandidate == null; ++i) {
                try {
                    aiMoveCandidate = this.fetchOpenAiMoveChoice(string, list);
                }
                catch (Exception exception) {
                    this.logAiConsole("OpenAI \ud638\ucd9c \uc2e4\ud328(" + (i + 1) + "/2): " + exception.getClass().getSimpleName() + " - " + exception.getMessage());
                    this.logSystem("OpenAI \ud638\ucd9c \uc2e4\ud328", exception);
                }
                if (aiMoveCandidate != null || i != 0) continue;
                try {
                    Thread.sleep(350L);
                    continue;
                }
                catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            AiMoveCandidate aiMoveCandidate2 = aiMoveCandidate != null ? aiMoveCandidate : this.chooseHeuristicAiMove(list);
            boolean bl = aiMoveCandidate != null;
            SwingUtilities.invokeLater(() -> this.executeAiMoveChoice(aiMoveCandidate2, bl));
        }, "openai-yut-ai").start();
    }

    private AiMoveCandidate fetchOpenAiMoveChoice(String string, List<AiMoveCandidate> list) throws IOException, InterruptedException {
        String string2 = this.buildAiDecisionPrompt(list);
        this.logAiConsole("OpenAI \uc694\uccad \uc2dc\uc791");
        this.logAiConsole("\ud6c4\ubcf4 \uc218: " + list.size());
        this.logAiConsole("\ud504\ub86c\ud504\ud2b8:\n" + string2);
        HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(OPENAI_API_URL)).timeout(Duration.ofSeconds(20L)).header("Content-Type", "application/json").header("Authorization", "Bearer " + string).POST(HttpRequest.BodyPublishers.ofString(this.buildOpenAiRequestBody(string2))).build();
        HttpResponse<String> httpResponse = this.aiHttpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        this.logAiConsole("OpenAI \uc751\ub2f5 \ucf54\ub4dc: " + httpResponse.statusCode());
        this.logAiConsole("OpenAI \uc751\ub2f5 \ubcf8\ubb38:\n" + httpResponse.body());
        if (httpResponse.statusCode() < 200 || httpResponse.statusCode() >= 300) {
            return null;
        }
        Integer n = this.extractChoiceId(httpResponse.body());
        String string3 = this.extractChoiceReason(httpResponse.body());
        this.logAiConsole("\ud30c\uc2f1\ud55c choice_id: " + n);
        this.logAiConsole("\uc120\ud0dd \uc774\uc720: " + (string3 == null ? "(\uc5c6\uc74c)" : string3));
        if (n == null) {
            return null;
        }
        if (string3 == null || string3.isBlank()) {
            string3 = "\ub2e4\ub978 \uc120\ud0dd\ubcf4\ub2e4 \uc774 \uc218\uc758 \uc774\ub4dd\uc774 \ub354 \ud06c\ub2e4\uace0 \ud310\ub2e8\ud588\uc2b5\ub2c8\ub2e4.";
        }
        for (AiMoveCandidate aiMoveCandidate : list) {
            if (aiMoveCandidate.id != n) continue;
            aiMoveCandidate.reason = string3;
            return aiMoveCandidate;
        }
        return null;
    }

    private String buildAiDecisionPrompt(List<AiMoveCandidate> list) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("You are choosing the opponent move in a Korean Yutnori game.\n");
        stringBuilder.append("Pick exactly one legal move id from the list.\n");
        stringBuilder.append("Prefer winning, finishing, capturing when it grants tempo, making safe stacks, and avoiding danger.\n");
        stringBuilder.append("Game rules for this match:\n");
        stringBuilder.append("- Capturing enemy pieces gives one extra throw only when the current result is Do, Gae, Geol, or Back Do.\n");
        stringBuilder.append("- Yut and Mo already grant an extra throw by themselves, so capturing with Yut or Mo does not add another extra throw.\n");
        stringBuilder.append("- If a move finishes a piece, that is strong.\n");
        stringBuilder.append("- If a move captures and gains an extra throw, strongly prefer it over simply advancing.\n");
        stringBuilder.append("- Do not mindlessly push one piece only. Compare finishing, capture tempo, safe stacking, and danger for every option.\n");
        stringBuilder.append("- If a move leaves a piece in danger, avoid it unless the reward is clearly better.\n");
        stringBuilder.append("- Use the provided candidate fields finishes, capture_bonus_throw, result_bonus_throw, current_stack, landing_stack, and danger.\n");
        stringBuilder.append("- Write the reason in easy Korean.\n");
        stringBuilder.append("- Keep the reason within 2 short lines.\n");
        stringBuilder.append("- Use a consistent polite tone ending with phrases like \ud588\uc2b5\ub2c8\ub2e4, \uc88b\uc2b5\ub2c8\ub2e4, \ubd88\ub9ac\ud569\ub2c8\ub2e4.\n");
        stringBuilder.append("- In the reason, compare this choice against the main alternatives and explain why this move is better.\n");
        stringBuilder.append("- Explicitly mention the selected piece number and at least one compared alternative.\n");
        stringBuilder.append("- If you chose to bring out a new piece instead of moving an existing one, say why the new piece is better.\n");
        stringBuilder.append("- If you chose one piece over another piece, say why that piece is better than the other piece.\n");
        stringBuilder.append("- Mention concrete factors like capture, extra throw, finish, stack safety, route progress, or danger.\n");
        stringBuilder.append("- If you mention danger, briefly say why it is dangerous, such as being easy to capture, standing alone, or landing on a threatened node.\n");
        stringBuilder.append("- If the legal moves are effectively identical, say that they were equivalent and you chose the lowest id for consistency.\n");
        stringBuilder.append("Return JSON only: {\"choice_id\": number, \"reason\": \"2-line Korean comparison in a consistent polite tone\"}\n\n");
        stringBuilder.append("Pending throw results: ");
        for (int i = 0; i < this.pendingTurnResults.size(); ++i) {
            if (i > 0) {
                stringBuilder.append(", ");
            }
            stringBuilder.append(RESULT_NAMES[this.pendingTurnResults.get(i)]);
        }
        stringBuilder.append("\n");
        stringBuilder.append("Opponent pieces: ");
        this.appendPieceStates(stringBuilder, this.aiPieces);
        stringBuilder.append("\n");
        stringBuilder.append("Player pieces: ");
        this.appendPieceStates(stringBuilder, this.playerPieces);
        stringBuilder.append("\n");
        stringBuilder.append("Legal moves:\n");
        for (AiMoveCandidate aiMoveCandidate : list) {
            stringBuilder.append(aiMoveCandidate.summary).append("\n");
        }
        return stringBuilder.toString();
    }

    private void appendPieceStates(StringBuilder stringBuilder, Point[] pointArray) {
        for (int i = 0; i < pointArray.length; ++i) {
            if (i > 0) {
                stringBuilder.append(" | ");
            }
            stringBuilder.append(i + 1).append(":").append(this.describeAiState(pointArray[i]));
        }
    }

    private void setAiReasonText(String string) {
        if (string == null || string.isBlank()) {
            this.aiReasonLabel.setText("");
            this.aiReasonLabel.setVisible(false);
            this.aiReasonLabel.repaint();
            return;
        }
        String string2 = this.shortenAiReasonText(string);
        String string3 = string2.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        String string4 = this.buildAiReasonTagHtml(string);
        this.aiReasonLabel.setText("<html><div style='text-align:center; line-height:1.25;'><div style='font-size:11px; letter-spacing:0.5px; color:#8b6c52; margin-bottom:3px;'>AI \uc120\ud0dd \uc774\uc720</div>" + string4 + "<div>" + string3 + "</div></div></html>");
        this.aiReasonLabel.setVisible(this.currentScreen == 1);
        this.bringTextLayersToFront();
        this.aiReasonLabel.revalidate();
        this.aiReasonLabel.repaint();
        this.root.repaint();
    }

    private String normalizeAiReasonLines(String string) {
        String string2 = string.replace("\r", "\n").trim().replaceAll("\n{2,}", "\n");
        String[] stringArray = string2.split("\n");
        if (stringArray.length <= 2) {
            return string2;
        }
        return stringArray[0].trim() + "\n" + stringArray[1].trim();
    }

    private String shortenAiReasonText(String string) {
        String string2 = this.normalizeAiReasonLines(string);
        String string3 = string2.replace("\n", " ").replaceAll("\\s+", " ").trim();
        if (string3.length() <= 52) {
            return string2;
        }
        return this.summarizeAiReasonText(string);
    }

    private String summarizeAiReasonText(String string) {
        ArrayList<String> arrayList = new ArrayList<String>();
        if (this.containsAny(string, "\uc7a1", "\ucea1\ucc98", "capture")) {
            arrayList.add("\uc0c1\ub300 \ub9d0\uc744 \uc7a1\uae30 \uc88b\uc2b5\ub2c8\ub2e4");
        }
        if (this.containsAny(string, "\ucd94\uac00 \ud134", "\ud55c \ubc88 \ub354", "extra throw", "tempo")) {
            arrayList.add("\ucd94\uac00 \ud134 \ud750\ub984\uc744 \ub178\ub9b4 \uc218 \uc788\uc2b5\ub2c8\ub2e4");
        }
        if (this.containsAny(string, "\uc644\uc8fc", "\ub3c4\ucc29", "finish")) {
            arrayList.add("\uc644\uc8fc \ucabd \uc774\ub4dd\uc774 \uc788\uc2b5\ub2c8\ub2e4");
        }
        if (this.containsAny(string, "\uc548\uc804", "\uc704\ud5d8\uc774 \uc801", "\ub9ac\uc2a4\ud06c\uac00 \ub0ae", "danger=0", "danger=1")) {
            arrayList.add("\uc704\ud5d8\uc774 \ube44\uad50\uc801 \uc801\uc2b5\ub2c8\ub2e4");
        } else if (this.containsAny(string, "\uc704\ud5d8", "\ub9ac\uc2a4\ud06c", "\uc7a1\ud790", "danger")) {
            arrayList.add("\uc704\ud5d8 \ub300\ube44 \ubcf4\uc0c1\uc774 \ud07d\ub2c8\ub2e4");
        }
        if (this.containsAny(string, "\ud569\ub958", "\uc2a4\ud0dd", "\uacb9", "landing_stack", "current_stack")) {
            arrayList.add("\uc544\uad70 \ud569\ub958\uc5d0\ub3c4 \uc720\ub9ac\ud569\ub2c8\ub2e4");
        }
        if (arrayList.isEmpty()) {
            return "\ub2e4\ub978 \uc120\ud0dd\ubcf4\ub2e4 \uc774 \uc218\uc758 \uc774\ub4dd\uc774 \ub354 \ud07d\ub2c8\ub2e4.";
        }
        if (arrayList.size() == 1) {
            return (String)arrayList.get(0) + ".";
        }
        return (String)arrayList.get(0) + "\n" + (String)arrayList.get(1) + ".";
    }

    private String buildAiReasonTagHtml(String string) {
        ArrayList<String> arrayList = new ArrayList<String>();
        if (this.containsAny(string, "\uc7a1", "\ucea1\ucc98", "capture")) {
            arrayList.add("\uc7a1\uae30");
        }
        if (this.containsAny(string, "\ucd94\uac00 \ud134", "\ud55c \ubc88 \ub354", "extra throw", "tempo")) {
            arrayList.add("\ucd94\uac00 \ud134");
        }
        if (this.containsAny(string, "\uc644\uc8fc", "\ub3c4\ucc29", "finish")) {
            arrayList.add("\uc644\uc8fc");
        }
        if (this.containsAny(string, "\uc548\uc804", "\uc704\ud5d8\uc774 \uc801", "\ub9ac\uc2a4\ud06c\uac00 \ub0ae", "danger=0", "danger=1")) {
            arrayList.add("\uc548\uc804");
        } else if (this.containsAny(string, "\uc704\ud5d8", "\ub9ac\uc2a4\ud06c", "\uc7a1\ud790", "danger")) {
            arrayList.add("\uc704\ud5d8 \uad00\ub9ac");
        }
        if (this.containsAny(string, "\ud569\ub958", "\uc2a4\ud0dd", "\uacb9", "landing_stack", "current_stack")) {
            arrayList.add("\ud569\ub958");
        }
        if (arrayList.isEmpty()) {
            arrayList.add("\ube44\uad50 \ud310\ub2e8");
        }
        StringBuilder stringBuilder = new StringBuilder("<div style='margin-bottom:5px;'>");
        for (int i = 0; i < arrayList.size() && i < 3; ++i) {
            stringBuilder.append("<span style='display:inline-block; background:#f3e4d2; color:#7a4c28; border:1px solid #e0ba94; border-radius:999px; padding:2px 8px; margin:0 3px 4px 3px; font-size:11px; font-weight:700;'>").append((String)arrayList.get(i)).append("</span>");
        }
        stringBuilder.append("</div>");
        return stringBuilder.toString();
    }

    private boolean containsAny(String string, String ... stringArray) {
        String string2 = string.toLowerCase();
        for (String string3 : stringArray) {
            if (!string2.contains(string3.toLowerCase())) continue;
            return true;
        }
        return false;
    }

    private String buildOpenAiRequestBody(String string) {
        return "{\"model\":\"" + this.jsonEscape(this.openAiModel) + "\",\"input\":[{\"role\":\"developer\",\"content\":[{\"type\":\"input_text\",\"text\":\"You are a game-playing AI. Choose one move id from the provided legal moves and answer with JSON only.\"}]},{\"role\":\"user\",\"content\":[{\"type\":\"input_text\",\"text\":\"" + this.jsonEscape(string) + "\"}]}],\"temperature\":0.2,\"text\":{\"verbosity\":\"medium\",\"format\":{\"type\":\"json_schema\",\"name\":\"move_choice\",\"strict\":true,\"schema\":{\"type\":\"object\",\"additionalProperties\":false,\"required\":[\"choice_id\",\"reason\"],\"properties\":{\"choice_id\":{\"type\":\"integer\"},\"reason\":{\"type\":\"string\"}}}}},\"max_output_tokens\":120}";
    }

    private Integer extractChoiceId(String string) {
        String string2 = string.replace("\\\"", "\"");
        Matcher matcher = Pattern.compile("\"choice_id\"\\s*:\\s*(\\d+)").matcher(string2);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }

    private String extractChoiceReason(String string) {
        String string2 = string.replace("\\\"", "\"");
        Matcher matcher = Pattern.compile("\"reason\"\\s*:\\s*\"([^\"]*)\"").matcher(string2);
        if (matcher.find()) {
            return this.decodeJsonString(matcher.group(1));
        }
        return null;
    }

    /*
     * Unable to fully structure code
     */
    private String decodeJsonString(String var1_1) {
        var2_2 = new StringBuilder();
        block12: for (var3_3 = 0; var3_3 < var1_1.length(); ++var3_3) {
            var4_4 = var1_1.charAt(var3_3);
            if (var4_4 != '\\' || var3_3 + 1 >= var1_1.length()) ** GOTO lbl-1000
            var5_5 = var1_1.charAt(var3_3 + 1);
            if (var5_5 == 'u' && var3_3 + 5 < var1_1.length()) {
                var6_6 = var1_1.substring(var3_3 + 2, var3_3 + 6);
                try {
                    var2_2.append((char)Integer.parseInt(var6_6, 16));
                    var3_3 += 5;
                    continue;
                }
                catch (NumberFormatException var7_7) {
                    // empty catch block
                }
            }
            switch (var5_5) {
                case '\"': {
                    var2_2.append('\"');
                    ++var3_3;
                    continue block12;
                }
                case '\\': {
                    var2_2.append('\\');
                    ++var3_3;
                    continue block12;
                }
                case '/': {
                    var2_2.append('/');
                    ++var3_3;
                    continue block12;
                }
                case 'b': {
                    var2_2.append('\b');
                    ++var3_3;
                    continue block12;
                }
                case 'f': {
                    var2_2.append('\f');
                    ++var3_3;
                    continue block12;
                }
                case 'n': {
                    var2_2.append('\n');
                    ++var3_3;
                    continue block12;
                }
                case 'r': {
                    var2_2.append('\r');
                    ++var3_3;
                    continue block12;
                }
                case 't': {
                    var2_2.append('\t');
                    ++var3_3;
                    continue block12;
                }
                default: lbl-1000:
                // 2 sources

                {
                    var2_2.append(var4_4);
                }
            }
        }
        return var2_2.toString();
    }

    private String jsonEscape(String string) {
        return string.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "\\r").replace("\n", "\\n");
    }

    private String ensureOpenAiApiKey() {
        if (this.openAiApiKey != null && !this.openAiApiKey.isBlank()) {
            return this.openAiApiKey;
        }
        return null;
    }

    private void logAiConsole(String string) {
        System.out.println("[Yutnori AI] " + string);
        this.writeLogLine("[Yutnori AI] " + string);
    }

    private void logSystem(String string, Exception exception) {
        StringWriter stringWriter = new StringWriter();
        exception.printStackTrace(new PrintWriter(stringWriter));
        this.writeLogLine("[Yutnori] " + string + "\n" + String.valueOf(stringWriter));
    }

    private void writeLogLine(String string) {
        try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter((OutputStream)new FileOutputStream(APP_LOG_FILE, true), StandardCharsets.UTF_8);){
            outputStreamWriter.write(string);
            outputStreamWriter.write(System.lineSeparator());
        }
        catch (IOException iOException) {
            System.out.println("[Yutnori] \ub85c\uadf8 \uae30\ub85d \uc2e4\ud328: " + iOException.getMessage());
        }
    }

    private boolean moveSelectedPiece(boolean bl, int n, Point point) {
        int n22;
        Point[] pointArray = bl ? this.playerPieces : this.aiPieces;
        Point[] pointArray2 = bl ? this.aiPieces : this.playerPieces;
        List<Integer> list = this.stackedGroup(pointArray, n);
        for (int n22 : list) {
            this.setState(pointArray[n22], this.routeType(point), this.stepIndex(point));
        }
        boolean bl2 = false;
        int n3 = n22 = this.isFinishedState(point) ? -2 : this.currentNodeId(this.routeType(point), this.stepIndex(point), false);
        if (!this.isFinishedState(point) && n22 >= 0) {
            for (Point point2 : pointArray2) {
                if (this.isFinishedState(point2) || this.currentNodeId(this.routeType(point2), this.stepIndex(point2), false) != n22) continue;
                this.setState(point2, -1, -1);
                bl2 = true;
            }
        }
        return bl2;
    }

    private void startYutAnimation(boolean bl, int n) {
        this.yutAnimating = true;
        Timer timer = new Timer(90, null);
        timer.addActionListener(actionEvent -> {
            for (int i = 0; i < 4; ++i) {
                this.currentYutPattern[i] = this.random.nextBoolean() ? 1 : 0;
            }
            this.yutView.repaint();
        });
        timer.setInitialDelay(0);
        timer.start();
        Timer timer2 = new Timer(900, actionEvent -> {
            timer.stop();
            ((Timer)actionEvent.getSource()).stop();
            this.yutAnimating = false;
            this.lastResult = n;
            this.currentYutPattern = (int[])this.resolvedYutPattern.clone();
            this.yutView.repaint();
            this.continueTurnAfterThrow(bl, n);
        });
        timer2.setRepeats(false);
        timer2.start();
    }

    private void continueTurnAfterThrow(boolean bl, int n) {
        String string = bl ? DEFAULT_PLAYER_NAME : "\uc0c1\ub300";
        String string2 = string;
        if (n == 7) {
            this.throwLabel.setText("\ucd5c\uadfc \uacb0\uacfc: " + string + " - \ub099");
            this.statusLabel.setText(string + "\uac00 \ub099\uc774 \ub098\uc654\uc2b5\ub2c8\ub2e4.");
            this.busy = false;
            this.endTurnIfPossible(bl);
            return;
        }
        this.pendingTurnResults.add(n);
        if (this.hasExtraTurn(n)) {
            ++this.throwsRemaining;
        }
        this.updateThrowLabel(string);
        if (bl) {
            this.busy = false;
            this.armPlayerPendingSelection();
            this.throwButton.setEnabled(this.throwsRemaining > 0);
            if (this.throwsRemaining > 0) {
                this.statusLabel.setText("\ub354 \ub358\uc9c0\uac70\ub098 \ub9d0\uc744 \uc120\ud0dd\ud558\uc138\uc694.");
            }
            return;
        }
        this.busy = false;
        this.processAiPendingMoves();
    }

    private void updateThrowLabel(String string) {
        if (this.pendingTurnResults.isEmpty()) {
            if (this.lastResult == 7) {
                this.throwLabel.setText("\ucd5c\uadfc \uacb0\uacfc: " + string + " - \ub099");
            } else {
                this.throwLabel.setText("\ucd5c\uadfc \uacb0\uacfc: " + string + " - " + RESULT_NAMES[this.lastResult] + " (" + this.formatStepText(this.resultSteps(this.lastResult)) + ")");
            }
            return;
        }
        StringBuilder stringBuilder = new StringBuilder("\ub300\uae30 \uacb0\uacfc: ");
        for (int i = 0; i < this.pendingTurnResults.size(); ++i) {
            if (i > 0) {
                stringBuilder.append(", ");
            }
            stringBuilder.append(RESULT_NAMES[this.pendingTurnResults.get(i)]);
        }
        this.throwLabel.setText(stringBuilder.toString());
    }

    private void armPlayerPendingSelection() {
        int n2;
        List<Integer> list;
        if (this.pendingTurnResults.isEmpty()) {
            this.clearPendingSelection();
            this.boardView.repaint();
            return;
        }
        boolean bl = this.pendingTurnResults.removeIf(n -> this.movablePieces(this.playerPieces, (int)n).isEmpty());
        if (bl) {
            this.updateThrowLabel(DEFAULT_PLAYER_NAME);
        }
        if (this.pendingTurnResults.isEmpty()) {
            this.clearPendingSelection();
            this.boardView.repaint();
            this.endTurnIfPossible(true);
            return;
        }
        LinkedHashMap<Integer, List> linkedHashMap = new LinkedHashMap<Integer, List>();
        for (int n3 : this.pendingTurnResults) {
            for (int n4 : this.movablePieces(this.playerPieces, n3)) {
                linkedHashMap.computeIfAbsent(n4, n -> new ArrayList()).add(n3);
            }
        }
        this.pendingSelectableResults.clear();
        this.pendingSelectableResults.putAll(linkedHashMap);
        this.pendingSelectablePieces = new ArrayList(linkedHashMap.keySet());
        this.pendingMoveChoices.clear();
        this.pendingSelectedPieceIndex = -1;
        if (this.pendingSelectablePieces.size() == 1 && (list = this.pendingSelectableResults.get(n2 = this.pendingSelectablePieces.getFirst().intValue())) != null && list.size() == 1) {
            this.busy = true;
            int n5 = list.getFirst();
            this.clearPendingSelection();
            this.pendingTurnResults.remove((Object)n5);
            this.updateThrowLabel(DEFAULT_PLAYER_NAME);
            MovePlan movePlan = this.planMove(true, n2, n5, null);
            this.startPieceMovementAnimation(true, n2, movePlan, n5);
            return;
        }
        this.pendingSelectionResult = this.pendingTurnResults.size() == 1 ? this.pendingTurnResults.getFirst() : 0;
        this.busy = false;
        this.statusLabel.setText("\uc774\ub3d9\ud560 \ub9d0\uc744 \ud074\ub9ad\ud558\uc138\uc694.");
        this.boardView.repaint();
    }

    private void processAiPendingMoves() {
        boolean bl = this.pendingTurnResults.removeIf(n -> this.movablePieces(this.aiPieces, (int)n).isEmpty());
        if (bl) {
            this.updateThrowLabel("\uc0c1\ub300");
        }
        if (this.pendingTurnResults.isEmpty()) {
            this.endTurnIfPossible(false);
            return;
        }
        List<AiMoveCandidate> list = this.buildAiMoveCandidates();
        if (list.isEmpty()) {
            this.pendingTurnResults.clear();
            this.endTurnIfPossible(false);
            return;
        }
        String string = this.ensureOpenAiApiKey();
        if (string == null || string.isBlank()) {
            this.executeAiMoveChoice(this.chooseHeuristicAiMove(list), false);
            return;
        }
        this.busy = true;
        this.statusLabel.setText("\uc0c1\ub300\uac00 AI\ub85c \uc218\ub97c \uace0\ub974\ub294 \uc911\uc785\ub2c8\ub2e4...");
        this.requestOpenAiMoveChoice(string, list);
    }

    private MovePlan planMove(boolean bl, int n, int n2, Point point) {
        Point[] pointArray = bl ? this.playerPieces : this.aiPieces;
        Point point2 = pointArray[n];
        List<Integer> list = this.stackedGroup(pointArray, n);
        List<Point> list2 = point == null ? this.createMovePath(this.routeType(point2), this.stepIndex(point2), n2) : this.createStepByStepPath(this.routeType(point2), this.stepIndex(point2), point, n2);
        List<Point> list3 = list2;
        Point point3 = point == null ? (list2.isEmpty() ? this.stateValue(this.routeType(point2), this.stepIndex(point2), this.isFinishedState(point2)) : list2.getLast()) : point;
        return new MovePlan(list, list3, point3);
    }

    private List<Point> createStepByStepPath(int n, int n2, Point point, int n3) {
        ArrayList<Point> arrayList = new ArrayList<Point>();
        Point point2 = this.stateValue(n, n2, n2 == -2);
        if (this.isFinishedState(point2)) {
            return arrayList;
        }
        if (n3 >= 1 && n3 <= 5) {
            for (int i = this.resultSteps(n3); i > 0 && !this.isFinishedState(point2); --i) {
                point2 = this.advanceForwardState(point2);
                arrayList.add(point2);
            }
            return arrayList;
        }
        if (n3 == 6) {
            Point point3 = this.moveBackward(point2);
            if (point != null && (this.routeType(point3) != this.routeType(point) || this.stepIndex(point3) != this.stepIndex(point) || this.isFinishedState(point3) != this.isFinishedState(point))) {
                arrayList.add(point);
                return arrayList;
            }
            if (this.routeType(point3) != this.routeType(point2) || this.stepIndex(point3) != this.stepIndex(point2) || this.isFinishedState(point3) != this.isFinishedState(point2)) {
                arrayList.add(point3);
            }
        }
        return arrayList;
    }

    private List<Point> createMovePath(int n, int n2, int n3) {
        ArrayList<Point> arrayList;
        block5: {
            Point point;
            int n4;
            int n5;
            Point point2;
            block4: {
                arrayList = new ArrayList<Point>();
                point2 = this.stateValue(n, n2, n2 == -2);
                n5 = this.resultSteps(n3);
                n4 = this.canUseShortcutAtMoveStart(point2);
                if (n5 <= 0) break block4;
                if (this.routeType(point2) == -1) {
                    point2 = this.stateValue(0, 0, false);
                    arrayList.add(point2);
                }
                if (n4 != 0) {
                    point2 = this.applyStartingShortcut(point2);
                }
                while (n5 > 0 && !this.isFinishedState(point2)) {
                    --n5;
                    point2 = this.advanceForwardState(point2);
                    arrayList.add(point2);
                }
                break block5;
            }
            if (n5 >= 0) break block5;
            for (n4 = -n5; !(n4 <= 0 || this.isFinishedState(point2) || this.routeType(point = this.moveBackward(point2)) == this.routeType(point2) && this.stepIndex(point) == this.stepIndex(point2) && this.isFinishedState(point) == this.isFinishedState(point2)); --n4) {
                point2 = point;
                arrayList.add(point2);
            }
        }
        return arrayList;
    }

    private void startPieceMovementAnimation(boolean bl, int n, MovePlan movePlan, int n2) {
        List<Integer> list = movePlan.group();
        List<Point> list2 = movePlan.path();
        Point point = movePlan.targetState();
        if (list2.isEmpty()) {
            this.finishTurn(bl, n2, this.moveSelectedPiece(bl, n, point));
            return;
        }
        int n3 = bl ? this.playerCharacter : this.aiCharacter;
        int n4 = bl ? this.playerMood : this.aiMood;
        Point[] pointArray = bl ? this.playerPieces : this.aiPieces;
        Point point2 = pointArray[n];
        Point point3 = list2.getFirst();
        Point point4 = this.isFinishedState(point3) ? null : this.pointForNode(this.currentNodeId(this.routeType(point3), this.stepIndex(point3), false));
        Point point5 = point4;
        Point point6 = this.routeType(point2) == -1 ? this.boardPointFromScreen(this.rackSlotPoint(bl, n)) : (!this.isFinishedState(point2) ? this.pointForNode(this.currentNodeId(this.routeType(point2), this.stepIndex(point2), false)) : point4);
        this.movementActive = true;
        this.movementPlayerSide = bl;
        this.movementCharacter = n3;
        this.movementMood = n4;
        this.movementGroup = new ArrayList<Integer>(list);
        this.movementCount = list.size();
        this.movementCurrentPoint = point6;
        this.boardView.repaint();
        int[] nArray = new int[]{0};
        Timer timer = new Timer(240, null);
        timer.addActionListener(actionEvent -> {
            if (nArray[0] >= list2.size()) {
                ((Timer)actionEvent.getSource()).stop();
                this.movementActive = false;
                this.movementGroup.clear();
                this.movementCurrentPoint = null;
                boolean bl2 = this.moveSelectedPiece(bl, n, point);
                this.finishTurn(bl, n2, bl2);
                return;
            }
            Point point3 = (Point)list2.get(nArray[0]);
            Point point4 = this.movementCurrentPoint == null ? point6 : this.movementCurrentPoint;
            this.movementActive = true;
            this.movementPlayerSide = bl;
            this.movementCharacter = n3;
            this.movementMood = n4;
            this.movementGroup = new ArrayList<Integer>(list);
            this.movementCount = list.size();
            this.movementCurrentPoint = this.isFinishedState(point3) ? point4 : this.pointForNode(this.currentNodeId(this.routeType(point3), this.stepIndex(point3), false));
            this.boardView.repaint();
            nArray[0] = nArray[0] + 1;
        });
        timer.setInitialDelay(240);
        timer.start();
    }

    private void finishTurn(boolean bl, int n, boolean bl2) {
        String string = bl ? DEFAULT_PLAYER_NAME : "\uc0c1\ub300";
        int n2 = this.resultSteps(n);
        if (bl2) {
            if (!this.hasExtraTurn(n)) {
                ++this.throwsRemaining;
            }
            if (bl) {
                this.playerMood = 1;
                this.aiMood = 2;
                this.statusLabel.setText("\ud50c\ub808\uc774\uc5b4\uac00 \uc0c1\ub300 \ub9d0\uc744 \uc7a1\uc558\uc2b5\ub2c8\ub2e4.");
            } else {
                this.playerMood = 2;
                this.aiMood = 1;
                this.statusLabel.setText("\uc0c1\ub300\uac00 \ud50c\ub808\uc774\uc5b4 \ub9d0\uc744 \uc7a1\uc558\uc2b5\ub2c8\ub2e4.");
            }
        } else if (this.hasExtraTurn(n)) {
            if (bl) {
                this.playerMood = 1;
            } else {
                this.aiMood = 1;
            }
            this.statusLabel.setText(string + "\uac00 " + RESULT_NAMES[n] + "\uac00 \ub098\uc640 \ud55c \ubc88 \ub354 \uc9c4\ud589\ud569\ub2c8\ub2e4.");
        } else if (n2 < 0) {
            this.statusLabel.setText(string + "\uac00 \ube7d\ub3c4\ub85c \ud55c \uce78 \ub4a4\ub85c \uc774\ub3d9\ud588\uc2b5\ub2c8\ub2e4.");
        } else {
            this.statusLabel.setText(string + "\uac00 " + n2 + "\uce78 \uc774\ub3d9\ud588\uc2b5\ub2c8\ub2e4.");
        }
        this.boardView.repaint();
        this.yutView.repaint();
        if (this.allFinished(bl ? this.playerPieces : this.aiPieces)) {
            this.gameOver = true;
            this.busy = false;
            if (bl) {
                this.playerMood = 1;
                this.aiMood = 2;
                this.showWinner("\uc2b9\ub9ac /");
            } else {
                this.playerMood = 2;
                this.aiMood = 1;
                this.showWinner("\ud328\ubc30 /");
            }
            this.boardView.repaint();
            return;
        }
        Timer timer = new Timer(bl ? 700 : 900, actionEvent -> {
            ((Timer)actionEvent.getSource()).stop();
            this.busy = false;
            if (!this.gameOver) {
                this.endTurnIfPossible(bl);
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void endTurnIfPossible(boolean bl) {
        if (bl) {
            if (!this.pendingTurnResults.isEmpty()) {
                this.armPlayerPendingSelection();
                this.throwButton.setEnabled(this.throwsRemaining > 0);
                this.statusLabel.setText(this.throwsRemaining > 0 ? "\ub354 \ub358\uc9c0\uac70\ub098 \ub9d0\uc744 \uc120\ud0dd\ud558\uc138\uc694." : "\uc774\ub3d9\ud560 \ub9d0\uc744 \ud074\ub9ad\ud558\uc138\uc694.");
                return;
            }
            if (this.throwsRemaining > 0) {
                this.throwButton.setEnabled(true);
                this.statusLabel.setText("\uc737\uc744 \ub354 \ub358\uc9c0\uac70\ub098 \uc774\ub3d9\uc744 \ub9c8\uc800 \uc9c4\ud589\ud558\uc138\uc694.");
                return;
            }
            this.playerTurn = false;
            this.pendingTurnResults.clear();
            this.clearPendingSelection();
            this.throwsRemaining = 1;
            this.startAiTurn();
            return;
        }
        if (!this.pendingTurnResults.isEmpty()) {
            this.processAiPendingMoves();
            return;
        }
        if (this.throwsRemaining > 0) {
            this.executeTurn(false);
            return;
        }
        this.playerTurn = true;
        this.throwsRemaining = 1;
        this.throwButton.setEnabled(true);
        this.statusLabel.setText("\uc737\uc744 \ub358\uc9c0\uc138\uc694.");
        this.updateThrowLabel(DEFAULT_PLAYER_NAME);
    }

    private Point advancePiece(int n, int n2, int n3) {
        List<Point> list = this.createMovePath(n, n2, n3);
        if (list.isEmpty()) {
            return this.stateValue(n, n2, false);
        }
        return list.getLast();
    }

    private Point simulateAdvance(int n, int n2, int n3) {
        return this.advancePiece(n, n2, n3);
    }

    private int distanceToFinish(int n, int n2) {
        if (n == -1 || n2 == -2) {
            return 24;
        }
        Point point = this.canUseShortcutAtMoveStart(this.stateValue(n, n2, false)) ? this.applyStartingShortcut(this.stateValue(n, n2, false)) : this.stateValue(n, n2, false);
        return ROUTES[this.routeType(point)].length - this.stepIndex(point);
    }

    private List<Integer> movablePieces(Point[] pointArray, int n) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        int n2 = this.resultSteps(n);
        for (int i = 0; i < pointArray.length; ++i) {
            if (this.isFinishedState(pointArray[i]) || !this.canMovePiece(pointArray[i], n2)) continue;
            arrayList.add(i);
        }
        return arrayList;
    }

    private int resultSteps(int n) {
        return switch (n) {
            case 1 -> 1;
            case 2 -> 2;
            case 3 -> 3;
            case 4 -> 4;
            case 5 -> 5;
            case 6 -> -1;
            default -> 0;
        };
    }

    private boolean hasExtraTurn(int n) {
        return n == 4 || n == 5;
    }

    private String formatStepText(int n) {
        return n < 0 ? "\ub4a4\ub85c " + -n + "\uce78" : n + "\uce78";
    }

    private boolean canMovePiece(Point point, int n) {
        if (n >= 0) {
            return true;
        }
        return this.routeType(point) != -1;
    }

    private boolean canUseShortcutAtMoveStart(Point point) {
        if (this.stepIndex(point) < 0 || this.isFinishedState(point)) {
            return false;
        }
        int n = ROUTES[this.routeType(point)][this.stepIndex(point)];
        if (n == 24) {
            return true;
        }
        return this.routeType(point) == 0 && n != 5;
    }

    private Point applyStartingShortcut(Point point) {
        if (this.stepIndex(point) < 0 || this.isFinishedState(point)) {
            return point;
        }
        if (ROUTES[this.routeType(point)][this.stepIndex(point)] == 24) {
            return this.stateValue(3, 3, false);
        }
        if (this.routeType(point) != 0) {
            return point;
        }
        return switch (ROUTES[this.routeType(point)][this.stepIndex(point)]) {
            case 5 -> this.stateValue(2, 0, false);
            case 10 -> this.stateValue(3, 0, false);
            case 15 -> this.stateValue(4, 0, false);
            default -> point;
        };
    }

    private Point advanceForwardState(Point point) {
        int n = this.stepIndex(point) + 1;
        if (n >= ROUTES[this.routeType(point)].length) {
            return this.stateValue(-1, -2, true);
        }
        return this.stateValue(this.routeType(point), n, false);
    }

    private Point moveBackward(Point point) {
        if (this.isFinishedState(point)) {
            return point;
        }
        if (this.routeType(point) == -1) {
            return point;
        }
        if (this.stepIndex(point) <= 0) {
            return this.stateValue(-1, -1, false);
        }
        return this.normalizeBackDoLandingState(this.stateValue(this.routeType(point), this.stepIndex(point) - 1, false));
    }

    private List<Integer> stackedGroup(Point[] pointArray, int n) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        Point point = pointArray[n];
        int n2 = this.currentNodeId(this.routeType(point), this.stepIndex(point), this.isFinishedState(point));
        arrayList.add(n);
        if (n2 < 0) {
            return arrayList;
        }
        for (int i = 0; i < pointArray.length; ++i) {
            if (i == n || this.isFinishedState(pointArray[i]) || this.currentNodeId(this.routeType(pointArray[i]), this.stepIndex(pointArray[i]), this.isFinishedState(pointArray[i])) != n2) continue;
            arrayList.add(i);
        }
        return arrayList;
    }

    private int currentNodeId(int n, int n2, boolean bl) {
        if (bl || n == -1 || n2 < 0) {
            return -1;
        }
        return ROUTES[n][n2];
    }

    private int finishedCount(Point[] pointArray) {
        int n = 0;
        for (Point point : pointArray) {
            if (!this.isFinishedState(point)) continue;
            ++n;
        }
        return n;
    }

    private int finalScore(Point[] pointArray, boolean bl) {
        return this.finishedCount(pointArray) * 10 + (bl ? 20 : 0);
    }

    private boolean allFinished(Point[] pointArray) {
        return this.finishedCount(pointArray) == 4;
    }

    private int enemyCountOnNode(Point[] pointArray, int n) {
        int n2 = 0;
        for (Point point : pointArray) {
            if (this.isFinishedState(point) || this.currentNodeId(this.routeType(point), this.stepIndex(point), false) != n) continue;
            ++n2;
        }
        return n2;
    }

    private int friendlyCountOnNode(Point[] pointArray, int n) {
        int n2 = 0;
        for (Point point : pointArray) {
            if (this.isFinishedState(point) || this.currentNodeId(this.routeType(point), this.stepIndex(point), false) != n) continue;
            ++n2;
        }
        return Math.max(0, n2 - 1);
    }

    private int threatCountOnNode(Point[] pointArray, int n) {
        int n2 = 0;
        block0: for (Point point : pointArray) {
            if (this.isFinishedState(point) || this.routeType(point) == -1) continue;
            for (int i = -1; i <= 5; ++i) {
                Point point2;
                if (i == 0 || !this.canMovePiece(point, i) || this.isFinishedState(point2 = this.simulateAdvance(this.routeType(point), this.stepIndex(point), this.stepResultValue(i))) || this.currentNodeId(this.routeType(point2), this.stepIndex(point2), false) != n) continue;
                ++n2;
                continue block0;
            }
        }
        return n2;
    }

    private boolean isNearFinish(int n, int n2, boolean bl) {
        if (bl || n == -1 || n2 < 0) {
            return false;
        }
        return this.distanceToFinish(n, n2) <= 3;
    }

    private boolean isCornerNode(int n) {
        return n == 0 || n == 5 || n == 10 || n == 15 || n == 24;
    }

    private int stepResultValue(int n) {
        return switch (n) {
            case -1 -> 6;
            case 1 -> 1;
            case 2 -> 2;
            case 3 -> 3;
            case 4 -> 4;
            case 5 -> 5;
            default -> 0;
        };
    }

    private void showWinner(String string) {
        boolean bl = string.contains(DEFAULT_PLAYER_NAME);
        if (bl) {
            ++this.playerWins;
        } else {
            ++this.playerLosses;
        }
        this.recordMatchResult(bl);
        int n = this.finalScore(this.playerPieces, bl);
        int n2 = this.finalScore(this.aiPieces, !bl);
        this.playerTotalScore += n;
        this.saveProfile();
        String string2 = "\ud50c\ub808\uc774\uc5b4 " + n + " : \uc0c1\ub300 " + n2;
        String string3 = string + "\n" + string2 + "\n\uc644\uc8fc\ud55c \ub9d0 1\uac1c\ub2f9 10\uc810, \uc2b9\ub9ac \ubcf4\ub108\uc2a4 20\uc810";
        this.throwButton.setEnabled(false);
        this.statusLabel.setText(string + "  " + string2);
        this.throwLabel.setText(string2);
        JOptionPane.showMessageDialog(this, string3, "\uac8c\uc784 \uc885\ub8cc", 1);
    }

    private void enforceAspectRatio() {
        if (this.adjustingAspectRatio) {
            return;
        }
        Insets insets = this.getInsets();
        int n = this.getWidth();
        int n2 = this.getHeight();
        int n3 = Math.max(1, n - insets.left - insets.right);
        int n4 = Math.max(1, n2 - insets.top - insets.bottom);
        int n5 = this.lastFrameSize == null ? 0 : Math.abs(n - this.lastFrameSize.width);
        int n6 = this.lastFrameSize == null ? 0 : Math.abs(n2 - this.lastFrameSize.height);
        int n7 = n3;
        int n8 = n4;
        if (n5 >= n6) {
            n8 = (int)Math.round((double)n3 / 0.5625);
        } else {
            n7 = (int)Math.round((double)n4 * 0.5625);
        }
        int n9 = n7 + insets.left + insets.right;
        int n10 = n8 + insets.top + insets.bottom;
        if (n9 == n && n10 == n2) {
            return;
        }
        this.adjustingAspectRatio = true;
        this.setSize(n9, n10);
        this.adjustingAspectRatio = false;
    }

    private void layoutScaled() {
        int n = this.getContentPane().getWidth();
        int n2 = this.getContentPane().getHeight();
        if (n <= 0 || n2 <= 0) {
            return;
        }
        double d = Math.min((double)n / 576.0, (double)n2 / 1024.0);
        int n3 = (int)Math.round(576.0 * d);
        int n4 = (int)Math.round(1024.0 * d);
        int n5 = (n - n3) / 2;
        int n6 = (n2 - n4) / 2;
        this.root.setBounds(n5, n6, n3, n4);
        int n7 = n3 / 2;
        int n8 = (int)Math.round(560.0 * d);
        int n9 = (int)Math.round(420.0 * d);
        int n10 = (int)Math.round(468.0 * d);
        boolean bl = this.currentScreen == 0;
        boolean bl2 = this.currentScreen == 1;
        boolean bl3 = this.currentScreen == 2;
        boolean bl4 = this.currentScreen == 3;
        boolean bl5 = bl4;
        if (bl) {
            this.titleLabel.setBounds((n3 - n8) / 2, (int)Math.round(76.0 * d), n8, (int)Math.round(220.0 * d));
        } else if (bl2) {
            this.titleLabel.setBounds((n3 - n9) / 2, (int)Math.round(16.0 * d), n9, (int)Math.round(110.0 * d));
        }
        this.statusLabel.setBounds((n3 - n10) / 2, (int)Math.round(128.0 * d), n10, (int)Math.round(42.0 * d));
        this.panelTitleLabel.setBounds((n3 - n8) / 2, (int)Math.round(72.0 * d), n8, (int)Math.round(210.0 * d));
        this.titleLabel.setVisible(bl || bl2);
        this.statusLabel.setVisible(bl2);
        this.panelTitleLabel.setVisible(bl3 || bl4);
        this.startGameButton.setVisible(bl);
        this.rankingButton.setVisible(bl);
        this.profileButton.setVisible(bl);
        this.rankingScroll.setVisible(bl3);
        this.profileScroll.setVisible(bl4);
        this.backButton.setVisible(bl3 || bl4);
        this.gameMenuButton.setVisible(bl2);
        this.editNameButton.setVisible(bl4);
        this.girlButton.setVisible(bl2 && this.awaitingSelection);
        this.boyButton.setVisible(bl2 && this.awaitingSelection);
        this.boardView.setVisible(bl2);
        this.yutView.setVisible(bl2);
        this.throwLabel.setVisible(bl2);
        this.aiReasonLabel.setVisible(bl2 && !this.aiReasonLabel.getText().isBlank());
        this.throwButton.setVisible(bl2);
        this.resetButton.setVisible(bl2);
        if (bl) {
            int n11 = (int)Math.round(320.0 * d);
            int n12 = (int)Math.round(72.0 * d);
            int n13 = (int)Math.round(152.0 * d);
            int n14 = (int)Math.round(60.0 * d);
            int n15 = (int)Math.round(16.0 * d);
            int n16 = (int)Math.round(520.0 * d);
            this.startGameButton.setBounds((n3 - n11) / 2, n16, n11, n12);
            int n17 = n16 + n12 + (int)Math.round(24.0 * d);
            this.rankingButton.setBounds(n7 - n13 - n15 / 2, n17, n13, n14);
            this.profileButton.setBounds(n7 + n15 / 2, n17, n13, n14);
        } else if (bl3 || bl4) {
            int n18 = (int)Math.round(456.0 * d);
            int n19 = (int)Math.round(500.0 * d);
            int n20 = (n3 - n18) / 2;
            int n21 = (int)Math.round(258.0 * d);
            this.rankingScroll.setBounds(n20, n21, n18, n19);
            this.profileScroll.setBounds(n20, n21, n18, n19);
            int n22 = (int)Math.round(180.0 * d);
            int n23 = (int)Math.round(46.0 * d);
            int n24 = (int)Math.round(14.0 * d);
            int n25 = n21 + n19 + (int)Math.round(18.0 * d);
            if (bl4) {
                this.editNameButton.setBounds(n7 - n24 / 2 - n22, n25, n22, n23);
                this.backButton.setBounds(n7 + n24 / 2, n25, n22, n23);
            } else {
                this.backButton.setBounds((n3 - n22) / 2, n25, n22, n23);
            }
        } else {
            int n26 = (int)Math.round(132.0 * d);
            int n27 = (int)Math.round(108.0 * d);
            int n28 = (int)Math.round(20.0 * d);
            int n29 = (int)Math.round(176.0 * d);
            this.updateChoiceButtonIcon(this.girlButton, 0, d);
            this.updateChoiceButtonIcon(this.boyButton, 1, d);
            this.boyButton.setBounds(n7 - n28 / 2 - n26, n29, n26, n27);
            this.girlButton.setBounds(n7 + n28 / 2, n29, n26, n27);
            int n30 = (int)Math.round(470.0 * d);
            int n31 = (n3 - n30) / 2;
            int n32 = (int)Math.round(36.0 * d);
            int n33 = (int)Math.round(74.0 * d);
            int n34 = (int)Math.round(92.0 * d);
            int n35 = (int)Math.round(112.0 * d);
            int n36 = (int)Math.round(44.0 * d);
            int n37 = (int)Math.round(186.0 * d);
            int n38 = (int)Math.round(48.0 * d);
            int n39 = n4 - n38 - (int)Math.round(26.0 * d);
            int n40 = n39 - n34 - (int)Math.round(16.0 * d);
            int n41 = (int)Math.round(12.0 * d);
            int n42 = n40 - n33 - n41;
            int n43 = n42 - n32 - n41;
            int n44 = this.statusLabel.getY() + this.statusLabel.getHeight() + (int)Math.round(24.0 * d);
            int n45 = n43 - n41;
            double d2 = Math.min(d, Math.max(0.0, (double)(n45 - n44) / 648.0));
            int n46 = Math.max(1, (int)Math.round(410.0 * d2));
            int n47 = (n3 - n46) / 2;
            int n48 = Math.max(0, (int)Math.round(112.0 * d2));
            int n49 = Math.max(0, (int)Math.round(126.0 * d2));
            int n50 = n46 + n48 + n49;
            int n51 = (int)Math.round(212.0 * d);
            int n52 = Math.max(n44, Math.min(n51, n45 - n50));
            this.boardView.setBounds(n47, n52, n46, n50);
            this.gameMenuButton.setBounds((int)Math.round(18.0 * d), (int)Math.round(18.0 * d), n35, n36);
            this.throwLabel.setBounds(n31, n43, n30, n32);
            this.aiReasonLabel.setBounds(n31, n42, n30, n33);
            this.yutView.setBounds((n3 - (int)Math.round(372.0 * d)) / 2, n40, (int)Math.round(372.0 * d), n34);
            this.throwButton.setBounds(n7 - n37 - (int)Math.round(16.0 * d), n39, n37, n38);
            this.resetButton.setBounds(n7 + (int)Math.round(16.0 * d), n39, n37, n38);
        }
        this.bringTextLayersToFront();
        this.revalidate();
        this.repaint();
    }

    private void paintBoard(Graphics2D graphics2D) {
        int n;
        double[] dArray = this.boardTransform();
        Rectangle rectangle = new Rectangle((int)dArray[0], (int)dArray[1], (int)dArray[2], (int)dArray[3]);
        double d = dArray[4];
        double d2 = dArray[5];
        double d3 = dArray[6];
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D2.translate(d2, d3);
        graphics2D2.scale(d, d);
        graphics2D2.translate(-rectangle.x, -rectangle.y);
        graphics2D2.setColor(new Color(255, 252, 247));
        graphics2D2.fill(new RoundRectangle2D.Double(rectangle.x, rectangle.y, rectangle.width, rectangle.height, 34.0, 34.0));
        graphics2D2.setColor(new Color(120, 94, 72));
        graphics2D2.setStroke(new BasicStroke(2.2f));
        graphics2D2.draw(new RoundRectangle2D.Double(rectangle.x, rectangle.y, rectangle.width, rectangle.height, 34.0, 34.0));
        graphics2D2.setColor(new Color(145, 117, 92));
        graphics2D2.setStroke(new BasicStroke(2.0f, 1, 1));
        for (n = 0; n < OUTER_NODES.length - 1; ++n) {
            graphics2D2.drawLine(Main.OUTER_NODES[n].x, Main.OUTER_NODES[n].y, Main.OUTER_NODES[n + 1].x, Main.OUTER_NODES[n + 1].y);
        }
        graphics2D2.drawLine(Main.OUTER_NODES[Main.OUTER_NODES.length - 1].x, Main.OUTER_NODES[Main.OUTER_NODES.length - 1].y, Main.OUTER_NODES[0].x, Main.OUTER_NODES[0].y);
        this.drawPolyline(graphics2D2, OUTER_NODES[10], DIAGONAL_FROM_TOP_LEFT[0], DIAGONAL_FROM_TOP_LEFT[1], CENTER);
        this.drawPolyline(graphics2D2, OUTER_NODES[15], DIAGONAL_FROM_TOP_RIGHT[0], DIAGONAL_FROM_TOP_RIGHT[1], CENTER);
        this.drawPolyline(graphics2D2, OUTER_NODES[5], DIAGONAL_FROM_BOTTOM_LEFT[0], DIAGONAL_FROM_BOTTOM_LEFT[1], CENTER);
        this.drawPolyline(graphics2D2, OUTER_NODES[0], DIAGONAL_FROM_BOTTOM_RIGHT[0], DIAGONAL_FROM_BOTTOM_RIGHT[1], CENTER);
        for (n = 0; n < OUTER_NODES.length; ++n) {
            boolean bl = n == 0 || n == 5 || n == 10 || n == 15;
            this.drawNode(graphics2D2, OUTER_NODES[n], bl ? 29 : 17, bl);
        }
        this.drawNode(graphics2D2, CENTER, 24, true);
        for (Point point : DIAGONAL_FROM_TOP_LEFT) {
            this.drawNode(graphics2D2, point, 17, false);
        }
        for (Point point : DIAGONAL_FROM_TOP_RIGHT) {
            this.drawNode(graphics2D2, point, 17, false);
        }
        for (Point point : DIAGONAL_FROM_BOTTOM_LEFT) {
            this.drawNode(graphics2D2, point, 17, false);
        }
        for (Point point : DIAGONAL_FROM_BOTTOM_RIGHT) {
            this.drawNode(graphics2D2, point, 17, false);
        }
        this.drawBoardPieces(graphics2D2, this.playerPieces, this.playerCharacter, this.playerMood, true, d);
        this.drawBoardPieces(graphics2D2, this.aiPieces, this.aiCharacter, this.aiMood, false, d);
        graphics2D2.setColor(TEXT_MAIN);
        graphics2D2.setFont(new Font("Malgun Gothic", 1, 14));
        graphics2D2.drawString("\ucd9c\ubc1c", Main.OUTER_NODES[0].x - 16, Main.OUTER_NODES[0].y + 6);
        graphics2D2.dispose();
        Graphics2D graphics2D3 = (Graphics2D)graphics2D.create();
        graphics2D3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        this.drawMovementAnimation(graphics2D3, d2, d3, d, rectangle);
        this.drawSelectableHints(graphics2D3);
        this.drawPendingMoveChoices(graphics2D3);
        this.drawTeamPieces(graphics2D3, this.playerPieces, this.playerCharacter, this.playerMood, true);
        this.drawTeamPieces(graphics2D3, this.aiPieces, this.aiCharacter, this.aiMood, false);
        graphics2D3.dispose();
    }

    private void drawBoardPieces(Graphics2D graphics2D, Point[] pointArray, int n, int n2, boolean bl, double d) {
        if (n < 0) {
            return;
        }
        Image image = this.loadCharacterImage(n, n2);
        LinkedHashMap<Integer, Integer> linkedHashMap = new LinkedHashMap<Integer, Integer>();
        for (int i = 0; i < pointArray.length; ++i) {
            int n3;
            Point point = pointArray[i];
            if (this.isFinishedState(point) || this.routeType(point) == -1 || this.isAnimatingPiece(bl, i) || (n3 = this.currentNodeId(this.routeType(point), this.stepIndex(point), false)) < 0) continue;
            linkedHashMap.put(n3, linkedHashMap.getOrDefault(n3, 0) + 1);
        }
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            this.drawBoardPieceToken(graphics2D, image, this.pointForNode((Integer)entry.getKey()), n, (Integer)entry.getValue(), d);
        }
    }

    private void drawBoardPieceToken(Graphics2D graphics2D, Image image, Point point, int n, int n2, double d) {
        if (image == null) {
            return;
        }
        int n3 = Math.max(58, (int)Math.round(58.0 / Math.max(0.01, d)));
        this.drawPieceToken(graphics2D, image, point.x, point.y, n, n2, n3);
    }

    private void drawSelectableHints(Graphics2D graphics2D) {
        if (this.pendingSelectablePieces.isEmpty() || this.playerCharacter < 0) {
            return;
        }
        Color color = this.characterColor(this.playerCharacter);
        for (int n : this.pendingSelectablePieces) {
            Point point = this.clickablePointForPiece(this.playerPieces, n);
            graphics2D.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 35));
            graphics2D.fillOval(point.x - 36, point.y - 36, 72, 72);
            graphics2D.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 70));
            graphics2D.fillOval(point.x - 28, point.y - 28, 56, 56);
            graphics2D.setColor(color);
            graphics2D.setStroke(new BasicStroke(2.5f));
            graphics2D.drawOval(point.x - 28, point.y - 28, 56, 56);
        }
    }

    private void drawPendingMoveChoices(Graphics2D graphics2D) {
        if (this.pendingMoveChoices.isEmpty()) {
            return;
        }
        for (PendingMoveChoice pendingMoveChoice : this.pendingMoveChoices) {
            Point point = pendingMoveChoice.anchorPoint;
            graphics2D.setColor(new Color(255, 236, 205, 90));
            graphics2D.fillOval(point.x - 24, point.y - 24, 48, 48);
            graphics2D.setColor(this.characterColor(this.playerCharacter));
            graphics2D.setStroke(new BasicStroke(3.0f));
            graphics2D.drawOval(point.x - 22, point.y - 22, 44, 44);
            pendingMoveChoice.hitArea = new Rectangle(point.x - 28, point.y - 28, 56, 56);
        }
    }

    private void drawMovementAnimation(Graphics2D graphics2D, double d, double d2, double d3, Rectangle rectangle) {
        if (!this.movementActive || this.movementCurrentPoint == null) {
            return;
        }
        Point point = this.movementCurrentPoint;
        int n = (int)Math.round(d + (double)(point.x - rectangle.x) * d3);
        int n2 = (int)Math.round(d2 + (double)(point.y - rectangle.y) * d3);
        Image image = this.loadCharacterImage(this.movementCharacter, this.movementMood);
        this.drawPieceToken(graphics2D, image, n, n2, this.movementCharacter, this.movementCount);
    }

    private void drawTeamPieces(Graphics2D graphics2D, Point[] pointArray, int n, int n2, boolean bl) {
        if (n < 0) {
            return;
        }
        Image image = this.loadCharacterImage(n, n2);
        for (int i = 0; i < pointArray.length; ++i) {
            Point point = pointArray[i];
            if (this.isFinishedState(point) || this.routeType(point) != -1 || this.isAnimatingPiece(bl, i)) continue;
            Point point2 = this.rackSlotPoint(bl, i);
            Composite composite = graphics2D.getComposite();
            graphics2D.setComposite(AlphaComposite.getInstance(3, bl && this.pendingSelectablePieces.contains(i) ? 1.0f : 0.92f));
            this.drawPieceToken(graphics2D, image, point2.x, point2.y, n, 1, 58);
            graphics2D.setComposite(composite);
        }
    }

    private boolean isAnimatingPiece(boolean bl, int n) {
        return this.movementActive && this.movementPlayerSide == bl && this.movementGroup.contains(n);
    }

    private void drawPieceToken(Graphics2D graphics2D, Image image, int n, int n2, int n3, int n4) {
        this.drawPieceToken(graphics2D, image, n, n2, n3, n4, 58);
    }

    private void drawPieceToken(Graphics2D graphics2D, Image image, int n, int n2, int n3, int n4, int n5) {
        if (image == null) {
            return;
        }
        Image image2 = this.scalePreserving(image, n5, n5);
        int n6 = image2.getWidth(null);
        int n7 = image2.getHeight(null);
        graphics2D.setColor(new Color(0, 0, 0, 28));
        int n8 = Math.max(24, (int)Math.round((double)n5 * 0.62));
        int n9 = Math.max(8, (int)Math.round((double)n5 * 0.17));
        graphics2D.fillOval(n - n8 / 2, n2 + n7 / 2 - n9 / 3, n8, n9);
        graphics2D.drawImage(image2, n - n6 / 2, n2 - n7 / 2, null);
        if (n4 > 1) {
            this.drawCounterBadge(graphics2D, n + 20, n2 - 18, n4, this.characterColor(n3));
        }
    }

    private Color characterColor(int n) {
        return n == 0 ? ACCENT_GIRL : ACCENT_BOY;
    }

    private void drawCounterBadge(Graphics2D graphics2D, int n, int n2, int n3, Color color) {
        graphics2D.setColor(new Color(255, 255, 255, 120));
        graphics2D.fillOval(n - 13, n2 - 11, 26, 26);
        graphics2D.setColor(color);
        graphics2D.fillOval(n - 12, n2 - 12, 24, 24);
        graphics2D.setColor(Color.WHITE);
        graphics2D.setFont(new Font("Malgun Gothic", 1, 12));
        String string = String.valueOf(n3);
        graphics2D.drawString(string, n - (string.length() == 1 ? 4 : 7), n2 + 4);
    }

    private void paintYut(Graphics2D graphics2D) {
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int n = 8;
        int n2 = 14;
        int n3 = Math.max(1, this.yutView.getWidth() - 16);
        int n4 = Math.max(1, this.yutView.getHeight() - 20);
        graphics2D2.setColor(CARD_SHADOW);
        graphics2D2.fillRoundRect(n + 3, n2 + 5, n3, n4, 26, 26);
        graphics2D2.setColor(CARD_BG);
        graphics2D2.fillRoundRect(n, n2, n3, n4, 26, 26);
        graphics2D2.setColor(CARD_BORDER);
        graphics2D2.setStroke(new BasicStroke(1.4f));
        graphics2D2.drawRoundRect(n, n2, n3, n4, 26, 26);
        int[] nArray = this.currentYutPattern;
        for (int i = 0; i < 4; ++i) {
            int n5 = n + 20 + i * 82;
            int n6 = n2 + n4 / 2 - 13;
            if (!this.yutAnimating && this.lastResult == 7 && i == 0) {
                n6 = n2 - 8;
                n5 = n + n3 - 62;
            }
            boolean bl = (this.yutAnimating || this.lastResult != 0) && nArray[i] == 1;
            graphics2D2.setColor(new Color(0, 0, 0, 18));
            graphics2D2.fillRoundRect(n5 + 2, n6 + 4, 56, 26, 18, 18);
            if (bl) {
                graphics2D2.setColor(new Color(232, 205, 166));
                graphics2D2.fillRoundRect(n5, n6, 56, 26, 18, 18);
                graphics2D2.setColor(new Color(148, 108, 70));
                graphics2D2.setStroke(new BasicStroke(2.0f));
                graphics2D2.drawRoundRect(n5, n6, 56, 26, 18, 18);
                graphics2D2.drawLine(n5 + 14, n6 + 6, n5 + 14, n6 + 20);
                graphics2D2.drawLine(n5 + 28, n6 + 6, n5 + 28, n6 + 20);
                graphics2D2.drawLine(n5 + 42, n6 + 6, n5 + 42, n6 + 20);
                if (i != 0) continue;
                graphics2D2.fillOval(n5 + 24, n6 + 9, 8, 8);
                continue;
            }
            graphics2D2.setColor(new Color(188, 142, 99));
            graphics2D2.fillRoundRect(n5, n6, 56, 26, 18, 18);
            graphics2D2.setColor(new Color(124, 86, 56));
            graphics2D2.setStroke(new BasicStroke(2.0f));
            graphics2D2.drawRoundRect(n5, n6, 56, 26, 18, 18);
            graphics2D2.drawArc(n5 + 9, n6 + 7, 38, 11, 0, 180);
            graphics2D2.drawArc(n5 + 9, n6 + 12, 38, 7, 0, 180);
        }
        graphics2D2.dispose();
    }

    private int sampleThrow(int[] nArray) {
        int[] nArray2;
        int n;
        int n2 = this.random.nextInt(17);
        if (n2 == 0) {
            n = 7;
            nArray2 = new int[]{1, 0, 0, 0};
        } else if (n2 == 1) {
            n = 6;
            nArray2 = new int[]{1, 0, 0, 0};
        } else if (n2 <= 4) {
            n = 1;
            nArray2 = new int[]{0, 0, 0, 1};
        } else if (n2 <= 10) {
            n = 2;
            nArray2 = new int[]{1, 1, 0, 0};
        } else if (n2 <= 14) {
            n = 3;
            nArray2 = new int[]{1, 1, 1, 0};
        } else if (n2 == 15) {
            n = 4;
            nArray2 = new int[]{1, 1, 1, 1};
        } else {
            n = 5;
            nArray2 = new int[]{0, 0, 0, 0};
        }
        System.arraycopy(nArray2, 0, nArray, 0, 4);
        return n;
    }

    private void drawPolyline(Graphics2D graphics2D, Point ... pointArray) {
        for (int i = 0; i < pointArray.length - 1; ++i) {
            graphics2D.drawLine(pointArray[i].x, pointArray[i].y, pointArray[i + 1].x, pointArray[i + 1].y);
        }
    }

    private void drawNode(Graphics2D graphics2D, Point point, int n, boolean bl) {
        graphics2D.setColor(Color.WHITE);
        graphics2D.fillOval(point.x - n, point.y - n, n * 2, n * 2);
        graphics2D.setColor(new Color(95, 73, 56));
        graphics2D.setStroke(new BasicStroke(2.0f));
        graphics2D.drawOval(point.x - n, point.y - n, n * 2, n * 2);
        if (bl) {
            int n2 = n - 8;
            graphics2D.drawOval(point.x - n2, point.y - n2, n2 * 2, n2 * 2);
        }
    }

    private Rectangle boardBounds() {
        int n = Integer.MAX_VALUE;
        int n2 = Integer.MAX_VALUE;
        int n3 = Integer.MIN_VALUE;
        int n4 = Integer.MIN_VALUE;
        for (Point point : OUTER_NODES) {
            n = Math.min(n, point.x);
            n2 = Math.min(n2, point.y);
            n3 = Math.max(n3, point.x);
            n4 = Math.max(n4, point.y);
        }
        n = Math.min(n, Main.CENTER.x);
        n2 = Math.min(n2, Main.CENTER.y);
        n3 = Math.max(n3, Main.CENTER.x);
        n4 = Math.max(n4, Main.CENTER.y);
        for (Point point : DIAGONAL_FROM_TOP_LEFT) {
            n = Math.min(n, point.x);
            n2 = Math.min(n2, point.y);
            n3 = Math.max(n3, point.x);
            n4 = Math.max(n4, point.y);
        }
        for (Point point : DIAGONAL_FROM_TOP_RIGHT) {
            n = Math.min(n, point.x);
            n2 = Math.min(n2, point.y);
            n3 = Math.max(n3, point.x);
            n4 = Math.max(n4, point.y);
        }
        for (Point point : DIAGONAL_FROM_BOTTOM_LEFT) {
            n = Math.min(n, point.x);
            n2 = Math.min(n2, point.y);
            n3 = Math.max(n3, point.x);
            n4 = Math.max(n4, point.y);
        }
        for (Point point : DIAGONAL_FROM_BOTTOM_RIGHT) {
            n = Math.min(n, point.x);
            n2 = Math.min(n2, point.y);
            n3 = Math.max(n3, point.x);
            n4 = Math.max(n4, point.y);
        }
        return new Rectangle(n - 40, n2 - 40, n3 - n + 80, n4 - n2 + 80);
    }

    private Point pointForNode(int n) {
        if (n >= 0 && n < OUTER_NODES.length) {
            return OUTER_NODES[n];
        }
        return switch (n) {
            case 24 -> CENTER;
            case 25 -> DIAGONAL_FROM_TOP_LEFT[0];
            case 26 -> DIAGONAL_FROM_TOP_LEFT[1];
            case 27 -> DIAGONAL_FROM_TOP_RIGHT[0];
            case 28 -> DIAGONAL_FROM_TOP_RIGHT[1];
            case 29 -> DIAGONAL_FROM_BOTTOM_LEFT[0];
            case 30 -> DIAGONAL_FROM_BOTTOM_LEFT[1];
            case 31 -> DIAGONAL_FROM_BOTTOM_RIGHT[0];
            case 32 -> DIAGONAL_FROM_BOTTOM_RIGHT[1];
            default -> CENTER;
        };
    }

    private Image loadCharacterImage(int n, int n2) {
        if (n < 0) {
            return null;
        }
        String string = n + ":" + n2;
        if (this.imageCache.containsKey(string)) {
            return this.imageCache.get(string);
        }
        String string2 = "images/" + CHARACTER_KEYS[n] + "_" + MOOD_SUFFIXES[n2] + ".png";
        try {
            BufferedImage bufferedImage = ImageIO.read(new File(string2));
            this.imageCache.put(string, bufferedImage);
            return bufferedImage;
        }
        catch (IOException iOException) {
            this.imageCache.put(string, null);
            return null;
        }
    }

    private Image scalePreserving(Image image, int n, int n2) {
        int n3 = image.getWidth(null);
        int n4 = image.getHeight(null);
        if (n3 <= 0 || n4 <= 0) {
            return image;
        }
        double d = Math.min((double)n / (double)n3, (double)n2 / (double)n4);
        int n5 = Math.max(1, (int)Math.round((double)n3 * d));
        int n6 = Math.max(1, (int)Math.round((double)n4 * d));
        return image.getScaledInstance(n5, n6, 4);
    }

    private static class AppButton
    extends JButton {
        private final Color fillColor;
        private final Color textColor;

        public AppButton(String string, Color color, Color color2) {
            super(string);
            this.fillColor = color;
            this.textColor = color2;
            this.setFocusPainted(false);
            this.setBorderPainted(false);
            this.setContentAreaFilled(false);
            this.setOpaque(false);
            this.setForeground(color2);
            this.setFont(new Font("Malgun Gothic", 1, 16));
            this.setCursor(new Cursor(12));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D graphics2D = (Graphics2D)graphics.create();
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color color = !this.isEnabled() ? new Color(this.fillColor.getRed(), this.fillColor.getGreen(), this.fillColor.getBlue(), 130) : (this.getModel().isPressed() ? this.fillColor.darker() : (this.getModel().isRollover() ? AppButton.brighten(this.fillColor, 10) : this.fillColor));
            graphics2D.setColor(new Color(0, 0, 0, 18));
            graphics2D.fillRoundRect(2, 4, this.getWidth() - 4, this.getHeight() - 4, 22, 22);
            graphics2D.setColor(color);
            graphics2D.fillRoundRect(0, 0, this.getWidth(), this.getHeight() - 2, 22, 22);
            graphics2D.setColor(new Color(255, 255, 255, 84));
            graphics2D.drawRoundRect(1, 1, this.getWidth() - 3, this.getHeight() - 5, 22, 22);
            graphics2D.dispose();
            super.paintComponent(graphics);
        }

        @Override
        public void updateUI() {
            super.updateUI();
            this.setForeground(this.textColor);
            this.setContentAreaFilled(false);
            this.setBorderPainted(false);
            this.setOpaque(false);
        }

        private static Color brighten(Color color, int n) {
            return new Color(Math.min(255, color.getRed() + n), Math.min(255, color.getGreen() + n), Math.min(255, color.getBlue() + n), color.getAlpha());
        }
    }

    private static class AppMenuButton
    extends JButton {
        private final Color fillColor;
        private final Color textColor;

        public AppMenuButton(String string, Color color, Color color2) {
            super(string);
            this.fillColor = color;
            this.textColor = color2;
            this.setFocusPainted(false);
            this.setBorderPainted(false);
            this.setContentAreaFilled(false);
            this.setOpaque(false);
            this.setForeground(color2);
            this.setFont(new Font("Malgun Gothic", 1, 20));
            this.setCursor(new Cursor(12));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D graphics2D = (Graphics2D)graphics.create();
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color color = !this.isEnabled() ? new Color(this.fillColor.getRed(), this.fillColor.getGreen(), this.fillColor.getBlue(), 130) : (this.getModel().isPressed() ? this.fillColor.darker() : (this.getModel().isRollover() ? AppMenuButton.brighten(this.fillColor, 15) : this.fillColor));
            graphics2D.setColor(new Color(0, 0, 0, 25));
            graphics2D.fillRoundRect(2, 6, this.getWidth() - 4, this.getHeight() - 6, 26, 26);
            graphics2D.setColor(color);
            graphics2D.fillRoundRect(0, 0, this.getWidth(), this.getHeight() - 4, 26, 26);
            graphics2D.setColor(new Color(255, 255, 255, 90));
            graphics2D.drawRoundRect(1, 1, this.getWidth() - 3, this.getHeight() - 6, 26, 26);
            graphics2D.dispose();
            super.paintComponent(graphics);
        }

        @Override
        public void updateUI() {
            super.updateUI();
            this.setForeground(this.textColor);
            this.setContentAreaFilled(false);
            this.setBorderPainted(false);
            this.setOpaque(false);
        }

        private static Color brighten(Color color, int n) {
            return new Color(Math.min(255, color.getRed() + n), Math.min(255, color.getGreen() + n), Math.min(255, color.getBlue() + n), color.getAlpha());
        }
    }

    private static final class PendingMoveChoice {
        private final int pieceIndex;
        private final int result;
        private final Point anchorPoint;
        private final Point forcedTargetState;
        private Rectangle hitArea = new Rectangle();

        private PendingMoveChoice(int n, int n2, Point point, Point point2) {
            this.pieceIndex = n;
            this.result = n2;
            this.anchorPoint = point;
            this.forcedTargetState = point2;
        }
    }

    private static final class MovePlan {
        private final List<Integer> group;
        private final List<Point> path;
        private final Point targetState;

        private MovePlan(List<Integer> list, List<Point> list2, Point point) {
            this.group = list;
            this.path = list2;
            this.targetState = point;
        }

        private List<Integer> group() {
            return this.group;
        }

        private List<Point> path() {
            return this.path;
        }

        private Point targetState() {
            return this.targetState;
        }
    }

    private static final class AiMoveCandidate {
        private final int id;
        private final int pieceIndex;
        private final int result;
        private final Point forcedTargetState;
        private final String summary;
        private String reason;

        private AiMoveCandidate(int n, int n2, int n3, Point point, String string) {
            this.id = n;
            this.pieceIndex = n2;
            this.result = n3;
            this.forcedTargetState = point;
            this.summary = string;
        }
    }
}
