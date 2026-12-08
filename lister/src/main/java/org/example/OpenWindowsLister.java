package org.example;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.ptr.IntByReference;

public class OpenWindowsLister {
    public static void main(String[] args) {
        User32.INSTANCE.EnumWindows((hwnd, data) -> {

            if (!User32.INSTANCE.IsWindowVisible(hwnd)) {
                return true;
            }

            char[] buffer = new char[1024];
            User32.INSTANCE.GetWindowText(hwnd, buffer, buffer.length);

            String title = Native.toString(buffer);

            if (title != null && !title.isBlank()) {
                IntByReference pid = new IntByReference();
                User32.INSTANCE.GetWindowThreadProcessId(hwnd, pid);

                System.out.printf(
                        "HWND=%s, PID=%d, Title=%s%n",
                        Pointer.nativeValue(hwnd.getPointer()),
                        pid.getValue(),
                        title
                );
            }

            return true;
        }, null);
    }
}
