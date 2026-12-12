/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 *
 * @author mo-lave
 */
public class WTHRNGTest {

    final static String SUN_GLARE_LENS_FLARE_SUB_TYPE = "GNAM";
    
    @DataProvider(name = "subRecordTypes")
    public static Object[][] testTypes() {
       return new Object[][] {
           {SUN_GLARE_LENS_FLARE_SUB_TYPE, SubForm.class }
       };
    }
    
    @Test(dataProvider = "subRecordTypes")
    public void testSCRL_SupportsSubRecordTypes(String subType, Class subTypeClass ) {
        FormAssert.assertSubTypeRecognized(new WTHR(), subType, subTypeClass);
    }
}
