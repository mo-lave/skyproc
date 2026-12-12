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
public class SCRLNGTest {
    
    public SCRLNGTest() {
    }

    @DataProvider(name = "subRecordTypes")
    public static Object[][] testTypes() {
       return new Object[][] {
           {"YNAM", SubForm.class },
           {"ZNAM", SubForm.class }
       };
    }
    
    @Test(dataProvider = "subRecordTypes")
    public void testSCRL_SupportsSubRecordTypes(String subType, Class subTypeClass ) {
        FormAssert.assertSubTypeRecognized(new SCRL(), subType, subTypeClass);
    }
    
}
