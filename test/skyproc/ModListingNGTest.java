/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 *
 * @author mo-lave
 */
public class ModListingNGTest {
    
    public ModListingNGTest() {
    }
    
    @DataProvider(name = "eslFileNames")
    public static Object[][] eslFileNames() {
       return new Object[][] {{"Test.esl"}, {"Test2.esl"}};
    }

    @Test(dataProvider = "eslFileNames")
    public void testESLPlugins_PrintWithESLExtension(String pluginFileName) {
        var mod = new ModListing(pluginFileName);
        Assert.assertEquals(mod.print(), pluginFileName);
    }
}
