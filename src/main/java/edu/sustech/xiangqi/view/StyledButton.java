package edu.sustech.xiangqi.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 自定义圆角按钮：在原生 JButton 的基础上增加配色、字体、手型光标和悬停/按下效果。
 */
public class StyledButton extends JButton {
    // 按钮三种状态下的背景色
    private final Color normalColor = new Color(139, 69, 19);   // 正常状态：深棕色
    private final Color hoverColor = new Color(170, 90, 30);    // 鼠标悬停：浅棕色
    private final Color pressedColor = new Color(110, 55, 15);  // 按下状态：更深棕色

    // 记录鼠标是否悬停在按钮上
    private boolean hovered = false;

    public StyledButton(String text) {
        super(text);

        // 关闭 LookAndFeel 的默认背景、焦点框和边框，改用 paintComponent 自己绘制
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(false);

        // 统一文字、字体和鼠标样式
        setForeground(Color.WHITE);
        setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // 鼠标进入/离开时切换悬停状态并重绘
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    /**
     * 绘制圆角背景，然后交给 JButton 绘制文字。
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        // 开启抗锯齿，让圆角边缘更平滑
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // 根据按下/悬停状态选择背景色
        Color color = normalColor;
        if (getModel().isPressed()) {
            color = pressedColor;
        } else if (hovered) {
            color = hoverColor;
        }

        g2.setColor(color);
        // 绘制圆角矩形背景，18 是圆角半径
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        g2.dispose();

        // 调用 JButton 原有绘制逻辑显示按钮文字
        super.paintComponent(g);
    }
}
