package com.example.memorycardgames;

/**
 * Các event marker dùng với EventBus
 */
public final class Events {
    private Events() {} // Không cho khởi tạo

    /** Event: bắt đầu game */
    public static class GameStart {}

    /** Event: quay về Main Menu */
    public static class ReturnToMenu {}

    /** Event: hiển thị Settings */
    public static class ShowSettings {}

    /** Event: hiển thị Exit/Confirm */
    public static class ShowExit {}
}
