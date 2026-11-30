/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.oop.core.finals.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;



/**
 * Custom Swing panel that paints a smooth rounded-rectangle background.
 *
 * <p>OOP Pillars &amp; Concepts Used:
 * <ul>
 *   <li><b>Encapsulation:</b> Private {@code arc} field accessed and mutated via {@code getArc()} and {@code setArc(int)}.</li>
 *   <li><b>Inheritance:</b> Extends {@code javax.swing.JPanel} to reuse Swing container and layout behavior.</li>
 *   <li><b>Polymorphism (Method Overriding):</b> Overrides {@code paintComponent(Graphics)} to customize rendering.</li>
 * </ul>
 *
 * @author Admin
 */
public class RoundedPanel extends JPanel { // [OOP: Inheritance] Extends Swing JPanel to inherit container and component behavior

    private int arc = 30; // [OOP: Encapsulation] Private corner-radius field hidden from direct external modification

    public RoundedPanel() { // Default constructor initializing the rounded panel
        setOpaque(false); // Make panel transparent so only the custom rounded shape is painted
    }

    public int getArc() { return arc; } // [OOP: Encapsulation] Public getter returning the corner arc radius
    public void setArc(int arc) { this.arc = arc; repaint(); } // [OOP: Encapsulation] Public setter updating corner radius and triggering repaint

    @Override // [OOP: Polymorphism - Method Overriding] Overrides JPanel/JComponent paintComponent for custom rendering
    protected void paintComponent(Graphics g) { // Custom painting hook invoked by Swing's repaint pipeline
        Graphics2D g2 = (Graphics2D) g.create(); // Create a Graphics2D copy so rendering state changes stay isolated
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Enable anti-aliasing for smooth rounded corners
        g2.setColor(getBackground()); // Use the panel's configured background color for the fill
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc); // Draw a filled rounded rectangle spanning the panel bounds
        g2.dispose(); // Release the temporary Graphics2D context resources
        super.paintComponent(g); // Delegate remaining component painting (e.g., borders/children) to JPanel
    }
}