package com.github.kdgaming0.scaleme.preview;

import org.joml.Matrix4f;

public final class PreviewViewport {
    private static boolean active;
    private static float widthFraction = 1.0F;
    private static float centerFraction = 0.5F;
    private static int x;
    private static int width;
    private static int y;
    private static int height;
    private static boolean drawingHud;
    private static int generation;
    private static Object handProjection;

    private PreviewViewport() {
    }

    public static void set(int screenWidth, int x, int width, int y, int height) {
        PreviewViewport.x = x;
        PreviewViewport.width = width;
        PreviewViewport.y = y;
        PreviewViewport.height = height;
        float newWidth = (float) width / screenWidth;
        float newCenter = (x + width / 2.0F) / screenWidth;
        if (active && newWidth == widthFraction && newCenter == centerFraction) return;

        active = true;
        widthFraction = newWidth;
        centerFraction = newCenter;
        generation++;
    }

    public static void clear() {
        if (!active) return;
        active = false;
        widthFraction = 1.0F;
        centerFraction = 0.5F;
        generation++;
    }

    public static boolean active() {
        return active;
    }

    public static void setHandProjection(Object projection) {
        handProjection = projection;
    }

    public static boolean isHandProjection(Object projection) {
        return projection == handProjection;
    }

    public static int generation() {
        return generation;
    }

    public static float widthFraction() {
        return widthFraction;
    }

    public static float centerNdc() {
        return centerFraction * 2.0F - 1.0F;
    }

    // The world is built with its aspect times widthFraction, then squeezed and moved into the viewport.
    public static Matrix4f fitView(Matrix4f perspective) {
        return perspective.mulLocal(new Matrix4f().translation(centerNdc(), 0.0F, 0.0F).scale(widthFraction, 1.0F, 1.0F));
    }

    // The hands keep the full aspect and are shrunk whole onto the viewport's bottom edge.
    public static Matrix4f fitHands(Matrix4f perspective) {
        return perspective.mulLocal(new Matrix4f().translation(centerNdc(), widthFraction - 1.0F, 0.0F).scale(widthFraction, widthFraction, 1.0F));
    }

    public static int x() {
        return x;
    }

    public static int width() {
        return width;
    }

    public static int y() {
        return y;
    }

    public static int height() {
        return height;
    }

    public static void setDrawingHud(boolean drawing) {
        drawingHud = drawing;
    }

    public static boolean drawingHud() {
        return drawingHud;
    }
}
