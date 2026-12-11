/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import skyproc.genenums.CastType;
import skyproc.genenums.DeliveryType;

/**
 *
 * @author mo-lave
 */
public class SCRLNGTest {
    
    protected class SCRLSubType extends SCRL {
        public SubPrototype getSubRecordsPrototype() {
            return this.subRecords.getPrototype();
        }
    }
    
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
        var form = new SCRLSubType();
        var subForm = form.getSubRecordsPrototype().get(subType);
        Assert.assertEquals(subForm.getClass(), subTypeClass, "Subrecord type not found;");
    }
    
}
