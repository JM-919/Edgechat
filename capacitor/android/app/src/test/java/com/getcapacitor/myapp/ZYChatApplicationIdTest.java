package com.getcapacitor.myapp;

import static org.junit.Assert.assertEquals;

import com.zy.chat.MainActivity;
import org.junit.Test;

public class ZYChatApplicationIdTest {
    @Test
    public void mainActivityUsesProductionPackage() {
        assertEquals("com.zy.chat", MainActivity.class.getPackageName());
    }
}
