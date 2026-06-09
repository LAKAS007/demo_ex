package com.store.util;

import com.store.model.User;

public final class Session {
    private static User currentUser;
    private static boolean editorOpen = false;

    private Session() {}

    public static User getCurrentUser() { return currentUser; }
    public static void setCurrentUser(User u) { currentUser = u; }
    public static void clear() { currentUser = null; }

    public static boolean isEditorOpen() { return editorOpen; }
    public static void setEditorOpen(boolean v) { editorOpen = v; }
}
