package org.example;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.ptr.IntByReference;

import javax.swing.*;
import java.awt.*;

public class OpenWindowsLister {
    public static void main(String[] args) {

        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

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

                textArea.append(String.format(
                        "PID=%-8d HWND=%-12d %s%n",
                        pid.getValue(),
                        Pointer.nativeValue(hwnd.getPointer()),
                        title
                ));
            }

            return true;
        }, null);

        JFrame frame = new JFrame("Open Windows");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 600);

        JScrollPane scrollPane = new JScrollPane(textArea);
        frame.add(scrollPane);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
