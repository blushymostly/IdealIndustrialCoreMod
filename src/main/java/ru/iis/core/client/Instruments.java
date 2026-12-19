package ru.iis.core.client;

import alexiil.mods.load.MinecraftDisplayer;
import alexiil.mods.load.json.ImageRender;
import static org.lwjgl.opengl.GL11.*;

public final class Instruments {
    // Inside edges of the eight glass windows on frame22, in the 1920x1080 scene.
    private static final int[] LAMPS = {741, 772, 803, 832, 1069, 1098, 1129, 1159};

    public static void draw(MinecraftDisplayer screen, ImageRender item, String text,
                            double progress, int width, int height) {
        switch (String.valueOf(item.comment)) {
            case "Main progress bar":
            case "Secondary progress bar":
            case "Secondary progress fill":
            case "Secondary progress percentage":
                return;
            case "Main progress fill":
                lamps(width, height, progress);
                return;
            case "Main progress percentage":
                centered(screen, item, null, progress, width, height,
                        width / 2f, height * (811f / 1080),
                        Math.min(width / 880f, height / 500f));
                return;
            case "Main progress text":
                // Reserve the bottom display for live status and the native rotating tip.
                float half = Math.min(width / 2f, Math.max(179f, width * .203f));
                shade(width / 2f - half, height - 39, width / 2f + half, height, .91f);
                status(screen, item, text, progress, width, height, 20);
                return;
            case "Secondary progress text":
                // Only present for nested stages. Keep the sky clear.
                if (!Double.isNaN(progress)) text += "   " + (int)(100 * progress) + "%";
                status(screen, item, text, progress, width, height, 32);
                return;
            default:
                screen.drawImageRender(item, text, progress);
        }
    }

    private static void status(MinecraftDisplayer screen, ImageRender item, String text,
                               double progress, int w, int h, int baseline) {
        if (text == null || text.isEmpty()) return;
        float available = Math.min(w, Math.max(358f, w * .406f)) - 12;
        centered(screen, item, text, progress, w, h, w / 2f, h - baseline,
                Math.min(1f, available / (text.length() * 6f)));
    }

    private static void centered(MinecraftDisplayer screen, ImageRender item, String text,
                                 double progress, int w, int h, float x, float y, float scale) {
        glPushMatrix();
        try {
            glTranslatef(x, y, 0);
            glScalef(scale, scale, 1);
            glTranslatef(item.position.x - w / 2f, item.position.y - h / 2f, 0);
            screen.drawImageRender(item, text, progress);
        } finally {
            glPopMatrix();
        }
    }

    // Use BLS's vertex path: Angelica's core-profile renderer cannot redirect glRectf.
    private static void quad(float left, float top, float right, float bottom) {
        glBegin(GL_QUADS);
        glVertex3d(left, bottom, 0);
        glVertex3d(right, bottom, 0);
        glVertex3d(right, top, 0);
        glVertex3d(left, top, 0);
        glEnd();
    }

    private static void shade(float left, float top, float right, float bottom, float opacity) {
        glDisable(GL_TEXTURE_2D);
        glColor4f(.008f, .036f, .067f, opacity);
        quad(left, top, right, bottom);
        glColor4f(1, 1, 1, 1);
        glEnable(GL_TEXTURE_2D);
    }

    private static void lamps(int w, int h, double progress) {
        glPushMatrix();
        glDisable(GL_TEXTURE_2D);
        try {
            glScalef(w / 1920f, h / 1080f, 1);
            for (int i = 0; i < LAMPS.length; i++) {
                float x = LAMPS[i];
                float fill = (float)Math.max(0, Math.min(1, progress * LAMPS.length - i));
                glColor4f(.01f, .06f, .09f, .89f);
                quad(x, 765, x + 20, 798);
                if (fill > 0) {
                    glColor4f(1, .59f, .05f, .95f);
                    quad(x, 766, x + 20 * fill, 797);
                    glColor4f(1, .91f, .54f, .9f);
                    quad(x, 770, x + 20 * fill, 793);
                }
            }
        } finally {
            glColor4f(1, 1, 1, 1);
            glEnable(GL_TEXTURE_2D);
            glPopMatrix();
        }
    }
}

