import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Properties;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;


public class LauncherApp extends JFrame {
    private JButton btn1, btn2, btn3, btnSettings;
    private Properties config;
    private static final String USER_CONFIG_DIR = System.getProperty("user.home") + File.separator + ".osu_run";
    private static final String USER_CONFIG_FILE = USER_CONFIG_DIR + File.separator + "config.properties";

    public LauncherApp() {
        setTitle("软件启动器");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 760);
        setLocationRelativeTo(null);
        setResizable(false);

        // 设置窗口图标
        try {
            Image icon = new ImageIcon("res/co.png").getImage();
            setIconImage(icon);
        } catch (Exception e) {
            // 忽略图标加载失败
        }

        loadConfig();
        String bgPath = config.getProperty("background", "");
        BgPanel mainPanel = new BgPanel(bgPath);

        // 主面板
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        mainPanel.add(panel);

        // 顶部面板优化：标题和设置按钮分开排列
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        // 标题
        JLabel title = new JLabel("OSU启动器", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.BOLD, 28));
        title.setForeground(new Color(60, 90, 180));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        topPanel.add(title);

        // 设置按钮行
        JPanel settingsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        settingsRow.setOpaque(false);
        btnSettings = new JButton("设置");
        btnSettings.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btnSettings.setFocusPainted(false);
        btnSettings.setBackground(new Color(220, 220, 220));
        btnSettings.setForeground(new Color(60, 90, 180));
        btnSettings.setBorder(new RoundedBorder(14, new Color(180, 180, 180)));
        btnSettings.setPreferredSize(new Dimension(60, 36));
        settingsRow.add(btnSettings);
        topPanel.add(settingsRow);

        panel.add(topPanel);

        // 按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 0));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 36, 40));

        btn1 = createRoundButton("启动数位板驱动", new Color(33, 150, 243));
        btn2 = createRoundButton("启动老版本osu", new Color(221, 160, 221));
        btn3 = createRoundButton("启动lazer_osu", new Color(255, 193, 7));

        btnPanel.add(btn1);
        btnPanel.add(btn2);
        btnPanel.add(btn3);
        panel.add(btnPanel);

        setContentPane(mainPanel);

        btn1.addActionListener(e -> launchApp("app1"));
        btn2.addActionListener(e -> launchApp("app2"));
        btn3.addActionListener(e -> launchApp("app3"));
        btnSettings.addActionListener(e -> {
            showSettingsDialog();
            // 重新加载背景图
            String newBgPath = config.getProperty("background", "");
            mainPanel.bgImage = (newBgPath != null && !newBgPath.isEmpty()) ? new ImageIcon(newBgPath).getImage() : null;
            mainPanel.repaint();
        });

        setVisible(true);
    }

    // 创建圆角按钮
    private JButton createRoundButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setBorder(new RoundedBorder(16, bgColor.darker()));
        btn.setPreferredSize(new Dimension(220, 32));
        return btn;
    }

    // 圆角边框类
    static class RoundedBorder extends AbstractBorder implements Border {
        private int radius;
        private Color borderColor;
        public RoundedBorder(int radius, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
        }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            g.setColor(borderColor);
            g.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        }
        public Insets getBorderInsets(Component c) {
            return new Insets(radius/2, radius/2, radius/2, radius/2);
        }
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = insets.top = insets.bottom = radius/2;
            return insets;
        }
        public boolean isBorderOpaque() {
            return false;
        }
    }

    // 主面板支持背景图，带透明度
    class BgPanel extends JPanel {
        public Image bgImage;
        public BgPanel(String imgPath) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(new Color(245, 248, 255));
            if (imgPath != null && !imgPath.isEmpty()) {
                try {
                    bgImage = new ImageIcon(imgPath).getImage();
                } catch (Exception e) {
                    bgImage = null;
                }
            }
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImage != null) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
                g2d.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                g2d.dispose();
            }
        }
    }

    private void loadConfig() {
        config = new Properties();
        File configFile = new File(USER_CONFIG_FILE);
        // 首次运行自动复制jar内资源到用户目录
        if (!configFile.exists()) {
            try {
                File dir = new File(USER_CONFIG_DIR);
                if (!dir.exists()) dir.mkdirs();
                try (InputStream in = getClass().getResourceAsStream("/config.properties");
                     OutputStream out = new FileOutputStream(configFile)) {
                    if (in != null) {
                        byte[] buf = new byte[4096];
                        int len;
                        while ((len = in.read(buf)) != -1) {
                            out.write(buf, 0, len);
                        }
                    }
                }
            } catch (Exception e) {
                // 忽略
            }
        }
        // 读取用户目录配置
        try (FileInputStream fis = new FileInputStream(configFile)) {
            config.load(fis);
        } catch (IOException e) {
            // 文件不存在时忽略
        }
    }

    private void saveConfig() {
        File configFile = new File(USER_CONFIG_FILE);
        try (FileOutputStream fos = new FileOutputStream(configFile)) {
            config.store(fos, "App launch paths");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "保存配置失败: " + e.getMessage());
        }
    }

    private void launchApp(String key) {
        String path = config.getProperty(key, "");
        if (path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先设置启动路径！");
            return;
        }
        try {
            Runtime.getRuntime().exec(path);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "启动失败: " + ex.getMessage());
        }
    }

    private void showSettingsDialog() {
        JDialog dialog = new JDialog(this, "设置启动路径", true);
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new GridLayout(4, 2, 12, 18));
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        fieldsPanel.setBackground(new Color(245, 248, 255));

        JTextField tf1 = new JTextField(config.getProperty("app1", ""));
        JTextField tf2 = new JTextField(config.getProperty("app2", ""));
        JTextField tf3 = new JTextField(config.getProperty("app3", ""));
        JTextField tfBg = new JTextField(config.getProperty("background", ""));

        JLabel l1 = new JLabel("按钮1路径:");
        l1.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        JLabel l2 = new JLabel("按钮2路径:");
        l2.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        JLabel l3 = new JLabel("按钮3路径:");
        l3.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        JLabel lBg = new JLabel("主页面背景图:");
        lBg.setFont(new Font("微软雅黑", Font.PLAIN, 16));

        JButton btnChoose1 = new JButton("选择文件");
        btnChoose1.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btnChoose1.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            int ret = chooser.showOpenDialog(dialog);
            if (ret == JFileChooser.APPROVE_OPTION) {
                tf1.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        JButton btnChoose2 = new JButton("选择文件");
        btnChoose2.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btnChoose2.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            int ret = chooser.showOpenDialog(dialog);
            if (ret == JFileChooser.APPROVE_OPTION) {
                tf2.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        JButton btnChoose3 = new JButton("选择文件");
        btnChoose3.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btnChoose3.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            int ret = chooser.showOpenDialog(dialog);
            if (ret == JFileChooser.APPROVE_OPTION) {
                tf3.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        JButton btnChooseBg = new JButton("选择文件");
        btnChooseBg.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btnChooseBg.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            int ret = chooser.showOpenDialog(dialog);
            if (ret == JFileChooser.APPROVE_OPTION) {
                tfBg.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel panel1 = new JPanel(new BorderLayout());
        panel1.setOpaque(false);
        panel1.add(tf1, BorderLayout.CENTER);
        panel1.add(btnChoose1, BorderLayout.EAST);
        JPanel panel2 = new JPanel(new BorderLayout());
        panel2.setOpaque(false);
        panel2.add(tf2, BorderLayout.CENTER);
        panel2.add(btnChoose2, BorderLayout.EAST);
        JPanel panel3 = new JPanel(new BorderLayout());
        panel3.setOpaque(false);
        panel3.add(tf3, BorderLayout.CENTER);
        panel3.add(btnChoose3, BorderLayout.EAST);
        JPanel bgPanel = new JPanel(new BorderLayout());
        bgPanel.setOpaque(false);
        bgPanel.add(tfBg, BorderLayout.CENTER);
        bgPanel.add(btnChooseBg, BorderLayout.EAST);

        fieldsPanel.add(l1); fieldsPanel.add(panel1);
        fieldsPanel.add(l2); fieldsPanel.add(panel2);
        fieldsPanel.add(l3); fieldsPanel.add(panel3);
        fieldsPanel.add(lBg); fieldsPanel.add(bgPanel);

        dialog.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 18, 10));
        btnPanel.setBackground(new Color(245, 248, 255));

        JButton btnSave = createRoundButton("保存", new Color(76, 175, 80));
        btnSave.setFont(new Font("微软雅黑", Font.BOLD, 16));
        btnSave.setPreferredSize(new Dimension(90, 38));
        JButton btnCancel = createRoundButton("取消", new Color(120, 120, 120));
        btnCancel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        btnCancel.setPreferredSize(new Dimension(90, 38));

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> {
            config.setProperty("app1", tf1.getText().trim());
            config.setProperty("app2", tf2.getText().trim());
            config.setProperty("app3", tf3.getText().trim());
            config.setProperty("background", tfBg.getText().trim());
            saveConfig();
            dialog.dispose();
        });
        btnCancel.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LauncherApp::new);
    }
}