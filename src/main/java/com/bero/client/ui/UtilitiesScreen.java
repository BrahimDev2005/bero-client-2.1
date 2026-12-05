package com.bero.client.ui;

import com.bero.client.BeroClientMod;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public class UtilitiesScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget calcInput;
    private TextFieldWidget noteInput;
    private String calcResult = "Tip: Enter e.g. 64*12 or 250000+150000 or 1000000/64";
    private long stopwatchStart = 0L;
    private boolean stopwatchRunning = false;
    private long stopwatchAccumMs = 0L;

    public UtilitiesScreen(Screen parent) {
        super(Text.literal("BeroClient No-Alt-Tab Utilities"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int panelW = Math.min(500, this.width - 24);
        int panelX = (this.width - panelW) / 2;

        // Calculator
        this.calcInput = new TextFieldWidget(this.textRenderer, panelX, 46, panelW - 96, 20, Text.literal("Math"));
        this.addDrawableChild(this.calcInput);
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Calculate"), b -> evaluateCalc())
                .dimensions(panelX + panelW - 90, 46, 90, 20).build());

        // Scratchpad Note
        this.noteInput = new TextFieldWidget(this.textRenderer, panelX, 98, panelW - 96, 20, Text.literal("Quick Note"));
        this.noteInput.setMaxLength(200);
        this.noteInput.setText(BeroClientMod.CONFIG.getScratchpadNote());
        this.addDrawableChild(this.noteInput);
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Save Note"), b ->
                BeroClientMod.CONFIG.setScratchpadNote(this.noteInput.getText())
        ).dimensions(panelX + panelW - 90, 98, 90, 20).build());

        // Stopwatch + Waypoint Saver
        int rowY = 132;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Start/Pause Watch"), b -> toggleStopwatch())
                .dimensions(panelX, rowY, 120, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset Watch"), b -> {
            stopwatchRunning = false;
            stopwatchAccumMs = 0L;
        }).dimensions(panelX + 126, rowY, 90, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Save Current XYZ"), b -> saveWaypoint())
                .dimensions(panelX + 222, rowY, 120, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back to Hub"), b -> this.close())
                .dimensions(panelX + panelW - 95, this.height - 28, 95, 20).build());
    }

    private void evaluateCalc() {
        String expr = calcInput.getText().replace(" ", "");
        try {
            double res;
            if (expr.contains("+")) {
                String[] p = expr.split("\\+", 2);
                res = Double.parseDouble(p[0]) + Double.parseDouble(p[1]);
            } else if (expr.contains("-")) {
                String[] p = expr.split("-", 2);
                res = Double.parseDouble(p[0]) - Double.parseDouble(p[1]);
            } else if (expr.contains("*")) {
                String[] p = expr.split("\\*", 2);
                res = Double.parseDouble(p[0]) * Double.parseDouble(p[1]);
            } else if (expr.contains("/")) {
                String[] p = expr.split("/", 2);
                res = Double.parseDouble(p[0]) / Double.parseDouble(p[1]);
            } else {
                res = Double.parseDouble(expr);
            }
            calcResult = String.format("Result: %,.2f  (Stacks: %.2f)", res, res / 64.0);
        } catch (Exception e) {
            calcResult = "Invalid format! Use simple A+B, A-B, A*B, or A/B.";
        }
    }

    private void toggleStopwatch() {
        if (stopwatchRunning) {
            stopwatchAccumMs += System.currentTimeMillis() - stopwatchStart;
            stopwatchRunning = false;
        } else {
            stopwatchStart = System.currentTimeMillis();
            stopwatchRunning = true;
        }
    }

    private void saveWaypoint() {
        if (this.client != null && this.client.player != null) {
            String wp = String.format("XYZ: %.0f, %.0f, %.0f",
                    this.client.player.getX(), this.client.player.getY(), this.client.player.getZ());
            BeroClientMod.CONFIG.addWaypoint(wp);
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xCC090F1E);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.renderBackground(context, mouseX, mouseY, deltaTicks);
        int accent = 0xFFBD93F9;
        int panelW = Math.min(500, this.width - 24);
        int panelX = (this.width - panelW) / 2;

        context.fill(panelX, 10, panelX + panelW, 32, 0xE60F172A);
        context.fill(panelX, 30, panelX + panelW, 32, accent);
        context.drawTextWithShadow(this.textRenderer, Text.literal("IN-GAME UTILITIES: CALCULATOR, NOTES, STOPWATCH & WAYPOINTS"), panelX + 8, 17, accent);

        context.drawTextWithShadow(this.textRenderer, Text.literal(calcResult), panelX, 72, 0xFF4ADE80);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Persistent Scratchpad Note:"), panelX, 86, 0xFFCBD5E1);

        long totalMs = stopwatchAccumMs + (stopwatchRunning ? (System.currentTimeMillis() - stopwatchStart) : 0L);
        long sec = totalMs / 1000L;
        context.drawTextWithShadow(this.textRenderer,
                Text.literal(String.format("Stopwatch: %02d:%02d.%d", sec / 60, sec % 60, (totalMs % 1000L) / 100L)),
                panelX + 352, 138, 0xFF38BDF8);

        // Saved Waypoints
        int wpY = 164;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Saved Local Coordinate Book:"), panelX, wpY, 0xFFFACC15);
        List<String> wps = BeroClientMod.CONFIG.getSavedWaypoints();
        for (int i = 0; i < Math.min(5, wps.size()); i++) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("- " + wps.get(i)), panelX + 6, wpY + 14 + i * 12, 0xFFE2E8F0);
        }

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
