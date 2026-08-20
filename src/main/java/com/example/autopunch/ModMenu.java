package com.example.autopunch;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ModMenu extends Screen {
    private int sliderX = 0;
    private boolean isDragging = false;
    
    public ModMenu() {
        super(Text.literal("AutoPunch Menu"));
    }
    
    @Override
    protected void init() {
        sliderX = width / 2 - 100 + (int)((AutoPunchClient.delay - 0.5f) / 4.5f * 200);
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Dark transparent background
        this.renderBackground(context, mouseX, mouseY, delta);
        
        // Main menu panel (black with transparency)
        int panelWidth = 300;
        int panelHeight = 250;
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;
        
        // Draw semi-transparent black background
        context.fillGradient(panelX - 5, panelY - 5, panelX + panelWidth + 5, panelY + panelHeight + 5, 
            0xAA000000, 0xAA000000);
        
        // Header with sword icon
        int headerY = panelY + 10;
        
        // Draw sword icon (simple white sword shape)
        drawSwordIcon(context, panelX + panelWidth / 2 - 15, headerY, 30, 30);
        
        // Title
        context.drawCenteredTextWithShadow(textRenderer, "AutoPunch", panelX + panelWidth / 2, headerY + 35, 0xFFFFFF);
        
        // Settings section
        int settingsStartY = headerY + 80;
        
        // Delay label and value
        context.drawText(textRenderer, "Delay: " + String.format("%.1f", AutoPunchClient.delay) + "s", 
            panelX + 20, settingsStartY, 0xFFFFFF, true);
        
        // Delay slider background
        int sliderY = settingsStartY + 20;
        context.fill(panelX + 20, sliderY, panelX + 220, sliderY + 20, 0xFF404040);
        context.fill(panelX + 20, sliderY, sliderX, sliderY + 20, 0xFFFFFFFF);
        
        // Target options
        int optionY = settingsStartY + 60;
        String playersText = AutoPunchClient.hitPlayers ? "[X] Players" : "[ ] Players";
        String mobsText = AutoPunchClient.hitHostileMobs ? "[X] Hostile Mobs" : "[ ] Hostile Mobs";
        String weaponText = AutoPunchClient.onlyWeapon ? "[X] Only Weapon" : "[ ] Only Weapon";
        
        context.drawText(textRenderer, playersText, panelX + 20, optionY, 0xFFFFFF, true);
        context.drawText(textRenderer, mobsText, panelX + 20, optionY + 25, 0xFFFFFF, true);
        context.drawText(textRenderer, weaponText, panelX + 20, optionY + 50, 0xFFFFFF, true);
        
        // Close button
        int buttonY = panelY + panelHeight - 40;
        context.fill(panelX + 100, buttonY, panelX + 200, buttonY + 30, 0xFF606060);
        context.drawCenteredTextWithShadow(textRenderer, "Close (ESC)", panelX + 150, buttonY + 10, 0xFFFFFF);
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    private void drawSwordIcon(DrawContext context, int x, int y, int width, int height) {
        // Simple sword shape using rectangles
        int swordColor = 0xFFFFFF; // White
        
        // Blade
        context.fill(x + width/2 - 3, y + 5, x + width/2 + 3, y + height - 10, swordColor);
        
        // Tip
        context.fill(x + width/2 - 2, y, x + width/2 + 2, y + 8, swordColor);
        
        // Crossguard
        context.fill(x + width/2 - 12, y + height - 12, x + width/2 + 12, y + height - 8, swordColor);
        
        // Handle
        context.fill(x + width/2 - 4, y + height - 10, x + width/2 + 4, y + height - 4, swordColor);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        isDragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            int sliderY = (height - 250) / 2 + 100;
            if (mouseX >= width / 2 - 100 && mouseX <= width / 2 + 100 &&
                mouseY >= sliderY && mouseY <= sliderY + 20) {
                isDragging = true;
                updateSlider((float)mouseX);
            }
            
            // Click on options
            int optionY = (height - 250) / 2 + 150;
            if (mouseX >= width / 2 - 130 && mouseX <= width / 2 + 130) {
                if (mouseY >= optionY && mouseY <= optionY + 20) {
                    AutoPunchClient.hitPlayers = !AutoPunchClient.hitPlayers;
                } else if (mouseY >= optionY + 25 && mouseY <= optionY + 45) {
                    AutoPunchClient.hitHostileMobs = !AutoPunchClient.hitHostileMobs;
                } else if (mouseY >= optionY + 50 && mouseY <= optionY + 70) {
                    AutoPunchClient.onlyWeapon = !AutoPunchClient.onlyWeapon;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDragging && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            updateSlider((float)mouseX);
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
    
    private void updateSlider(float mouseX) {
        int minX = width / 2 - 100;
        int maxX = width / 2 + 100;
        sliderX = Math.max(minX, Math.min(maxX, (int)mouseX));
        
        // Calculate delay from slider position (0.5 to 5.0 seconds)
        float ratio = (float)(sliderX - minX) / (maxX - minX);
        AutoPunchClient.delay = 0.5f + ratio * 4.5f;
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
    
    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
