/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc.gui;

import java.awt.Color;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 *
 * @author mo-lave
 */
public class SPSettingPanelNGTest {
    
    private class SPSettingPanelFake extends SPSettingPanel {
        public SPSettingPanelFake() {
            super(new SPMainMenuPanel(), "", Color.BLACK);
        }
        
        public int getHeaderFontSize() {
            return header.getFont().getSize();
        }
    }

    @Test
    public void testGetName() {
        System.out.println("getName");
        var instance = new SPSettingPanelFake();
        Assert.assertEquals(instance.getHeaderFontSize(), 20);
    }

    
}
