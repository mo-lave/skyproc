/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package LibLoadOrder;

import java.util.List;
import static org.testng.Assert.*;
import org.testng.annotations.Test;

/**
 *
 * @author mo-lave
 */
public class GameSettingsNGTest {
    
    public GameSettingsNGTest() {
    }


    @Test
    public void testImplicitlyActivePlugins_CorrectNameCasing() {
        System.out.println("getImplicitlyActivePlugins");
        GameSettings instance = new GameSettings(Constants.LIBLO_GAME_TES5SE, "", "");
        List expResult = null;
        List result = instance.getImplicitlyActivePlugins();
        assertListContains(instance.getImplicitlyActivePlugins(), (p) -> p.equals("HearthFires.esm"), "Case-sensitive plugin name not found");
    }
    
}
