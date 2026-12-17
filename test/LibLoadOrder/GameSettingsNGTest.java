/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package LibLoadOrder;

import LibESPM.GameID;
import java.util.List;
import org.testng.Assert;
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
        GameSettings instance = new GameSettings(LibLOConstant.LIBLO_GAME_TES5SE.getNumVal(), "", "");
        assertListContains(instance.getImplicitlyActivePlugins(), (p) -> p.equals("HearthFires.esm"), "Case-sensitive plugin name not found");
    }
    
}
