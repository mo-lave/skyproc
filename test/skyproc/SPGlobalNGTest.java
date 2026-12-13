/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import org.testng.annotations.Test;

/**
 *
 * @author mo-lave
 */
public class SPGlobalNGTest {
    
    public SPGlobalNGTest() {
    }
    
    @Test
    public void testGetPluginsTxt_NoError_NoProfileLocationSpecified() throws Exception {
        String skyrimProfileLocation = null;
        SPGlobal.getPluginsTxt(skyrimProfileLocation);
    }
    
}
